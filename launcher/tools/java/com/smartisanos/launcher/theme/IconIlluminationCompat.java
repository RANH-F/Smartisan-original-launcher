package com.smartisanos.launcher.theme;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.hardware.Sensor;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Trace;
import android.util.Log;
import java.io.File;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.CRC32;
import java.util.zip.CheckedOutputStream;

/** Platform adapters for the original Aa raster and J sensor owners. */
public final class IconIlluminationCompat {
    public static final String KEY = "launcher_icon_illumination_enabled";
    public static final String VERSION = "projection:v3-skia10-adreno-contact";
    private static final String TAG = "IconIllumination";
    private static final boolean TRACE_STATE = Log.isLoggable(TAG, Log.DEBUG);
    private static final Map<String, Boolean> TRACE_BINDINGS = new LinkedHashMap<String, Boolean>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> entry) { return size() > 256; }
    };

    public static void traceProjectionBinding(String path, boolean ready) {
        if (!TRACE_STATE) return;
        Boolean previous = TRACE_BINDINGS.put(path, ready);
        if (previous == null || previous.booleanValue() != ready)
            Log.i(TAG, "PROJECTION_BIND ready=" + ready + " texture=" + new File(path).getName());
    }

    public static void traceLightFrame(float lux, float opacity, int phase) {
        if (TRACE_STATE) Log.i(TAG, "LIGHT_FRAME lux=" + lux + " opacity=" + opacity + " phase=" + phase);
    }

    private static final int[] SIGMAS = {1, 1, 2, 3, 7, 10, 15, 20};
    private static final Map<SensorEventListener, HandlerThread> THREADS =
            new HashMap<SensorEventListener, HandlerThread>();
    private static final Map<SensorEventListener, Object> SENSOR_CALLBACKS = new HashMap<SensorEventListener, Object>();
    private static final Map<SensorEventListener, Long> SENSOR_STARTS = new HashMap<SensorEventListener, Long>();
    private static final java.util.Set<String> WRITING_MASKS = java.util.Collections.newSetFromMap(
            new java.util.concurrent.ConcurrentHashMap<String, Boolean>());
    private static final java.util.Set<String> BROKEN_MASKS = java.util.Collections.newSetFromMap(
            new java.util.concurrent.ConcurrentHashMap<String, Boolean>());
    private static final Map<String, Boolean> PENDING_TEXTURE_REFRESH =
            new HashMap<String, Boolean>();
    private static final Map<String, Boolean> READY_MASKS = java.util.Collections.synchronizedMap(
            new LinkedHashMap<String, Boolean>(32, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> entry) {
                    return size() > 256;
                }
            });
    private static volatile long recoveryEpoch;
    public static long recoveryEpoch() { return recoveryEpoch; }
    private static final Object MASK_LOCK = new Object();
    private static final Map<String, Bitmap> QUEUED_MASKS = new HashMap<>();
    private static String activeQueuedMask;
    private static volatile Thread rendererThread;

    public static void bindRendererThread() {
        rendererThread = Thread.currentThread();
    }
    private static final Object PREPARED_LOCK = new Object();
    private static final int MAX_PREPARED_FOLDER_LAYERS = 24;
    private static final int MAX_OPENING_FOLDER_LAYERS = 96;
    private static final java.util.concurrent.ExecutorService FOLDER_DECODE_EXECUTOR =
            java.util.concurrent.Executors.newFixedThreadPool(
            Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2)),
            new java.util.concurrent.ThreadFactory() {
                private int idx;
                @Override public Thread newThread(Runnable runnable) {
                    Thread thread = new Thread(runnable, "FolderLayerDecode-" + (++idx));
                    thread.setDaemon(true);
                    return thread;
                }
            });
    private static final Map<String, Bitmap> PREPARED_FOLDER_LAYERS = new HashMap<>();
    // One-shot handoff of freshly generated layers to the existing material loader.
    private static final int MAX_PUBLISHED_LAYERS = 24;
    private static final LinkedHashMap<String, Bitmap> PUBLISHED_LAYERS = new LinkedHashMap<>();
    private static final Map<String, Object> PUBLISHED_REVISIONS = new LinkedHashMap<String, Object>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Object> entry) {
            return size() > MAX_MASK_ENTRIES;
        }
    };
    private static final Map<String, Object> LOADED_REVISIONS = new LinkedHashMap<String, Object>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Object> entry) {
            return size() > MAX_MASK_ENTRIES * SIGMAS.length;
        }
    };
    private static String[] preparedPaths = new String[0];
    private static long preparedRevision;
    private static final int MAX_MASK_ENTRIES = 256;
    private static final int INDEX_MAGIC = 0x50524a31;
    private static final Map<String, MaskEntry> MASKS =
            new LinkedHashMap<String, MaskEntry>(32, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, MaskEntry> eldest) {
                    // The original GL owner may still use these files. Evict only metadata.
                    return size() > MAX_MASK_ENTRIES;
                }
            };
    private IconIlluminationCompat() {}

    public static void prepareFolderLayers(final String[] paths) {
        prepareFolderLayersInternal(paths, MAX_PREPARED_FOLDER_LAYERS, false);
    }

    /** Parallel on-open prefetch covering expired cold-start prefetch and large folders (up to 12 apps). */
    public static void prepareOpeningFolderLayers(final String[] paths) {
        prepareFolderLayersInternal(paths, MAX_OPENING_FOLDER_LAYERS, true);
    }

    private static void prepareFolderLayersInternal(
            final String[] paths, final int maxLayers, final boolean parallel) {
        final Context context = MaintainedLauncherSettingsHost.currentApplicationContext();
        if (context == null || paths == null || paths.length == 0) return;
        final java.util.ArrayList<String> needed = new java.util.ArrayList<>();
        final long revision;
        synchronized (PREPARED_LOCK) {
            java.util.HashSet<String> keep = new java.util.HashSet<>();
            for (String path : paths) {
                if (path != null) keep.add(path);
            }
            // Recycle only bitmaps not belonging to the target folder, preserving valid cold-start hits.
            java.util.Iterator<Map.Entry<String, Bitmap>> it = PREPARED_FOLDER_LAYERS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, Bitmap> entry = it.next();
                if (!keep.contains(entry.getKey())) {
                    if (entry.getValue() != null) entry.getValue().recycle();
                    it.remove();
                }
            }
            java.util.HashSet<String> seen = new java.util.HashSet<>(PREPARED_FOLDER_LAYERS.keySet());
            for (String path : paths) {
                if (seen.size() >= maxLayers) break;
                if (path == null || seen.contains(path) || !isProjectionTexture(path)) continue;
                seen.add(path);
                needed.add(path);
            }
            preparedPaths = paths;
            revision = ++preparedRevision;
        }
        if (needed.isEmpty()) {
            schedulePreparedExpiry(revision);
            return;
        }
        Runnable task = new Runnable() {
            @Override public void run() {
                synchronized (MASK_LOCK) {
                    synchronized (PREPARED_LOCK) {
                        if (revision != preparedRevision) return;
                    }
                }
                if (parallel && needed.size() >= 6) {
                    final java.util.concurrent.atomic.AtomicInteger nextIndex =
                            new java.util.concurrent.atomic.AtomicInteger(0);
                    int workers = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));
                    for (int w = 0; w < workers; w++) {
                        FOLDER_DECODE_EXECUTOR.execute(new Runnable() {
                            @Override public void run() {
                                while (true) {
                                    int i = nextIndex.getAndIncrement();
                                    if (i >= needed.size()) return;
                                    synchronized (PREPARED_LOCK) {
                                        if (revision != preparedRevision) return;
                                    }
                                    String path = needed.get(i);
                                    if (!projectionFileReadable(path)) continue;
                                    Bitmap bitmap = BitmapFactory.decodeFile(path);
                                    if (bitmap == null) continue;
                                    if (bitmap.getWidth() == 256 && bitmap.getHeight() == 256) {
                                        synchronized (PREPARED_LOCK) {
                                            if (revision == preparedRevision
                                                    && PREPARED_FOLDER_LAYERS.size() < maxLayers
                                                    && !PREPARED_FOLDER_LAYERS.containsKey(path)) {
                                                PREPARED_FOLDER_LAYERS.put(path, bitmap);
                                            } else {
                                                bitmap.recycle();
                                            }
                                        }
                                    } else {
                                        bitmap.recycle();
                                    }
                                }
                            }
                        });
                    }
                    return;
                }
                Map<String, Bitmap> decoded = new HashMap<>();
                for (String path : needed) {
                    if (decoded.size() >= maxLayers) break;
                    if (!projectionFileReadable(path)) continue;
                    Bitmap bitmap = BitmapFactory.decodeFile(path);
                    if (bitmap == null) continue;
                    if (bitmap.getWidth() == 256 && bitmap.getHeight() == 256) {
                        decoded.put(path, bitmap);
                    } else {
                        bitmap.recycle();
                    }
                }
                synchronized (PREPARED_LOCK) {
                    if (revision == preparedRevision) {
                        for (Map.Entry<String, Bitmap> entry : decoded.entrySet()) {
                            if (PREPARED_FOLDER_LAYERS.size() < maxLayers
                                    && !PREPARED_FOLDER_LAYERS.containsKey(entry.getKey())) {
                                PREPARED_FOLDER_LAYERS.put(entry.getKey(), entry.getValue());
                            } else {
                                entry.getValue().recycle();
                            }
                        }
                        if (TRACE_STATE) {
                            Log.d(TAG, "FOLDER_LAYERS_PREPARED count=" + PREPARED_FOLDER_LAYERS.size());
                        }
                    } else {
                        for (Bitmap bitmap : decoded.values()) bitmap.recycle();
                    }
                }
            }
        };
        if (parallel) {
            FOLDER_DECODE_EXECUTOR.execute(task);
        } else {
            com.smartisanos.home.settings.icons.IconPreviewRepository.get(context)
                    .schedulePersistence(task);
        }
        schedulePreparedExpiry(revision);
    }

    private static void schedulePreparedExpiry(final long revision) {
        new Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() {
                synchronized (PREPARED_LOCK) {
                    if (revision == preparedRevision) clearPreparedFolderLayers();
                }
            }
        }, 15000L);
    }

    /** Transfer ownership to the original material or use its existing synchronous decode. */
    public static Bitmap decodeMaterialFile(String path) {
        if (!isProjectionTexture(path)) {
            return BitmapFactory.decodeFile(path);
        }
        String bundlePrefix = path.substring(0, path.length() - 5);
        Bitmap bitmap;
        boolean published;
        Object revision;
        synchronized (PREPARED_LOCK) {
            revision = PUBLISHED_REVISIONS.get(bundlePrefix);
            bitmap = PUBLISHED_LAYERS.remove(path);
            published = bitmap != null;
            if (bitmap == null) bitmap = PREPARED_FOLDER_LAYERS.remove(path);
            if (bitmap == null && TRACE_STATE && !PREPARED_FOLDER_LAYERS.isEmpty()
                    && isProjectionTexture(path))
                Log.d(TAG, "FOLDER_LAYER_MISS " + new File(path).getName());
        }
        if (TRACE_STATE && bitmap != null && !published)
            Log.d(TAG, "FOLDER_LAYER_CONSUMED " + new File(path).getName());
        boolean trace = android.os.Build.VERSION.SDK_INT >= 29 ? Trace.isEnabled() : TRACE_STATE;
        if (trace) Trace.beginSection(bitmap == null ? "ProjectionDecode"
                : published ? "ProjectionPublishedHit" : "ProjectionFolderHit");
        try {
            if (bitmap == null) bitmap = BitmapFactory.decodeFile(path);
        } finally {
            if (trace) Trace.endSection();
        }
        synchronized (PREPARED_LOCK) {
            // A rewrite during decoding cannot make that read current.
            if (bitmap != null && revision != null
                    && revision == PUBLISHED_REVISIONS.get(bundlePrefix)) {
                LOADED_REVISIONS.put(path, revision);
            } else {
                LOADED_REVISIONS.remove(path);
            }
        }
        return bitmap;
    }

    private static void publishLayers(File directory, String key, Bitmap[] layers) {
        synchronized (PREPARED_LOCK) {
            String prefix = new File(directory, key).getAbsolutePath() + '_';
            PUBLISHED_REVISIONS.put(prefix, new Object());
            if (layers == null) return;
            for (int i = 0; i < layers.length; i++) {
                String path = prefix + (i + 1) + ".png";
                Bitmap old = PUBLISHED_LAYERS.put(path, layers[i]);
                if (old != null) old.recycle();
            }
            Iterator<Bitmap> entries = PUBLISHED_LAYERS.values().iterator();
            while (PUBLISHED_LAYERS.size() > MAX_PUBLISHED_LAYERS) {
                entries.next().recycle();
                entries.remove();
            }
        }
    }

    private static boolean hasLoadedPublishedLayer(String prefix, String path) {
        synchronized (PREPARED_LOCK) {
            Object revision = PUBLISHED_REVISIONS.get(prefix);
            return revision != null && revision == LOADED_REVISIONS.get(path);
        }
    }

    private static long clearPreparedFolderLayers() {
        synchronized (PREPARED_LOCK) {
            for (Bitmap bitmap : PREPARED_FOLDER_LAYERS.values()) bitmap.recycle();
            PREPARED_FOLDER_LAYERS.clear();
            preparedPaths = new String[0];
            return ++preparedRevision;
        }
    }

    private static void invalidatePreparedFolderLayers(String keyPrefix) {
        synchronized (PREPARED_LOCK) {
            Iterator<String> revisions = PUBLISHED_REVISIONS.keySet().iterator();
            while (revisions.hasNext()) {
                String path = revisions.next();
                if (path.startsWith(keyPrefix, path.lastIndexOf('/') + 1)) revisions.remove();
            }
            Iterator<Map.Entry<String, Bitmap>> published = PUBLISHED_LAYERS.entrySet().iterator();
            while (published.hasNext()) {
                Map.Entry<String, Bitmap> layer = published.next();
                String path = layer.getKey();
                if (path.startsWith(keyPrefix, path.lastIndexOf('/') + 1)) {
                    layer.getValue().recycle();
                    published.remove();
                }
            }
            for (String path : preparedPaths) {
                if (path != null && new File(path).getName().startsWith(keyPrefix)) {
                    clearPreparedFolderLayers();
                    if (TRACE_STATE) Log.d(TAG, "FOLDER_LAYERS_INVALIDATED " + keyPrefix);
                    return;
                }
            }
        }
    }

    public static boolean enabled(Context context) {
        return context != null && context.getSharedPreferences(
                DefaultIconCircleRenderer.PREFS, Context.MODE_PRIVATE).getBoolean(KEY, false)
                && supported(context);
    }

    public static boolean supported(Context context) {
        if (context == null) return false;
        try {
            SensorManager sensors = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
            return sensors != null && selectRotation(sensors) != null;
        } catch (SecurityException | IllegalArgumentException | IllegalStateException error) {
            Log.w(TAG, "ROTATION_SENSOR_QUERY_FAILED", error);
            return false;
        }
    }

    private static Sensor selectRotation(SensorManager sensors) {
        Sensor sensor = sensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        if (sensor == null) sensor = sensors.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR);
        if (sensor == null) sensor = sensors.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR);
        return sensor;
    }

    public static boolean enabled() {
        return enabled(MaintainedLauncherSettingsHost.currentApplicationContext());
    }

    public static boolean setEnabled(Context context, boolean enabled) {
        if (context == null || (enabled && !supported(context))) return false;
        return context.getSharedPreferences(DefaultIconCircleRenderer.PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY, enabled).commit();
    }

    /** Reject callbacks queued before the current registration or after pause. */
    public static synchronized boolean acceptsSensorEvent(SensorEventListener listener, long timestamp) {
        // A newly activated on-change sensor may report a cached value with an older timestamp.
        return SENSOR_STARTS.containsKey(listener) && SENSOR_CALLBACKS.get(listener) == Thread.currentThread();
    }

    public static synchronized long sensorEpoch(SensorEventListener listener) {
        Long start = SENSOR_STARTS.get(listener);
        return start == null ? 0L : start.longValue();
    }

    public static synchronized boolean sensorActive(SensorEventListener listener) {
        return SENSOR_STARTS.containsKey(listener);
    }

    /** Only our eight on-disk projection layers use this failure policy. */
    public static boolean isProjectionTexture(String path) {
        if (path == null || !path.startsWith("/data/") || !path.contains("/shadow/")) return false;
        int nameStart = path.lastIndexOf('/') + 1;
        // Folder's original shared projection/fallback remains owned by its existing compositor.
        if (path.startsWith("com.smartisan.folder_", nameStart)) return false;
        int suffix = path.length() - 6;
        return suffix >= 0 && path.charAt(suffix) == '_'
                && path.charAt(suffix + 1) >= '1' && path.charAt(suffix + 1) <= '8'
                && path.endsWith(".png");
    }

    public static boolean projectionBeingWritten(String key) {
        synchronized (QUEUED_MASKS) {
            return QUEUED_MASKS.containsKey(key) || (key != null && key.equals(activeQueuedMask))
                    || (key != null && WRITING_MASKS.contains(key));
        }
    }

    static void refreshProjectionTextures(final File directory, final String key, boolean redrawIfMissing) {
        final String prefix = new File(directory, key).getAbsolutePath() + '_';
        synchronized (PENDING_TEXTURE_REFRESH) {
            Boolean pending = PENDING_TEXTURE_REFRESH.get(prefix);
            PENDING_TEXTURE_REFRESH.put(prefix, redrawIfMissing || Boolean.TRUE.equals(pending));
            if (pending != null) return;
        }
        try {
            Class<?> eventClass = Class.forName("com.smartisanos.smengine.n");
            Object event = eventClass.getMethod("obtain").invoke(null);
            eventClass.getMethod("j", Runnable.class).invoke(event, new Runnable() {
                @Override public void run() {
                    boolean redraw;
                    synchronized (PENDING_TEXTURE_REFRESH) {
                        redraw = Boolean.TRUE.equals(PENDING_TEXTURE_REFRESH.remove(prefix));
                    }
                    try {
                        Class<?> worldClass = Class.forName("com.smartisanos.smengine.Ra");
                        Object world = worldClass.getMethod("getInstance").invoke(null);
                        Object textures = worldClass.getMethod("rt").invoke(world);
                        java.lang.reflect.Method lookup = textures.getClass().getMethod("bb", String.class);
                        java.lang.reflect.Method release = textures.getClass().getMethod("ab", String.class);
                        boolean replaced = false;
                        for (int layer = 1; layer <= SIGMAS.length; layer++) {
                            String path = prefix + layer + ".png";
                            // The scene may have preloaded the completed PNG before this event ran.
                            if (hasLoadedPublishedLayer(prefix, path)) continue;
                            if (lookup.invoke(textures, path) != null) {
                                release.invoke(textures, path);
                                replaced = true;
                            }
                        }
                        if (replaced || redraw) {
                            Object scene = worldClass.getMethod("jt").invoke(world);
                            Object root = scene.getClass().getMethod("getRootNode").invoke(scene);
                            root.getClass().getMethod("forceUpdateNeedDisplay").invoke(root);
                            worldClass.getMethod("wt").invoke(world);
                            Log.i(TAG, "PROJECTION_TEXTURE_REFRESH key=" + key);
                        }
                    } catch (ReflectiveOperationException error) {
                        Log.w(TAG, "PROJECTION_TEXTURE_REFRESH_FAILED key=" + key, error);
                    }
                }
            });
            eventClass.getMethod("q", float.class).invoke(event, 0f);
        } catch (ReflectiveOperationException error) {
            synchronized (PENDING_TEXTURE_REFRESH) {
                PENDING_TEXTURE_REFRESH.remove(prefix);
            }
            Log.w(TAG, "PROJECTION_TEXTURE_REFRESH_QUEUE_FAILED key=" + key, error);
        }
    }

    public static boolean projectionFilesReady(String key) {
        if (key == null || WRITING_MASKS.contains(key) || BROKEN_MASKS.contains(key)) return false;
        if (READY_MASKS.containsKey(key)) return true;
        Context context = MaintainedLauncherSettingsHost.currentApplicationContext();
        if (context == null) return false;
        File directory = new File(context.getFilesDir(), "shadow");
        for (int i = 1; i <= 8; i++) {
            File layer = new File(directory, key + '_' + i + ".png");
            if (!layer.isFile() || layer.length() == 0L) return false;
        }
        READY_MASKS.put(key, Boolean.TRUE);
        return true;
    }

    public static void projectionReadFailed(String path) {
        if (!isProjectionTexture(path)) return;
        String name = new File(path).getName();
        String key = name.substring(0, name.length() - 6);
        READY_MASKS.remove(key);
        if (BROKEN_MASKS.add(key)) Log.w(TAG, "PROJECTION_LAYER_UNREADABLE key=" + key);
    }

    public static boolean projectionFileReadable(String path) {
        if (!isProjectionTexture(path)) return true;
        String name = new File(path).getName();
        return projectionFilesReady(name.substring(0, name.length() - 6));
    }

    public static boolean allProjectionLayersBound(boolean[] bound) {
        if (bound == null || bound.length < 8) return false;
        for (int i = 0; i < 8; i++) if (!bound[i]) return false;
        return true;
    }

    public static synchronized boolean register(Context context, SensorEventListener rotation,
            SensorEventListener light) {
        if (THREADS.containsKey(rotation)) return true;
        if (context == null || rotation == null || light == null) return false;
        SensorManager sensors;
        Sensor vector;
        try {
            sensors = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
            vector = sensors == null ? null : selectRotation(sensors);
        } catch (SecurityException | IllegalArgumentException | IllegalStateException error) {
            Log.w(TAG, "ROTATION_SENSOR_QUERY_FAILED", error);
            return false;
        }
        if (vector == null) {
            Log.w(TAG, "ROTATION_SENSOR_UNAVAILABLE");
            return false;
        }
        HandlerThread thread = new HandlerThread("OriginalIconIllumination");
        thread.start();
        Handler handler = new Handler(thread.getLooper());
        boolean registered;
        long start = android.os.SystemClock.elapsedRealtimeNanos();
        recoveryEpoch = start;
        SENSOR_STARTS.put(rotation, start);
        SENSOR_STARTS.put(light, start);
        SENSOR_CALLBACKS.put(rotation, thread); SENSOR_CALLBACKS.put(light, thread);
        try {
            registered = sensors.registerListener(rotation, vector, 20000, handler);
        } catch (SecurityException | IllegalArgumentException | IllegalStateException error) {
            SENSOR_STARTS.remove(rotation); SENSOR_STARTS.remove(light);
            SENSOR_CALLBACKS.remove(rotation); SENSOR_CALLBACKS.remove(light);
            thread.quitSafely();
            Log.w(TAG, "ROTATION_SENSOR_REGISTRATION_FAILED", error);
            return false;
        }
        if (!registered) {
            SENSOR_STARTS.remove(rotation); SENSOR_STARTS.remove(light);
            SENSOR_CALLBACKS.remove(rotation); SENSOR_CALLBACKS.remove(light);
            thread.quitSafely();
            Log.w(TAG, "ROTATION_SENSOR_REGISTRATION_FAILED");
            return false;
        }
        try {
            Sensor lux = sensors.getDefaultSensor(Sensor.TYPE_LIGHT);
            if (lux == null || !sensors.registerListener(light, lux, 100000, handler)) {
                SENSOR_STARTS.remove(light); SENSOR_CALLBACKS.remove(light);
            }
        } catch (SecurityException | IllegalArgumentException | IllegalStateException error) {
            SENSOR_STARTS.remove(light); SENSOR_CALLBACKS.remove(light);
            Log.w(TAG, "LIGHT_SENSOR_UNAVAILABLE_USING_WEATHER_PRESET", error);
        }
        THREADS.put(rotation, thread);
        Log.i(TAG, "ORIGINAL_SENSOR_CHAIN_REGISTERED rotation=" + vector.getName());
        return true;
    }

    public static synchronized void unregister(Context context, SensorEventListener rotation,
            SensorEventListener light) {
        SENSOR_STARTS.remove(rotation); SENSOR_STARTS.remove(light);
            SENSOR_CALLBACKS.remove(rotation); SENSOR_CALLBACKS.remove(light);
        HandlerThread thread = THREADS.remove(rotation);
        try {
            SensorManager sensors = context == null ? null
                    : (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
            if (sensors != null) {
                if (rotation != null) sensors.unregisterListener(rotation);
                if (light != null) sensors.unregisterListener(light);
            }
        } catch (SecurityException | IllegalArgumentException | IllegalStateException error) {
            Log.w(TAG, "SENSOR_UNREGISTER_FAILED", error);
        } finally {
            if (thread != null) thread.quitSafely();
        }
    }

    public static boolean prepare(Object item, Bitmap artwork) {
        return prepare(item, artwork, false);
    }

    public static boolean prepareStaticArtwork(Object item, Bitmap artwork) {
        return prepare(item, artwork, Thread.currentThread() == rendererThread);
    }

    private static boolean prepare(Object item, Bitmap artwork, boolean background) {
        if (!enabled() || item == null) return false;
        try {
            String key = (String) item.getClass().getMethod("Pe").invoke(item);
            if (background) return queueArtwork(key, artwork);
            return write(key, artwork, false);
        } catch (Exception error) {
            Log.e(TAG, "PROJECTION_ITEM_KEY_FAILED", error);
            return false;
        }
    }

    private static boolean queueArtwork(final String key, Bitmap artwork) {
        final Context context = MaintainedLauncherSettingsHost.currentApplicationContext();
        if (key == null || artwork == null || artwork.isRecycled() || context == null) return false;
        final Bitmap snapshot = artwork.copy(Bitmap.Config.ARGB_8888, false);
        if (snapshot == null) return false;
        synchronized (QUEUED_MASKS) {
            Bitmap previous = QUEUED_MASKS.put(key, snapshot);
            if (previous != null) previous.recycle();
        }
        boolean accepted = com.smartisanos.home.settings.icons.IconPreviewRepository.get(context)
                .scheduleProjectionRecovery(new Runnable() {
            @Override public void run() {
                synchronized (MASK_LOCK) {
                    synchronized (QUEUED_MASKS) {
                        if (QUEUED_MASKS.get(key) != snapshot) return;
                        QUEUED_MASKS.remove(key);
                        activeQueuedMask = key;
                    }
                    try {
                        write(key, snapshot, false, true);
                    } finally {
                        synchronized (QUEUED_MASKS) { activeQueuedMask = null; }
                        snapshot.recycle();
                    }
                }
            }
        });
        if (!accepted) {
            synchronized (QUEUED_MASKS) {
                if (QUEUED_MASKS.get(key) == snapshot) {
                    QUEUED_MASKS.remove(key);
                    snapshot.recycle();
                }
            }
        }
        return accepted;
    }

    private static void discardQueuedArtwork(String key, boolean packageMatch) {
        synchronized (QUEUED_MASKS) {
            if (!packageMatch) {
                Bitmap snapshot = QUEUED_MASKS.remove(key);
                if (snapshot != null) snapshot.recycle();
                return;
            }
            String prefix = key + '_';
            for (Iterator<Map.Entry<String, Bitmap>> entries = QUEUED_MASKS.entrySet().iterator();
                    entries.hasNext();) {
                Map.Entry<String, Bitmap> entry = entries.next();
                if (entry.getKey().startsWith(prefix)) {
                    entry.getValue().recycle();
                    entries.remove();
                }
            }
        }
    }

    /** A revision reference never owns the caller's artwork or a second projection bitmap. */
    private static final class MaskEntry {
        final WeakReference<Bitmap> artwork;
        final int generation, width, height, density;
        final boolean hasAlpha, premultiplied;
        final String directory;
        final byte[] alphaSignature;
        final String version = VERSION;
        final long[] lengths, checksums, modified;

        MaskEntry(Bitmap bitmap, String path, byte[] signature) {
            this(bitmap, path, signature, null, null, null);
        }

        MaskEntry(Bitmap bitmap, String path, byte[] signature,
                long[] sizes, long[] crc, long[] times) {
            artwork = new WeakReference<Bitmap>(bitmap);
            generation = bitmap.getGenerationId();
            width = bitmap.getWidth(); height = bitmap.getHeight(); density = bitmap.getDensity();
            hasAlpha = bitmap.hasAlpha(); premultiplied = bitmap.isPremultiplied();
            directory = path; alphaSignature = signature;
            lengths = sizes; checksums = crc; modified = times;
        }

        boolean sameMetadata(Bitmap bitmap, String path) {
            return VERSION.equals(version) && directory.equals(path)
                    && width == bitmap.getWidth() && height == bitmap.getHeight()
                    && density == bitmap.getDensity() && hasAlpha == bitmap.hasAlpha()
                    && premultiplied == bitmap.isPremultiplied();
        }

        boolean sameRevision(Bitmap bitmap, String path) {
            return artwork.get() == bitmap && generation == bitmap.getGenerationId()
                    && sameMetadata(bitmap, path);
        }
    }

    private static boolean layersValid(File directory, String key, MaskEntry entry) throws IOException {
        if (entry.lengths == null) return false;
        boolean changed = false;
        for (int i = 0; i < SIGMAS.length; i++) {
            File file = new File(directory, key + '_' + (i + 1) + ".png");
            if (!file.isFile() || file.length() != entry.lengths[i] || file.length() == 0L)
                return false;
            if (file.lastModified() != entry.modified[i]) changed = true;
        }
        if (changed) {
            // A stamp is only a cheap change detector; it never proves equal PNG contents.
            byte[] buffer = new byte[4096];
            long[] times = new long[SIGMAS.length];
            for (int i = 0; i < SIGMAS.length; i++) {
                File file = new File(directory, key + '_' + (i + 1) + ".png");
                times[i] = file.lastModified();
                CRC32 crc = new CRC32();
                try (FileInputStream input = new FileInputStream(file)) {
                    int count;
                    while ((count = input.read(buffer)) != -1) crc.update(buffer, 0, count);
                }
                if (crc.getValue() != entry.checksums[i] || file.length() != entry.lengths[i]
                        || file.lastModified() != times[i]) return false;
            }
            System.arraycopy(times, 0, entry.modified, 0, times.length);
        }
        return true;
    }

    private static File indexFile(File directory, String key) {
        return new File(directory, key + ".projection");
    }

    private static MaskEntry readIndex(File directory, String key, Bitmap artwork,
            String path, byte[] signature) {
        File index = indexFile(directory, key);
        if (signature == null || !index.isFile() || index.length() > 1024) return null;
        try (DataInputStream input = new DataInputStream(new FileInputStream(index))) {
            if (input.readInt() != INDEX_MAGIC || !VERSION.equals(input.readUTF())
                    || input.readInt() != artwork.getWidth() || input.readInt() != artwork.getHeight()
                    || input.readInt() != artwork.getDensity() || input.readBoolean() != artwork.hasAlpha()
                    || input.readBoolean() != artwork.isPremultiplied()) return null;
            byte[] stored = new byte[32]; input.readFully(stored);
            if (!Arrays.equals(signature, stored)) return null;
            long[] lengths = new long[SIGMAS.length], crc = new long[SIGMAS.length];
            long[] times = new long[SIGMAS.length];
            Arrays.fill(times, -1L); // A disk load always verifies the eight PNG checksums.
            for (int i = 0; i < SIGMAS.length; i++) {
                lengths[i] = input.readLong(); crc[i] = input.readLong();
                if (lengths[i] <= 0L || crc[i] < 0L || crc[i] > 0xffffffffL) return null;
            }
            if (input.read() != -1) return null;
            MaskEntry result = new MaskEntry(artwork, path, signature, lengths, crc, times);
            return layersValid(directory, key, result) ? result : null;
        } catch (IOException error) {
            Log.w(TAG, "PROJECTION_INDEX_READ_FAILED key=" + key, error);
            return null;
        }
    }

    private static void writeIndex(File directory, String key, MaskEntry entry) throws IOException {
        File index = indexFile(directory, key), temporary = new File(index.getPath() + ".tmp");
        try {
            try (DataOutputStream output = new DataOutputStream(new FileOutputStream(temporary))) {
                output.writeInt(INDEX_MAGIC); output.writeUTF(VERSION);
                output.writeInt(entry.width); output.writeInt(entry.height); output.writeInt(entry.density);
                output.writeBoolean(entry.hasAlpha); output.writeBoolean(entry.premultiplied);
                output.write(entry.alphaSignature);
                for (int i = 0; i < SIGMAS.length; i++) {
                    output.writeLong(entry.lengths[i]); output.writeLong(entry.checksums[i]);
                }
            }
            if (!temporary.renameTo(index)) throw new IOException("Projection index replace failed");
        } finally {
            if (temporary.exists() && !temporary.delete()) Log.w(TAG, "PROJECTION_INDEX_TEMP_DELETE_FAILED");
        }
    }

    private static void deleteIndex(File directory, String key) throws IOException {
        File index = indexFile(directory, key), temporary = new File(index.getPath() + ".tmp");
        for (File file : new File[] {index, temporary}) {
            if (file.exists() && !file.delete()) throw new IOException("Projection index invalidate failed");
        }
    }

    /** Original Aa exact-key removal and generation share one monitor, even while disabled. */
    public static void remove(File files, String key) {
        synchronized (MASK_LOCK) {
        if (key == null) return;
        discardQueuedArtwork(key, false);
        invalidatePreparedFolderLayers(key + '_');
        MASKS.remove(key); READY_MASKS.remove(key); BROKEN_MASKS.remove(key);
        if (files == null) return;
        File directory = new File(files, "shadow");
        try { deleteIndex(directory, key); }
        catch (IOException error) { Log.w(TAG, "PROJECTION_INDEX_INVALIDATE_FAILED key=" + key, error); }
        for (int i = 1; i <= SIGMAS.length; i++) {
            for (String suffix : new String[] {".png", ".png.tmp"}) {
                File file = new File(directory, key + '_' + i + suffix);
                if (file.exists() && !file.delete()) Log.w(TAG, "PROJECTION_REMOVE_FAILED key=" + key);
            }
        }
            }
    }

    /** Package removal keeps the delimiter: com.foo must never remove com.foobar. */
    public static void removePackage(File files, String packageName) {
        synchronized (MASK_LOCK) {
        if (packageName == null || packageName.length() == 0) return;
        discardQueuedArtwork(packageName, true);
        invalidatePreparedFolderLayers(packageName + '_');
        String prefix = packageName + '_';
        synchronized (READY_MASKS) {
            for (Iterator<String> keys = READY_MASKS.keySet().iterator(); keys.hasNext();)
                if (keys.next().startsWith(prefix)) keys.remove();
        }
        for (String key : BROKEN_MASKS.toArray(new String[0])) if (key.startsWith(prefix)) BROKEN_MASKS.remove(key);
        for (Iterator<String> keys = MASKS.keySet().iterator(); keys.hasNext();) {
            if (keys.next().startsWith(prefix)) keys.remove();
        }
        if (files == null) return;
        File directory = new File(files, "shadow");
        if (!directory.exists()) return;
        File[] children = directory.listFiles();
        if (children == null) { Log.w(TAG, "PROJECTION_PACKAGE_LIST_FAILED"); return; }
        for (File child : children) {
            String name = child.getName();
            if (!name.startsWith(prefix)) continue;
            boolean derived = name.endsWith(".projection") || name.endsWith(".projection.tmp");
            for (int i = 1; i <= SIGMAS.length && !derived; i++)
                derived = name.endsWith("_" + i + ".png") || name.endsWith("_" + i + ".png.tmp");
            if (derived && !child.delete()) Log.w(TAG, "PROJECTION_PACKAGE_REMOVE_FAILED");
        }
            }
    }

    /** Scan only source Alpha, one row at a time, before allocating the 256px mask. */
    private static byte[] alphaSignature(Bitmap bitmap) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            int width = bitmap.getWidth();
            int[] row = new int[width];
            byte[] alpha = new byte[width];
            for (int y = 0; y < bitmap.getHeight(); y++) {
                bitmap.getPixels(row, 0, width, 0, y, width, 1);
                for (int x = 0; x < width; x++) alpha[x] = (byte) (row[x] >>> 24);
                digest.update(alpha);
            }
            return digest.digest();
        } catch (IllegalStateException error) {
            // Hardware-backed sources may not permit getPixels. Keep the original raster path.
            return null;
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA-256 unavailable", error);
        }
    }

    /** Original Aa contract: full Alpha, 140px destination, eight 256px PNG files. */
    public static boolean write(String key, Bitmap artwork, boolean force) {
        synchronized (MASK_LOCK) {
            if (key != null) discardQueuedArtwork(key, false);
            return write(key, artwork, force, false);
        }
    }

    private static boolean write(String key, Bitmap artwork, boolean force, boolean fromQueue) {
        // The caller holds MASK_LOCK for cache validation and bundle publication.
        if (!enabled() || key == null || artwork == null || artwork.isRecycled()) return false;
        Context context = MaintainedLauncherSettingsHost.currentApplicationContext();
        File directory = new File(context.getFilesDir(), "shadow");
        if (!directory.isDirectory() && !directory.mkdirs()) return false;
        String path = directory.getAbsolutePath();
        if (BROKEN_MASKS.contains(key)) force = true;
        MaskEntry cached = MASKS.get(key);
        boolean complete = false;
        if (cached != null) {
            try { complete = layersValid(directory, key, cached); }
            catch (IOException error) { Log.w(TAG, "PROJECTION_LAYERS_READ_FAILED key=" + key, error); }
        }
        if (!force && complete && cached.sameRevision(artwork, path)) return true;
        MaskEntry revision = new MaskEntry(artwork, path, null);
        byte[] signature = alphaSignature(artwork);
        if (!force && !complete) {
            cached = readIndex(directory, key, artwork, path, signature);
            complete = cached != null;
        }
        if (!force && complete && signature != null && cached.alphaSignature != null
                && cached.sameMetadata(artwork, path) && Arrays.equals(signature, cached.alphaSignature)
                && revision.sameRevision(artwork, path)) {
            MASKS.put(key, new MaskEntry(artwork, path, signature,
                    cached.lengths, cached.checksums, cached.modified));
            return true;
        }
        invalidatePreparedFolderLayers(key + '_');
        boolean replacingLayers = new File(directory, key + "_1.png").isFile();
        boolean refresh = (fromQueue || replacingLayers) && !"com.smartisan.folder".equals(key);
        Bitmap[] published = refresh && Thread.currentThread() != rendererThread
                && android.os.Looper.myLooper() != android.os.Looper.getMainLooper()
                ? new Bitmap[SIGMAS.length] : null;
        WRITING_MASKS.add(key);
        READY_MASKS.remove(key); BROKEN_MASKS.add(key);
        try {
        // No previous success may survive a partial rewrite or a changing source revision.
        MASKS.remove(key);
        try { deleteIndex(directory, key); }
        catch (IOException error) {
            Log.e(TAG, "PROJECTION_INDEX_INVALIDATE_FAILED key=" + key, error);
            return false;
        }
        Bitmap alpha = artwork.extractAlpha();
        Bitmap mask = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888);
        new Canvas(mask).drawBitmap(alpha, new Rect(0, 0, alpha.getWidth(), alpha.getHeight()),
                new RectF(58, 58, 198, 198), new Paint(Paint.ANTI_ALIAS_FLAG));
        alpha.recycle();
        int[] pixels = new int[256 * 256];
        mask.getPixels(pixels, 0, 256, 0, 0, 256, 256);
        mask.recycle();
        byte[] source = new byte[pixels.length];
        for (int i = 0; i < pixels.length; i++) {
            source[i] = (byte) (pixels[i] >>> 24);
        }
        try {
            long[] lengths = new long[SIGMAS.length], crc = new long[SIGMAS.length];
            long[] times = new long[SIGMAS.length];
            for (int layer = 0; layer < SIGMAS.length; layer++) {
                byte[] blurred = IconProjectionBlur.blur(source, 256, 256, SIGMAS[layer]);
                File destination = new File(directory, key + '_' + (layer + 1) + ".png");
                File temporary = new File(directory, destination.getName() + ".tmp");
                try {
                    CRC32 checksum = new CRC32();
                    try (CheckedOutputStream stream = new CheckedOutputStream(
                            new FileOutputStream(temporary), checksum)) {
                        ProjectionPng.write(stream, blurred);
                    }
                    if (!temporary.renameTo(destination)) {
                        throw new java.io.IOException("Projection mask replace failed");
                    }
                    lengths[layer] = destination.length(); crc[layer] = checksum.getValue();
                    times[layer] = destination.lastModified();
                    if (published != null) {
                        // Matches the indexed PNG palette: black RGB, with Alpha from tRNS.
                        for (int i = 0; i < pixels.length; i++) {
                            pixels[i] = (blurred[i] & 0xff) << 24;
                        }
                        published[layer] = Bitmap.createBitmap(pixels, 256, 256, Bitmap.Config.ARGB_8888);
                    }
                } finally {
                    if (temporary.exists()) temporary.delete();
                }
            }
            if (signature != null && revision.sameRevision(artwork, path)) {
                MaskEntry entry = new MaskEntry(artwork, path, signature, lengths, crc, times);
                try {
                    writeIndex(directory, key, entry);
                    MASKS.put(key, entry);
                } catch (IOException error) {
                    // The eight PNGs are ready; an optional index failure only disables reuse.
                    Log.w(TAG, "PROJECTION_INDEX_WRITE_FAILED key=" + key, error);
                }
            }
            publishLayers(directory, key, published);
            published = null;
            BROKEN_MASKS.remove(key); READY_MASKS.put(key, Boolean.TRUE);
            WRITING_MASKS.remove(key);
            // The folder's shared projection is refreshed by its original compositor.
            if (refresh) {
                refreshProjectionTextures(directory, key, fromQueue);
            }
            Log.i(TAG, "ORIGINAL_PROJECTION_MASK_READY key=" + key + " layers=8 alphaCutoff=0");
            return true;
        } catch (java.io.IOException error) {
            Log.e(TAG, "PROJECTION_MASK_WRITE_FAILED key=" + key, error);
            return false;
        }
        } finally {
            if (published != null) for (Bitmap layer : published) if (layer != null) layer.recycle();
            WRITING_MASKS.remove(key);
        }
    }
}
