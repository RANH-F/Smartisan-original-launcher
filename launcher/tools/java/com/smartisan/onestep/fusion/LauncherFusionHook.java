package com.smartisan.onestep.fusion;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.view.View;
import dalvik.system.PathClassLoader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/**
 * Thin, permanent bridge embedded in Smartisan Launcher.
 * Dynamically loads com.smartisan.onestep.fusion.OneStepStageRuntime from the
 * signature-verified OneStep companion APK so future OneStep updates never
 * require
 * rebuilding or reinstalling Smartisan Launcher.
 */
public final class LauncherFusionHook {
    private static final String TAG = "OneStepBridge";
    private static final String COMPANION = "com.smartisan.onestep";
    private static final String COMPANION_CERT = "9bc454f48430ac607321ed66b8ef38ef117826b90e9d8c5be5945429f13c0503";
    private static final String RUNTIME_CLASS = "com.smartisan.onestep.fusion.OneStepStageRuntime";

    private static WeakReference<Activity> hostRef = new WeakReference<>(null);
    private static BroadcastReceiver packageReceiver;
    private static String loadedSourceDir;
    private static String loadedSnapshotPath;
    private static long loadedUpdateTime = -1L;

    private static volatile Method mInstall;
    private static volatile Method mUninstall;
    private static volatile Method mAttachSettingsSwitchTo;
    private static volatile Method mConsumeHomeIntent;
    private static volatile Method mOpenDesktopApp;
    private static volatile Method mDesktopLabel;
    private static volatile Method mOnQuickDesktopWillShow;

    public static String desktopLabel(String pkg, String component, String title) {
        Method m = mDesktopLabel;
        if (m != null) {
            try {
                Object out = m.invoke(null, pkg, component, title);
                if (out instanceof String)
                    return (String) out;
            } catch (Throwable ignored) {
            }
        }
        if (!COMPANION.equals(pkg)
                || !("com.smartisan.onestep.fusion.ShizukuFusionActivity".equals(component)
                        || "com.smartisan.onestep.ui.MainActivity".equals(component)))
            return title;
        return "Smartisan OneStep".equals(title) || "one step".equals(title) ? "一步" : title;
    }

    public static void attachSettingsSwitchTo(View root) {
        if (Build.VERSION.SDK_INT < 30 || root == null)
            return;
        ensureLoaded(root.getContext());
        Method m = mAttachSettingsSwitchTo;
        if (m == null)
            return;
        try {
            m.invoke(null, root);
        } catch (Throwable t) {
            Log.w(TAG, "attachSettingsSwitchTo failed", t);
        }
    }

    public static boolean consumeHomeIntent(Intent intent) {
        Method m = mConsumeHomeIntent;
        if (m == null)
            return false;
        try {
            Object res = m.invoke(null, intent);
            return Boolean.TRUE.equals(res);
        } catch (Throwable t) {
            Log.w(TAG, "consumeHomeIntent failed", t);
            return false;
        }
    }

    public static boolean openDesktopApp(Intent intent, int userId, int x, int y) {
        Method m = mOpenDesktopApp;
        if (m == null)
            return false;
        try {
            Object res = m.invoke(null, intent, userId, x, y);
            return Boolean.TRUE.equals(res);
        } catch (Throwable t) {
            Log.w(TAG, "openDesktopApp failed", t);
            return false;
        }
    }

    public static void onQuickDesktopWillShow(android.widget.PopupWindow popup) {
        Method m = mOnQuickDesktopWillShow;
        if (m == null || popup == null)
            return;
        try {
            m.invoke(null, popup);
        } catch (Throwable t) {
            Log.w(TAG, "onQuickDesktopWillShow failed", t);
        }
    }

    public static void install(Activity activity) {
        if (Build.VERSION.SDK_INT < 30 || activity == null)
            return;
        hostRef = new WeakReference<>(activity);
        registerPackageWatcher(activity);
        if (ensureLoaded(activity) && mInstall != null) {
            try {
                mInstall.invoke(null, activity);
                Log.i(TAG, "Dynamic OneStepStageRuntime installed from companion APK");
            } catch (Throwable t) {
                Log.w(TAG, "Dynamic install failed", t);
            }
        }
    }

    private static boolean trustsCompanion(PackageManager pm, int uid) {
        try {
            if (pm.getApplicationInfo(COMPANION, 0).uid != uid)
                return false;
            byte[] bytes = new byte[COMPANION_CERT.length() / 2];
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = (byte) Integer.parseInt(COMPANION_CERT.substring(i * 2, i * 2 + 2), 16);
            }
            return pm.hasSigningCertificate(COMPANION, bytes, PackageManager.CERT_INPUT_SHA256);
        } catch (PackageManager.NameNotFoundException ignored) {
            return false;
        }
    }

    private static synchronized boolean ensureLoaded(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 30)
            return false;
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo pkgInfo = pm.getPackageInfo(COMPANION, 0);
            ApplicationInfo appInfo = pkgInfo.applicationInfo;
            if (appInfo == null || appInfo.sourceDir == null)
                return false;
            if (!trustsCompanion(pm, appInfo.uid)) {
                Log.w(TAG, "Refusing untrusted OneStep companion package");
                clearRuntime();
                return false;
            }
            if (mInstall != null && appInfo.sourceDir.equals(loadedSourceDir)
                    && pkgInfo.lastUpdateTime == loadedUpdateTime) {
                return true;
            }
            String prevSnapshot = loadedSnapshotPath;
            String snapshotPath = stageApkSnapshot(
                    context, appInfo.sourceDir, pkgInfo.getLongVersionCode(), pkgInfo.lastUpdateTime, prevSnapshot);
            clearRuntime();
            PathClassLoader loader = new PathClassLoader(
                    snapshotPath, LauncherFusionHook.class.getClassLoader());
            Class<?> runtime = loader.loadClass(RUNTIME_CLASS);
            mInstall = runtime.getMethod("install", Activity.class);
            mUninstall = runtime.getMethod("uninstall");
            mAttachSettingsSwitchTo = runtime.getMethod("attachSettingsSwitchTo", View.class);
            mConsumeHomeIntent = runtime.getMethod("consumeHomeIntent", Intent.class);
            mOpenDesktopApp = runtime.getMethod("openDesktopApp", Intent.class, int.class, int.class, int.class);
            mDesktopLabel = runtime.getMethod("desktopLabel", String.class, String.class, String.class);
            try {
                mOnQuickDesktopWillShow = runtime.getMethod("onQuickDesktopWillShow", android.widget.PopupWindow.class);
            } catch (NoSuchMethodException ignored) {
                mOnQuickDesktopWillShow = null;
            }
            try {
                Method setApkPath = runtime.getMethod("setCompanionApkPath", String.class);
                setApkPath.invoke(null, snapshotPath);
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable t) {
                Log.w(TAG, "setCompanionApkPath failed", t);
            }
            loadedSourceDir = appInfo.sourceDir;
            loadedSnapshotPath = snapshotPath;
            loadedUpdateTime = pkgInfo.lastUpdateTime;
            Log.i(TAG, "Loaded OneStepStageRuntime versionCode=" + pkgInfo.getLongVersionCode() + " from private snapshot");
            return true;
        } catch (PackageManager.NameNotFoundException notInstalled) {
            clearRuntime();
            return false;
        } catch (Throwable failure) {
            Log.w(TAG, "Cannot load OneStepStageRuntime", failure);
            clearRuntime();
            return false;
        }
    }

    /**
     * Copies the verified companion APK into Launcher's private read-only codeCacheDir so
     * PackageManager replacing /data/app/.../base.apk during OneStep OTA updates can never
     * SIGBUS or kill Smartisan Launcher (preventing OriginOS default-launcher reset).
     */
    private static String stageApkSnapshot(Context context, String sourceDir, long versionCode,
                                           long updateTime, String keepOldPath) {
        try {
            File src = new File(sourceDir);
            File dir = new File(context.getApplicationContext().getCodeCacheDir(), "onestep_bridge");
            if (!dir.exists()) dir.mkdirs();
            File target = new File(dir, "runtime_" + versionCode + "_" + updateTime + ".apk");
            if (!target.isFile() || target.length() != src.length()) {
                File tmp = new File(dir, "runtime_" + versionCode + "_" + updateTime + ".tmp");
                try (FileInputStream in = new FileInputStream(src);
                     FileOutputStream out = new FileOutputStream(tmp)) {
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    out.getFD().sync();
                }
                tmp.setReadOnly();
                if (target.exists()) target.delete();
                if (!tmp.renameTo(target)) {
                    tmp.delete();
                    return sourceDir;
                }
            }
            target.setReadOnly();
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    String p = f.getAbsolutePath();
                    if (!p.equals(target.getAbsolutePath()) && !p.equals(keepOldPath)) {
                        f.delete();
                    }
                }
            }
            return target.getAbsolutePath();
        } catch (Throwable t) {
            Log.w(TAG, "Snapshot staging failed, falling back to sourceDir", t);
            return sourceDir;
        }
    }

    private static synchronized void clearRuntime() {
        Method uninstall = mUninstall;
        mInstall = null;
        mUninstall = null;
        mAttachSettingsSwitchTo = null;
        mConsumeHomeIntent = null;
        mOpenDesktopApp = null;
        mDesktopLabel = null;
        mOnQuickDesktopWillShow = null;
        loadedSourceDir = null;
        loadedUpdateTime = -1L;
        if (uninstall != null) {
            try {
                uninstall.invoke(null);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void registerPackageWatcher(Activity activity) {
        if (packageReceiver != null)
            return;
        Context appCtx = activity.getApplicationContext();
        packageReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                if (intent == null || intent.getData() == null)
                    return;
                if (!COMPANION.equals(intent.getData().getSchemeSpecificPart()))
                    return;
                String action = intent.getAction();
                Activity host = hostRef.get();
                if (Intent.ACTION_PACKAGE_REMOVED.equals(action)
                        && !intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                    clearRuntime();
                    Log.i(TAG, "OneStep companion removed; runtime unloaded");
                } else if (((Intent.ACTION_PACKAGE_ADDED.equals(action)
                        && !intent.getBooleanExtra(Intent.EXTRA_REPLACING, false))
                        || Intent.ACTION_PACKAGE_REPLACED.equals(action))
                        && host != null && !host.isFinishing() && !host.isDestroyed()) {
                    host.getWindow().getDecorView().postDelayed(() -> {
                        if (host.isFinishing() || host.isDestroyed()) return;
                        if (ensureLoaded(host) && mInstall != null) {
                            try {
                                mInstall.invoke(null, host);
                                Log.i(TAG, "Hot-reloaded OneStepStageRuntime after companion update");
                            } catch (Throwable t) {
                                Log.w(TAG, "Hot-reload failed", t);
                            }
                        }
                    }, 350L);
                }
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addDataScheme("package");
        if (Build.VERSION.SDK_INT >= 33) {
            appCtx.registerReceiver(packageReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            appCtx.registerReceiver(packageReceiver, filter);
        }
    }
}
