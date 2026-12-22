package com.smartisanos.launcher.theme;

import static com.smartisanos.launcher.theme.DefaultHomeSettingsPage.*;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.AppOpsManager;
import android.app.Dialog;
import android.app.DownloadManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.WallpaperManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.ComponentName;
import android.content.ComponentCallbacks2;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.BroadcastReceiver;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageManager;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.ResolveInfo;
import android.content.pm.ShortcutInfo;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Point;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import com.smartisanos.home.settings.icons.IconBitmapDecoder;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.Process;
import android.os.StrictMode;
import android.os.UserHandle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.provider.DocumentsContract;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Choreographer;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.AbsListView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Space;
import android.widget.TextView;
import android.widget.Toast;
import com.smartisanos.launcher.reload.LauncherColdReloadCoordinator;
import com.smartisanos.launcher.backup.BackupArchiveReader;
import com.smartisanos.launcher.backup.BackupRestoreResult;
import com.smartisanos.launcher.backup.DesktopBackupController;
import com.smartisanos.launcher.backup.DesktopRestoreController;
import com.smartisanos.launcher.backup.RestoreMergePlanner;

import com.smartisanos.home.settings.PreviewSettingItemView;
import com.smartisanos.home.settings.SettingItemSwitch;
import com.smartisanos.home.settings.SettingItemTextVertical;
import com.smartisanos.home.settings.icons.IconManager;
import com.smartisanos.home.settings.icons.IconPreviewRepository;
import com.smartisanos.home.settings.icons.AppIconCandidate;
import com.smartisanos.home.settings.icons.AppIconSearchIndex;
import com.smartisanos.home.settings.icons.IconChoiceCell;
import com.smartisanos.home.settings.icons.IconLibrarySearchPage;
import com.smartisanos.launcher.quicksearch.ui.OriginalSearchBarCompat;
import com.smartisanos.launcher.quicksearch.SearchIndexRepository;
import com.smartisanos.launcher.quicksearch.ui.OriginalQuickSearchResources;
import com.smartisanos.launcher.compat.LauncherUiLanguage;
import com.smartisanos.home.settings.icons.IconPackManager;
import com.smartisanos.home.settings.icons.IconSourceManager;
import com.smartisanos.home.widget.sys.Title;
import com.smartisanos.launcher.data.redirectIcon.RedirectIconDB;
import com.smartisanos.launcher.data.redirectIcon.RedirectIconInfo;
import com.smartisanos.launcher.quickdesktop.QuickDesktopController;
import smartisanos.widget.SwitchEx;
import smartisanos.widget.SettingItemText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import com.smartisanos.home.settings.icons.IconHubSource;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.json.JSONArray;
import org.json.JSONObject;

public final class MaintainedLauncherSettingsHost {
    private static final float DOPPELGANGER_BADGE_BOTTOM_MARGIN = 0.04f;
    static final String LOG_TAG = "MaintainedSettings";
    private static final String QS_PERF_TAG = "QS_PERF";
    private static final String QS_INDEX_TAG = "QS_INDEX";
    public static final String EXTRA_QS_PERF_SESSION = "launcher_qs_perf_session";
    public static final String EXTRA_QS_FORMAL_REQUEST_UPTIME =
            "launcher_qs_formal_request_uptime";
    private static final AtomicLong QS_PERF_SESSION_COUNTER = new AtomicLong();
    private static final Object QUICK_SEARCH_TOKEN_LOCK = new Object();
    private static final HashMap<String, SharedSearchMatchModel> QUICK_SEARCH_MATCH_MODELS =
            new HashMap<String, SharedSearchMatchModel>();
    private static final ArrayList<SharedSearchMatchModel> QUICK_SEARCH_TOKEN_PENDING =
            new ArrayList<SharedSearchMatchModel>();
    private static final ArrayList<WeakReference<QuickSearchTokenReadyListener>>
            QUICK_SEARCH_TOKEN_LISTENERS =
            new ArrayList<WeakReference<QuickSearchTokenReadyListener>>();
    private static Thread sQuickSearchTokenThread;
    private static android.os.Handler sThemePageHandler;
    private static Runnable sThemePageRunnable;
    private static java.util.concurrent.Future<?> sThemePageQuery;
    private static WeakReference<Activity> sThemePollingOwner;
    private static WeakReference<ThemePreviewAdapter> sThemePollingInstalled;
    private static WeakReference<ThemePreviewAdapter> sThemePollingOnline;
    private static volatile String sPendingThemeLoadingThemeId;
    private static ThemeLoadingSystemBarsState sThemeLoadingSystemBars;
    private static boolean sDynamicWeatherLocationPermissionPending;
    private static WeakReference<SettingItemSwitch> sDynamicWeatherLocationPermissionItem;
    private static WeakReference<SettingItemSwitch> sSearchCommonAppsSwitch;
    private static WeakReference<SettingItemSwitch> sSearchContactsSwitch;
    private static boolean sBadgeNotificationAccessDialogShowing;
    private static volatile Resources sSettingsResources;
    private static boolean sSettingsResourcesWarmPending;
    private static List<WeatherBridge.CityResult> sBundledWeatherCities;
    private static File sSettingsApk;
    private static Dialog sLauncherReloadDialog;
    private static final String SETTINGS_ASSET = "settings_maintained/maintained-settings-res.apk";
    static final String SETTINGS_PKG = "com.smartisanos.home";
    private static final String QUICK_SEARCH_PKG = "com.smartisanos.quicksearch";
    private static final String QUICK_SEARCH_DOWNLOAD_URL =
            "https://gitee.com/RANH-F/Smartisan-original-launcher-download/releases/download/launcher-1.4.8/SmartisanQuickSearch.apk";
    private static final String QUICK_SEARCH_INSTALL_ACTION = "com.smartisanos.launcher.action.QUICK_SEARCH_INSTALL_STATUS";
    private static final String UPDATE_INSTALL_ACTION = "com.smartisanos.launcher.action.INSTALL_DOWNLOADED_UPDATE";
    private static final String EXTRA_UPDATE_APK_PATH = "update_apk_path";
    private static final String EXTRA_UPDATE_DOWNLOAD_ID = "update_download_id";
    private static final String EXTRA_SHOW_QUICK_DESKTOP_SETTINGS =
            "launcher_show_quick_desktop_settings";
    private static final String PREF_UPDATE_DOWNLOAD_ID = "launcher_update_download_id";
    private static final String SEARCH_PREFS = "launcher_search_prefs";
    private static final String SEARCH_HISTORY_KEY = "search_history_entries";
    private static final String PROFILE_APPS_PREFS = "launcher_profile_apps";
    private static final String PROFILE_DISABLED_PREFIX = "disabled.";
    private static final String THEME_DOWNLOAD_PREFS = "theme_download_prefs";
    private static final String ICON_OVERRIDE_PREFS = "icon_override_prefs";
    private static final String WALLPAPER_PREFS = "launcher_settings";
    private static final String PREF_WALLPAPER_URI = "launcher_wallpaper_uri";
    private static final String PREF_WALLPAPER_THUMB = "launcher_wallpaper_thumb";
    private static final String PREF_WALLPAPER_READY = "launcher_wallpaper_ready";
    private static final String PREF_WALLPAPER_REFRESH_PENDING = "launcher_wallpaper_refresh_pending";
    private static final String PREF_THEME_RELOAD_LOADING_PENDING = "launcher_theme_reload_loading_pending";
    private static final String PREF_THEME_RELOAD_LOADING_MESSAGE = "launcher_theme_reload_loading_message";
    private static final String PREF_IMPROVED_ICON_ENABLED = "launcher_improved_icon_enabled";
    private static final String KEY_LEGACY_SEARCH_PAGE_ENABLED = "launcher_search_page_enabled";
    public static final String KEY_SWIPE_UP_SEARCH_ENABLED = "swipe_up_search_enabled";
    public static final String KEY_SEARCH_T9_ENABLED = "search_t9_enabled";
    private static final String KEY_SEARCH_COMMON_APPS_ENABLED =
            "launcher_search_common_apps_enabled";
    public static final String KEY_SEARCH_CONTACTS_ENABLED = "search_contacts_enabled";
    public static final String KEY_DOCK_SLIDE_REVERSE_ENABLED = "dock_slide_reverse_enabled";
    static final String KEY_ONE_HAND_PREFER_LEFT = "one_hand_prefer_left";
    static final String KEY_ONE_HAND_DOCK_FLIP_DIRECTION = "one_hand_dock_flip_direction";
    private static final int REQUEST_SEARCH_CONTACTS_PERMISSION = 2456;
    private static final String PREF_SEARCH_CONTACTS_REQUESTED =
            "search_contacts_permission_requested";
    private static final String PREF_SEARCH_USAGE_ACCESS_PENDING =
            "search_usage_access_pending";
    static final String PREF_BACKGROUND_RUNTIME_AUTOSTART_CHECKED =
            "background_runtime_autostart_checked";
    static final String PREF_BACKGROUND_RUNTIME_POWER_CHECKED =
            "background_runtime_power_checked";
    static final String PREF_BACKGROUND_RUNTIME_AUTOSTART_PENDING =
            "background_runtime_autostart_pending";
    static final String PREF_BACKGROUND_RUNTIME_POWER_PENDING =
            "background_runtime_power_pending";
    public static final String KEY_SWIPE_DOWN_SYSTEM_PANELS_ENABLED =
            "swipe_down_system_panels_enabled";
    public static final String KEY_VERTICAL_GESTURE_DIRECTION_REVERSED =
            "vertical_gesture_direction_reversed";
    static final String KEY_DYNAMIC_WEATHER_CALENDAR =
            "launcher_dynamic_weather_calendar_enabled";
    private static final int REQUEST_DYNAMIC_WEATHER_LOCATION = 2414;
    private static final int REQUEST_BACKUP_TREE = 54031;
    private static final int REQUEST_RESTORE_DOCUMENT = 54033;
    private static final int REQUEST_BACKUP_STORAGE_PERMISSION = 54034;
    private static final int STORAGE_PICKER_NONE = 0;
    private static final int STORAGE_PICKER_BACKUP_TREE = 1;
    private static final int STORAGE_PICKER_RESTORE_DOCUMENT = 2;
    static View sPendingBackupPreviewRoot;
    private static int sPendingStoragePicker = STORAGE_PICKER_NONE;
    private static boolean sBackupPreviewPendingAfterTreeSelection;
    private static final String PREF_DYNAMIC_WEATHER_LOCATION_REQUESTED =
            "dynamic_weather_location_permission_requested";
    static final String KEY_BADGE_HIDE = "launcher_hide_badge";
    static final String KEY_BADGE_SWIPE_CLEAN = "launcher_badge_swipe_clean";
    private static final String PREF_BADGE_NOTIFICATION_ACCESS_PENDING =
            "badge_notification_access_pending_target";
    private static final String BADGE_PENDING_NONE = "";
    static final String BADGE_PENDING_REMINDER = "badge_reminder";
    static final String BADGE_PENDING_SWIPE_CLEAN = "badge_swipe_clean";
    private static final String KEY_TRANSPARENT_THEME_ENABLED = "launcher_grid_theme";
    private static final String KEY_TRANSPARENT_WALLPAPER_BLUR = "original_launcher_wallpaper_blur_on";
    private static final String PREF_TRANSPARENT_PREVIOUS_THEME = "transparent_previous_theme";
    private static final String KEY_LAUNCHER_ICON_SIZE = "launcher_icon_size";
    static final String TAG_ICON_SIZE_SUBTITLE = "launcher_icon_size_subtitle";
    static final String KEY_DESKTOP_TEXT_SIZE = "launcher_desktop_text_size";
    static final String TAG_DESKTOP_TEXT_SIZE_SUBTITLE = "launcher_desktop_text_size_subtitle";
    static final String TAG_ICON_PACK_SUBTITLE = "launcher_icon_pack_subtitle";
    private static final String PREF_ICON_SIZE_RUNTIME_DIRTY = "launcher_icon_size_runtime_dirty";
    private static final String PREF_ICON_SIZE_RUNTIME_OLD = "launcher_icon_size_runtime_old";
    private static final String PREF_ICON_SIZE_RUNTIME_NEW = "launcher_icon_size_runtime_new";
    private static final String KEY_DESKTOP_WALLPAPER_URI = "desktop_wallpaper_uri";
    private static final String KEY_LOCKSCREEN_BACKGROUND = "lockscreen_background";
    private static final String PREF_PENDING_CUSTOM_ICON_KEY = "pending_custom_icon_key";
    private static final String PREF_PENDING_ICON_SCROLL_Y = "pending_icon_scroll_y";
    private static final String PREF_PENDING_CUSTOM_ICON_RETURN_SCROLL_Y = "pending_custom_icon_return_scroll_y";
    private static final String PREF_PENDING_CUSTOM_ICON_CHOICE_SCROLL_Y = "pending_custom_icon_choice_scroll_y";
    private static final String PREF_PENDING_CUSTOM_ICON_RESTORE_CHOICE = "pending_custom_icon_restore_choice";
    private static final String EXTRA_PASSWORD_TARGET_PACKAGE = "launcher_password_target_package";
    private static final String EXTRA_PASSWORD_TARGET_CLASS = "launcher_password_target_class";
    private static final String EXTRA_PASSWORD_TARGET_USER = "launcher_password_target_user";
    private static final String EXTRA_PASSWORD_TARGET_SERIAL = "launcher_password_target_serial";
    private static final String EXTRA_PASSWORD_TARGET_SHORTCUT_ID = "launcher_password_target_shortcut_id";
    static final String EXTRA_PASSWORD_SET_MODE = "launcher_password_set_mode";
    private static final int REQUEST_PICK_CUSTOM_ICON = 53026;
    private static final int REQUEST_PICK_ICONHUB = 53036;
    private static final long SETTINGS_CLICK_GUARD_MS = 90L;
    private static long sSettingsClickBlockedUntil;
    private static boolean sIconSizeAppliedThisProcess;
    private static int sRestoreIconPageScrollY = -1;
    private static int sIconPageLoadGeneration;
    private static int sIconPreviewGeneration;
    private static IconPageData sIconPageDataCache;
    private static long sIconPageDataCacheUptime;
    private static java.lang.ref.WeakReference<AppIconAdapter> sActiveAppIconAdapter;
    private static long sImprovedIconGeneration;
    private static final long ICON_PAGE_CACHE_FRESH_MS = 5L * 60L * 1000L;
    private static int sThemePageScrollY = -1;
    private static final LruCache<String, Bitmap> sThemePreviewCache = themeBitmapCache(2 * 1024 * 1024);
    private static final LruCache<String, Bitmap> sThemeLargePreviewCache = themeBitmapCache(8 * 1024 * 1024);
    private static final LruCache<String, Bitmap> sSingleBlockPreviewCache = themeBitmapCache(4 * 1024 * 1024);
    private static boolean sThemeMemoryCallbacksRegistered;
    private static final Map<String, ArrayList<WeakReference<ImageView>>> sThemePreviewFetchPending =
            new HashMap<String, ArrayList<WeakReference<ImageView>>>();
    private static final java.util.concurrent.ExecutorService THEME_PREVIEW_FETCH_EXECUTOR =
            java.util.concurrent.Executors.newFixedThreadPool(2);

    private static LruCache<String, Bitmap> themeBitmapCache(int bytes) {
        return new LruCache<String, Bitmap>(bytes) {
            @Override protected int sizeOf(String key, Bitmap bitmap) {
                return bitmap.getAllocationByteCount();
            }
        };
    }

    private static synchronized void ensureThemeMemoryCallbacks(Context context) {
        if (sThemeMemoryCallbacksRegistered) return;
        Context application = context.getApplicationContext();
        application.registerComponentCallbacks(new ComponentCallbacks2() {
            private final Configuration previous =
                    new Configuration(application.getResources().getConfiguration());

            @Override public void onTrimMemory(int level) {
                if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
                    clearThemePreviews();
                    clearSingleBlockPreviews();
                }
            }
            @Override public void onLowMemory() {
                clearThemePreviews();
                clearSingleBlockPreviews();
            }
            @Override public void onConfigurationChanged(Configuration configuration) {
                refreshSettingsAppearance(configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK);
                int changes = previous.updateFrom(configuration);
                if ((changes & ~android.content.pm.ActivityInfo.CONFIG_UI_MODE) != 0) {
                    clearThemePreviews();
                    clearSingleBlockPreviews();
                }
            }
        });
        sThemeMemoryCallbacksRegistered = true;
    }

    private static void clearThemePreviews() {
        // Views may still display these bitmaps; eviction must never recycle them.
        sThemePreviewCache.evictAll();
        sThemeLargePreviewCache.evictAll();
    }

    private static void clearSingleBlockPreviews() {
        synchronized (sSingleBlockPreviewCache) {
            sSingleBlockPreviewCache.evictAll();
        }
    }
    private static final LruCache<String, Bitmap> sSmartisanIconCache =
            new LruCache<String, Bitmap>(8 * 1024) {
                protected int sizeOf(String key, Bitmap bitmap) {
                    if (bitmap == null) return 0;
                    return Math.max(1, bitmap.getRowBytes() * bitmap.getHeight() / 1024);
                }
            };
    private static final Map<String, Boolean> sSmartisanIconFetchPending = new HashMap<String, Boolean>();
    private static final java.util.HashSet<String> sSmartisanIconRefreshPackages =
            new java.util.HashSet<String>();
    private static boolean sSmartisanIconRefreshScheduled;
    private static boolean sDoppelgangerBootstrapScheduled;
    private static boolean sDoppelgangerIconRefreshRunning;
    private static long sThemeChangeGuardUntilUptime;
    private static boolean sProcessCompatApplied;
    private static Object sLastNavigationWindowToken;
    private static boolean sLastHideNavigationBar;
    private static int sLastSystemUiVisibility = Integer.MIN_VALUE;
    private static int sLastNavigationBarColor = Integer.MIN_VALUE;
    private static Boolean sLastBadgeHidden;
    private static WeakReference<Activity> sDeferredLauncherActivity;
    private static WeakReference<Activity> sPendingReloadSettingsActivity;
    private static WeakReference<View> sBackgroundRuntimePageRoot;
    private static WeakReference<Resources> sBackgroundRuntimePageResources;
    private static volatile boolean sLauncherResumeReportPending;
    private static boolean sLauncherFirstFrameReady;
    private static boolean sDeferredLauncherTasksPosted;
    private static volatile boolean sLauncherPageTasksPosted;
    private static final Object SETTINGS_BACK_LOCK = new Object();
    private static SettingsBackEntry sSettingsBackEntry;
    private static Activity sSystemSettingsBackOwner;
    private static Object sSystemSettingsBackCallback;
    private static final Map<Activity, SettingsHomeGestureState> sSettingsHomeGestures =
            new WeakHashMap<Activity, SettingsHomeGestureState>();
    private static final Map<Activity, SettingsSession> sSettingsSessions =
            new WeakHashMap<Activity, SettingsSession>();

    // A UI session ends only after an ordinary desktop return followed by screen-off.
    static final class SettingsSession {
        boolean resumed;
        boolean returnedToDesktop;
        boolean externalLaunch;
        void resume() { resumed = true; returnedToDesktop = false; externalLaunch = false; }
        void pause() { resumed = false; }
        void desktopReturn() { if (!resumed) returnedToDesktop = true; }
        void externalLaunch() { externalLaunch = true; returnedToDesktop = false; }
        boolean closeOnScreenOff() { return !resumed && returnedToDesktop && !externalLaunch; }
    }

    private static final Map<String, Integer> sSettingsPageScrollStates =
            new HashMap<String, Integer>();
    public static volatile boolean sLauncherFrameReportPending;
    private static final String SMARTISAN_ICON_CACHE_PREFS = "online_icon_cache_v4";
    private static final String SMARTISAN_ICON_CACHE_DIR = "online_icon_cache_v4";
    private static final String ICON_RASTER_REVISION_PREF = "icon_raster_revision";
    private static final String ICON_RASTER_REVISION = "composer:v2|geometry:v"
            + IconVisualMetrics.REVISION + "|unified-outer-envelope:v2|resize-equals-origin"
            + "|sources:" + SMARTISAN_ICON_CACHE_DIR;
    private static Map<String, List<String>> sIconVariants;
    // Mirrors can fail temporarily. A week-long miss cache made recognized
    // system apps (notably vendor Gallery aliases) look permanently unknown.
    private static final long SMARTISAN_ICON_MISS_RETRY_MS = 60L * 60L * 1000L;
    private static final java.util.concurrent.ExecutorService SMARTISAN_ICON_FETCH_EXECUTOR =
            // Launcher usually needs dozens of independent small PNG files on
            // first run. Two workers made later desktop rows wait behind slow
            // mirrors; six remains modest while removing most queue latency.
            java.util.concurrent.Executors.newFixedThreadPool(6);
    private static final String THEME_DOWNLOAD_BASE =
            "https://gitee.com/RANH-F/Smartisan-original-launcher-download/releases/download/themes-v1/";
    private static final String UPDATE_RELEASE_API =
            "https://icon.fangbianmian.fun/v1/app/release?package_name=com.smartisanos.launcher";
    private static final String UPDATE_NOTIFICATION_CHANNEL = "launcher_update_download";
    private static final int UPDATE_NOTIFICATION_ID = 53046;
    private static final int UPDATE_INSTALL_NOTIFICATION_ID = 53047;
    private static final ThemeEntry[] LOCAL_THEMES = new ThemeEntry[]{
            new ThemeEntry("smartisan_theme_black", "com.smartisanos.home", "经典黑", true),
    };
    private static final ThemeEntry[] ONLINE_THEMES = new ThemeEntry[]{
            new ThemeEntry("smartisan_theme_blue", "com.smartisanos.launcher.theme.blue", "蓝色", false),
            new ThemeEntry("smartisan_theme_light_blue", "com.smartisanos.launcher.theme.lightblue", "经典蓝", false),
            theme("smartisan_theme_aero", "毛玻璃"),
            theme("smartisan_theme_grid", "格子"),
            theme("smartisan_theme_leaf", "叶绿"),
            theme("smartisan_theme_dark_wood", "胡桃木"),
            theme("smartisan_theme_light_gold", "浅金"),
            theme("smartisan_theme_blue_green", "蓝绿"),
            theme("smartisan_theme_dark_gray", "深灰"),
            theme("smartisan_theme_deep_blue", "深蓝"),
            theme("smartisan_theme_fibre", "纤维"),
            theme("smartisan_theme_lake", "湖绿"),
            theme("smartisan_theme_bamboo", "竹青"),
            theme("smartisan_theme_raven", "鸦青"),
            theme("smartisan_theme_wine_red", "酒红"),
            theme("smartisan_theme_indigo", "靛蓝"),
            theme("smartisan_theme_leather", "皮革"),
            theme("smartisan_theme_light_wood", "桦木"),
            theme("smartisan_theme_red", "红色"),
            theme("smartisan_theme_orange", "橙色"),
            theme("smartisan_theme_yellow", "黄色"),
            theme("smartisan_theme_green", "绿色"),
            theme("smartisan_theme_cyan", "青色"),
            theme("smartisan_theme_purple", "紫色"),
            theme("smartisan_theme_strip", "灰岩"),
            theme("smartisan_theme_clay", "褐色"),
            theme("LiteraryBrown", "文艺棕"),
            theme("LiteraryCyan", "文艺青"),
            theme("LiteraryGreen", "文艺绿"),
            theme("LiteraryPink", "文艺粉"),
            theme("LiteraryPurple", "文艺紫"),
            theme("LiteraryRed", "文艺红"),
            theme("LiteraryWhite", "文艺白"),
            theme("LiteraryYellow", "文艺黄"),
    };

    private static ThemeEntry theme(String id, String name) {
        return new ThemeEntry(id, idToPackageName(id), name, false);
    }

    private MaintainedLauncherSettingsHost() {
    }

    private static final class SettingsBackEntry {
        final WeakReference<Activity> owner;
        final String page;
        final Runnable action;
        boolean dispatching;

        SettingsBackEntry(Activity activity, String page, Runnable action) {
            owner = new WeakReference<Activity>(activity);
            this.page = page == null ? "unknown" : page;
            this.action = action;
        }
    }

    public static void registerSettingsBackActionPublic(Activity activity, String page,
                                                         Runnable action) {
        if (activity == null) return;
        synchronized (SETTINGS_BACK_LOCK) {
            if (action == null) {
                SettingsBackEntry current = sSettingsBackEntry;
                Activity owner = current == null ? null : current.owner.get();
                if (owner == null || owner == activity) sSettingsBackEntry = null;
                Log.i("SettingsNavigation", "SETTINGS_BACK_CLEAR page=" + page
                        + " activity=" + activity.getClass().getSimpleName());
                syncSystemSettingsBackCallback(activity, false);
                return;
            }
            sSettingsBackEntry = new SettingsBackEntry(activity, page, action);
        }
        syncSystemSettingsBackCallback(activity, true);
        Log.i("SettingsNavigation", "SETTINGS_BACK_REGISTER page=" + page
                + " activity=" + activity.getClass().getSimpleName());
    }

    private static void syncSystemSettingsBackCallback(Activity activity, boolean intercept) {
        if (Build.VERSION.SDK_INT < 33 || LauncherSettingsOverlayHost.isLauncherActivity(activity)) return;
        Api33SettingsBack.set(activity, intercept);
    }

    private static final class Api33SettingsBack {
        static void set(final Activity activity, boolean intercept) {
            if (!intercept && sSystemSettingsBackOwner != activity) return;
            if (sSystemSettingsBackOwner != null && sSystemSettingsBackCallback != null) {
                sSystemSettingsBackOwner.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                        (android.window.OnBackInvokedCallback) sSystemSettingsBackCallback);
                sSystemSettingsBackOwner = null;
                sSystemSettingsBackCallback = null;
            }
            if (!intercept) return;
            android.window.OnBackInvokedCallback callback = new android.window.OnBackInvokedCallback() {
                @Override public void onBackInvoked() {
                    if (!handleSettingsBackPublic(activity)) activity.finish();
                }
            };
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            sSystemSettingsBackOwner = activity;
            sSystemSettingsBackCallback = callback;
        }
    }

    public static boolean handleSettingsBackPublic(Activity activity) {
        if (activity == null) return false;
        final SettingsBackEntry entry;
        synchronized (SETTINGS_BACK_LOCK) {
            entry = sSettingsBackEntry;
            if (entry == null) {
                Log.i("SettingsNavigation", "SETTINGS_BACK_NO_ACTION activity="
                        + activity.getClass().getSimpleName());
                return false;
            }
            Activity owner = entry.owner.get();
            if (owner != activity) {
                Log.w("SettingsNavigation", "SETTINGS_BACK_OWNER_MISMATCH expected="
                        + (owner == null ? "null" : owner.getClass().getSimpleName())
                        + " actual=" + activity.getClass().getSimpleName());
                if (owner == null) sSettingsBackEntry = null;
                return false;
            }
            if (entry.action == null) return false;
            if (entry.dispatching) {
                Log.w("SettingsNavigation", "SETTINGS_BACK_DUPLICATE_BLOCKED page=" + entry.page);
                return true;
            }
            entry.dispatching = true;
        }
        try {
            Log.i("SettingsNavigation", "SETTINGS_BACK_DISPATCH page=" + entry.page
                    + " source=activity_back");
            entry.action.run();
            Log.i("SettingsNavigation", "SETTINGS_BACK_HANDLED page=" + entry.page);
            return true;
        } catch (Throwable error) {
            Log.e("SettingsNavigation", "SETTINGS_BACK_ACTION_FAILED page=" + entry.page, error);
            return true;
        } finally {
            synchronized (SETTINGS_BACK_LOCK) {
                entry.dispatching = false;
            }
        }
    }

    public static boolean hasSettingsBackActionPublic(Activity activity) {
        synchronized (SETTINGS_BACK_LOCK) {
            return sSettingsBackEntry != null
                    && sSettingsBackEntry.owner.get() == activity
                    && sSettingsBackEntry.action != null;
        }
    }

    public static void clearSettingsBackActionPublic(Activity activity) {
        if (activity == null) return;
        syncSystemSettingsBackCallback(activity, false);
        synchronized (sSettingsHomeGestures) {
            sSettingsHomeGestures.remove(activity);
        }
        synchronized (SETTINGS_BACK_LOCK) {
            if (sSettingsBackEntry != null && sSettingsBackEntry.owner.get() == activity) {
                sSettingsBackEntry = null;
            }
        }
        synchronized (sSettingsPageScrollStates) {
            sSettingsPageScrollStates.clear();
        }
        Log.i("SettingsNavigation", "SETTINGS_BACK_DESTROY_CLEAR activity="
                + activity.getClass().getSimpleName());
    }

    public static void logSettingsBackFallbackPublic(Activity activity) {
        Log.i("SettingsNavigation", "SETTINGS_BACK_FALLBACK_FINISH page=MAIN activity="
                + (activity == null ? "null" : activity.getClass().getSimpleName()));
    }

    private static boolean ownsSettingsSession(Activity activity) {
        return activity != null && "com.smartisanos.launcher.theme.ThemeChooserActivity"
                .equals(activity.getClass().getName());
    }

    public static void onSettingsExternalLaunch(Activity activity) {
        if (!ownsSettingsSession(activity)) return;
        SettingsSession session = sSettingsSessions.get(activity);
        if (session != null) session.externalLaunch();
    }

    public static void onSettingsHostPaused(Activity activity) {
        SettingsSession session = sSettingsSessions.get(activity);
        if (session != null) session.pause();
        if (sCurrentIconLibraryPage != null && sCurrentIconPageOwner != null && sCurrentIconPageOwner.get() == activity)
            sCurrentIconLibraryPage.pause();
        if (sThemePollingOwner != null && sThemePollingOwner.get() == activity) {
            pauseThemePagePolling();
        }
    }

    public static void onSettingsDesktopResumed(Activity launcher) {
        SmartisanToast.trackActivity(launcher);
        PowerManager power = (PowerManager) launcher.getSystemService(Context.POWER_SERVICE);
        android.app.KeyguardManager keyguard = (android.app.KeyguardManager)
                launcher.getSystemService(Context.KEYGUARD_SERVICE);
        // A HOME window restored underneath Keyguard is not a user desktop return.
        if (power == null || !power.isInteractive() || keyguard == null
                || keyguard.isKeyguardLocked()) return;
        // A real HOME return ends the external request without delayed notifications.
        checkDefaultHomeReturn(launcher);
        for (SettingsSession session : sSettingsSessions.values()) session.desktopReturn();
    }

    public static void onSettingsScreenOff() {
        for (Activity activity : new ArrayList<Activity>(sSettingsSessions.keySet())) {
            SettingsSession session = sSettingsSessions.get(activity);
            if (activity == null || session == null || !session.closeOnScreenOff()
                    || activity.isFinishing() || activity.isDestroyed()) continue;
            // Backup/restore work owns its completion UI until the operation finishes.
            if (sPendingBackupPreviewRoot != null
                    || com.smartisanos.launcher.backup.BackupOperationLock.isBusy()) continue;
            Log.i("SettingsNavigation", "SETTINGS_SESSION_END reason=DESKTOP_SCREEN_OFF");
            onSettingsHostDestroyed(activity);
            activity.finish();
        }
    }

    public static void onSettingsHostDestroyed(Activity activity) {
        LauncherSettingsOverlayHost.clearMainRoot(activity);
        clearSettingsBackActionPublic(activity);
        if (sRestoreListenerOwner != null && sRestoreListenerOwner.get() == activity) {
            DesktopRestoreController.detachListener(sRestoreListener);
            sRestoreListener = null;
            sRestoreListenerOwner = null;
        }
        if (!ownsSettingsSession(activity)) return;
        sSettingsSessions.remove(activity);
        // Discard only destroyed windows. A replacement Activity may already be visible.
        java.util.Iterator<OpenAppearance> windows = OPEN_APPEARANCES.values().iterator();
        while (windows.hasNext()) {
            if (windows.next().activity.get() == activity) windows.remove();
        }
        if (sCurrentIconPageOwner != null && sCurrentIconPageOwner.get() == activity) {
            cancelCurrentIconPageSession(activity);
        }
        if (sThemePollingOwner != null && sThemePollingOwner.get() == activity) {
            stopThemePagePolling();
        }
        sThemePageScrollY = -1;
        sRestoreIconPageScrollY = -1;
        clearThemePreviews();
    }

    public static void show(Activity activity) {
        SmartisanToast.trackActivity(activity);
        SharedPreferences prefs = activity.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE);
        String returnPage = prefs.getString(PREF_DEFAULT_HOME_RETURN_PAGE, "");
        Intent intent = activity.getIntent();
        if (returnPage.startsWith("DEFAULT_HOME")
                && (intent == null || (!intent.getBooleanExtra("launcher_show_search", false)
                && !intent.getBooleanExtra(EXTRA_SHOW_QUICK_DESKTOP_SETTINGS, false)
                && (intent.getAction() == null || Intent.ACTION_MAIN.equals(intent.getAction()))))) {
            showDefaultHomePage(activity, false);
            return;
        }
        show(activity, -1, false);
    }

    public static boolean keepSettingsPageOnDesktopReturn(Activity activity, Intent intent) {
        if (activity == null || intent == null
                || intent.getBooleanExtra("launcher_show_search", false)
                || intent.getBooleanExtra(EXTRA_SHOW_QUICK_DESKTOP_SETTINGS, false)) return false;
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return false;
        View current = content.getChildAt(content.getChildCount() - 1);
        if (current == null || !(current.getTag() instanceof String)) return false;
        boolean defaultHomeReturn = isDefaultHomePage(settingsPageId(current))
                && (intent.getAction() == null || Intent.ACTION_MAIN.equals(intent.getAction()));
        if (!defaultHomeReturn
                && (!Intent.ACTION_MAIN.equals(intent.getAction())
                || !intent.hasCategory(Intent.CATEGORY_LAUNCHER))) return false;
        while (content.getChildCount() > 1) {
            View stale = content.getChildAt(0);
            stale.animate().cancel();
            content.removeViewAt(0);
        }
        current.animate().cancel();
        current.setTranslationX(0f);
        current.setLayerType(View.LAYER_TYPE_NONE, null);
        ScrollView scroll = firstScrollView(current);
        Log.i("SettingsNavigation", "SETTINGS_PAGE_RETAIN_ON_TASK_RETURN page="
                + current.getTag() + " scrollY=" + (scroll == null ? 0 : scroll.getScrollY()));
        return true;
    }

    private static final class SettingsHomeGestureState {
        boolean fromBottom;
        boolean consuming;
        float downRawX;
        float downRawY;
    }

    public static boolean blockSettingsHomeGestureScroll(Activity activity, MotionEvent event) {
        if (activity == null || event == null) return false;
        final SettingsHomeGestureState state;
        synchronized (sSettingsHomeGestures) {
            SettingsHomeGestureState existing = sSettingsHomeGestures.get(activity);
            if (existing == null) {
                existing = new SettingsHomeGestureState();
                sSettingsHomeGestures.put(activity, existing);
            }
            state = existing;
        }
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            View decor = activity.getWindow().getDecorView();
            float guard = 48f * activity.getResources().getDisplayMetrics().density;
            state.fromBottom = event.getY() >= decor.getHeight() - guard;
            state.downRawX = event.getRawX();
            state.downRawY = event.getRawY();
            state.consuming = false;
        } else if (action == MotionEvent.ACTION_MOVE && state.fromBottom && !state.consuming) {
            float threshold = 4f * activity.getResources().getDisplayMetrics().density;
            float horizontal = Math.abs(event.getRawX() - state.downRawX);
            float upward = state.downRawY - event.getRawY();
            // A bottom control that owns a horizontal drag keeps that gesture.
            if (horizontal > threshold && horizontal > Math.abs(upward)) {
                state.fromBottom = false;
            } else if (upward > threshold && upward > horizontal) {
                MotionEvent cancel = MotionEvent.obtain(event);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                activity.getWindow().superDispatchTouchEvent(cancel);
                cancel.recycle();
                state.consuming = true;
                Log.i("SettingsNavigation", "SETTINGS_HOME_GESTURE_BLOCK_SCROLL");
            }
        }
        boolean consumed = state.consuming;
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            state.fromBottom = false;
            state.consuming = false;
        }
        return consumed;
    }

    public static void showLauncherMainPage(Activity activity) {
        show(activity, -1, false);
    }

    static void show(Activity activity, int restoreScrollY) {
        show(activity, restoreScrollY, false);
    }

    static void show(Activity activity, int restoreScrollY, boolean animateBack) {
        if (LauncherSettingsOverlayHost.isLauncherActivity(activity)
                && !LauncherSettingsOverlayHost.isShowing(activity)) return;
        try {
            cancelScheduledLauncherRestart(activity);
            Intent intent = activity.getIntent();
            if (intent != null && UPDATE_INSTALL_ACTION.equals(intent.getAction())) {
                long downloadId = intent.getLongExtra(EXTRA_UPDATE_DOWNLOAD_ID, -1);
                String path = intent.getStringExtra(EXTRA_UPDATE_APK_PATH);
                intent.setAction(null);
                intent.removeExtra(EXTRA_UPDATE_DOWNLOAD_ID);
                intent.removeExtra(EXTRA_UPDATE_APK_PATH);
                tuneWindow(activity);
                if (downloadId != -1) {
                    installVerifiedUpdateApk(activity, downloadId);
                } else if (!TextUtils.isEmpty(path)) {
                    installVerifiedUpdateApkFile(activity, new File(path));
                } else {
                    SmartisanToast.show(activity, "未找到下载的安装包，请重新下载", Toast.LENGTH_SHORT);
                }
                return;
            }
            if (intent != null && intent.getBooleanExtra("launcher_show_search", false)) {
                long searchSession = intent.getLongExtra(EXTRA_QS_PERF_SESSION, 0L);
                intent.removeExtra("launcher_show_search");
                intent.removeExtra(EXTRA_QS_PERF_SESSION);
                qsPerf(searchSession, "QS_ACTIVITY_START");
                tuneWindow(activity);
                SearchPage.showSearchPage(activity, searchSession);
                return;
            }
            if (intent != null && intent.getBooleanExtra(
                    EXTRA_SHOW_QUICK_DESKTOP_SETTINGS, false)) {
                intent.removeExtra(EXTRA_SHOW_QUICK_DESKTOP_SETTINGS);
                tuneWindow(activity);
                showQuickDesktopSettingsPage(activity);
                return;
            }
            armSettingsClickGuard();
            tuneWindow(activity);
            SettingsResourceContext context = createSettingsContext(activity);
            Resources resources = context.getResources();
            View root = LauncherSettingsOverlayHost.takeMainRootForNewSession(activity);
            if (root == null) root = inflate(activity, context, "setting_main");
            root.setTag("MAIN");
            bindPage(activity, resources, root);
            LauncherSettingsOverlayHost.rememberMainRoot(activity, root);
            tuneScrollBars(root);
            setSettingsContentView(activity, context, resources, root, !animateBack, animateBack);
            registerSettingsBackActionPublic(activity, "MAIN", null);
            restoreScroll(root, restoreScrollY);
            scheduleInitialSettingsMigrationsIfIdle(activity);
        } catch (Throwable t) {
            showFailure(activity, t);
        }
    }

    private static void scheduleInitialSettingsMigrationsIfIdle(Context context) {
        if (context == null) {
            return;
        }
        final Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            public void run() {
                if (app == null) {
                    return;
                }
                new Thread(new Runnable() {
                    public void run() {
                        try {
                            Thread.currentThread().setPriority(Thread.MIN_PRIORITY);
                        } catch (Throwable ignored) {
                        }
                        migrateBuiltinIconDefaults(app);
                        migrateOldOriginalIconDefaults(app);
                        migrateIconPackDefault(app);
                    }
                }, "MaintainedSettingsInit").start();
            }
        }, 15000);
    }

    private static void migrateBuiltinIconDefaults(Context context) {
        if (context == null) {
            return;
        }
        final String key = "maintained_builtin_icon_defaults_v1";
        SharedPreferences prefs = context.getSharedPreferences(ICON_OVERRIDE_PREFS, Context.MODE_PRIVATE);
        if (prefs.getBoolean(key, false)) {
            return;
        }
        if (!isImprovedIconEnabled(context)) {
            prefs.edit().putBoolean(key, true).apply();
            return;
        }
        try {
            SettingsResourceContext settings = createSettingsContext(context);
            Resources resources = settings.getResources();
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            int flags = Build.VERSION.SDK_INT >= 23 ? 0x00020000 : 0;
            List<ResolveInfo> apps = context.getPackageManager().queryIntentActivities(intent, flags);
            for (int i = 0; i < apps.size(); i++) {
                ResolveInfo info = apps.get(i);
                ActivityInfo ai = info == null ? null : info.activityInfo;
                if (ai == null || ai.packageName == null || ai.name == null || !shouldShowIconEntry(info)) {
                    continue;
                }
                RedirectIconInfo redirect = RedirectIconDB.getRedirectIconInfo(context, ai.packageName, ai.name);
                if (redirect != null && RedirectIconDB.MODE_ORIGINAL.equals(RedirectIconDB.modeOf(redirect))
                        && smartisanIconDrawable(context, info, resources) != null) {
                    RedirectIconDB.updateIconStatus(context, ai.packageName, ai.name, true);
                }
            }
        } catch (Throwable ignored) {
        }
        prefs.edit().putBoolean(key, true).apply();
    }

    private static void migrateOldOriginalIconDefaults(Context context) {
        if (context == null) {
            return;
        }
        final String key = "maintained_builtin_icon_defaults_v3";
        SharedPreferences prefs = context.getSharedPreferences(ICON_OVERRIDE_PREFS, Context.MODE_PRIVATE);
        if (prefs.getBoolean(key, false)) {
            return;
        }
        if (!isImprovedIconEnabled(context)) {
            prefs.edit().putBoolean(key, true).apply();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            int flags = Build.VERSION.SDK_INT >= 23 ? 0x00020000 : 0;
            List<ResolveInfo> apps = context.getPackageManager().queryIntentActivities(intent, flags);
            for (int i = 0; i < apps.size(); i++) {
                ResolveInfo info = apps.get(i);
                ActivityInfo ai = info == null ? null : info.activityInfo;
                if (ai == null || ai.packageName == null || ai.name == null || !shouldShowIconEntry(info)) {
                    continue;
                }
                RedirectIconInfo redirect = RedirectIconDB.getRedirectIconInfo(context, ai.packageName, ai.name);
                if (redirect != null && RedirectIconDB.MODE_ORIGINAL.equals(RedirectIconDB.modeOf(redirect))) {
                    RedirectIconDB.updateAutoIcon(context, ai.packageName, ai.name);
                }
            }
        } catch (Throwable ignored) {
        }
        prefs.edit().putBoolean(key, true).apply();
    }

    private static void migrateIconPackDefault(Context context) {
        if (context == null) {
            return;
        }
        final String key = "maintained_icon_pack_default_disabled_v1";
        SharedPreferences prefs = context.getSharedPreferences(ICON_OVERRIDE_PREFS, Context.MODE_PRIVATE);
        if (prefs.getBoolean(key, false)) {
            return;
        }
        try {
            Class<?> cls = Class.forName("com.smartisanos.home.settings.icons.IconPackManager");
            String pkg = (String) cls.getMethod("getSelectedIconPackPackage", Context.class).invoke(null, context);
            if (pkg == null || pkg.length() == 0) {
                cls.getMethod("setSelectedIconPackPackage", Context.class, String.class)
                        .invoke(null, context, "__disabled__");
            }
        } catch (Throwable ignored) {
        }
        prefs.edit().putBoolean(key, true).apply();
    }

    public static void maybeRefreshLauncherIcons(Context context) {
        if (context == null) {
            return;
        }
        if (!com.smartisanos.home.settings.icons.IconPackManager
                .isIconPackSelectionEnabled(context)) {
            return;
        }
        final Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
        final String key = "maintained_icon_loader_refresh_v2";
        try {
            SharedPreferences prefs = app.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE);
            if (prefs.getBoolean(key, false)) {
                return;
            }
            prefs.edit().putBoolean(key, true).apply();
        } catch (Throwable ignored) {
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                // Match the maintained launcher: enumerate installed icon packs
                // and cache their mappings only. This never downloads icons.
                try {
                    Class.forName("com.smartisanos.home.settings.icons.IconPackManager")
                            .getMethod("warmUpIconPackList", Context.class).invoke(null, app);
                } catch (Throwable ignored) {
                }
            }
        }, "IconPackWarmup").start();
    }

    public static void scheduleDoppelgangerBootstrap(Context context) {
        if (context == null) {
            return;
        }
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (sDoppelgangerBootstrapScheduled) {
                return;
            }
            sDoppelgangerBootstrapScheduled = true;
        }
        final Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
        bootstrapDoppelgangerPackages(app);
    }

    private static void bootstrapDoppelgangerPackages(final Context context) {
        if (context == null) {
            return;
        }
        new Thread(new Runnable() {
            public void run() {
                HashMap<Integer, HashMap<String, Boolean>> packagesByUser =
                        new HashMap<Integer, HashMap<String, Boolean>>();
                List<ProfileAppEntry> entries = discoverProfileApps(context, true);
                for (ProfileAppEntry entry : entries) {
                    if (entry != null && isProfileAppEnabled(context, entry)) {
                        addDoppelgangerPackage(packagesByUser, entry.userId, entry.packageName);
                        removeLegacyProfileShortcutRows(context, entry);
                        ArrayList params = new ArrayList();
                        params.add(entry.packageName);
                        params.add(Integer.valueOf(entry.userId));
                        postDatabaseUserPackageAdded(params);
                        // Existing clone rows keep their cached bitmap on ADDED.
                        // CHANGED rebuilds it from the primary app's current icon.
                        postDatabaseUserPackageChanged(params);
                    }
                }
                if (!packagesByUser.isEmpty()) {
                    requestLauncherFrameFromContext(context);
                }
            }
        }, "DoppelgangerBootstrap").start();
    }

    public static List safeInstalledPackagesForDoppelganger(Context context) {
        ArrayList out = new ArrayList();
        if (context == null) {
            com.smartisanos.launcher.model.LauncherModelRepository.noteStartupQueryIssue("context_missing");
            return out;
        }
        PackageManager pm = context.getPackageManager();
        if (pm == null) {
            com.smartisanos.launcher.model.LauncherModelRepository.noteStartupQueryIssue("package_manager_missing");
            return out;
        }
        try {
            Method method = PackageManager.class.getMethod("getInstalledPackagesAsUser",
                    Integer.TYPE, Integer.TYPE);
            Object list = method.invoke(pm, 0, 10);
            if (list instanceof List) {
                addPackageInfos(out, (List) list);
            }
        } catch (Throwable ignored) {
            com.smartisanos.launcher.model.LauncherModelRepository.noteStartupQueryIssue("installed_packages_as_user");
        }
        try {
            List list = pm.getInstalledPackages(0);
            if (list != null) {
                addPackageInfos(out, list);
            }
        } catch (Throwable ignored) {
            com.smartisanos.launcher.model.LauncherModelRepository.noteStartupQueryIssue("installed_packages");
        }
        try {
            Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
            launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            List activities = pm.queryIntentActivities(launcherIntent, 0);
            if (activities != null) {
                for (int i = 0; i < activities.size(); i++) {
                    Object item = activities.get(i);
                    if (!(item instanceof ResolveInfo)) {
                        continue;
                    }
                    ResolveInfo info = (ResolveInfo) item;
                    if (info.activityInfo == null || info.activityInfo.packageName == null) {
                        continue;
                    }
                    try {
                        PackageInfo packageInfo = pm.getPackageInfo(info.activityInfo.packageName, 0);
                        addPackageInfo(out, packageInfo);
                    } catch (Throwable ignored) {
                        com.smartisanos.launcher.model.LauncherModelRepository.noteStartupQueryIssue("activity_package_info");
                    }
                }
            }
        } catch (Throwable ignored) {
            com.smartisanos.launcher.model.LauncherModelRepository.noteStartupQueryIssue("launcher_activity_scan");
        }
        return out;
    }

    private static void addPackageInfos(ArrayList out, List packages) {
        if (out == null || packages == null) {
            return;
        }
        for (int i = 0; i < packages.size(); i++) {
            Object item = packages.get(i);
            if (item instanceof PackageInfo) {
                addPackageInfo(out, (PackageInfo) item);
            }
        }
    }

    private static void addPackageInfo(ArrayList out, PackageInfo packageInfo) {
        if (out == null || packageInfo == null || packageInfo.packageName == null) {
            return;
        }
        for (int i = 0; i < out.size(); i++) {
            Object item = out.get(i);
            if (item instanceof PackageInfo) {
                PackageInfo existing = (PackageInfo) item;
                if (packageInfo.packageName.equals(existing.packageName)) {
                    return;
                }
            }
        }
        out.add(packageInfo);
    }

    public static List safeQueryIntentActivitiesForUser(PackageManager pm, Intent intent, int flags, int userId) {
        ArrayList out = new ArrayList();
        if (pm == null || intent == null) {
            return out;
        }
        if (userId > 0 && Build.VERSION.SDK_INT >= 21) {
            try {
                Context context = currentApplicationContext();
                LauncherApps launcherApps = context == null ? null
                        : (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
                List<UserHandle> profiles = launcherApps == null ? null : launcherApps.getProfiles();
                if (profiles != null) {
                    for (UserHandle profile : profiles) {
                        if (profile == null || userIdentifier(profile) != userId) {
                            continue;
                        }
                        List<LauncherActivityInfo> activities = launcherApps.getActivityList(
                                intent.getPackage(), profile);
                        if (activities != null) {
                            for (LauncherActivityInfo activity : activities) {
                                ResolveInfo resolved = resolveInfoFromLauncherActivity(pm, activity, flags);
                                if (resolved != null) {
                                    out.add(resolved);
                                }
                            }
                        }
                        logOperation(context, "PROFILE_QUERY", "launcher_apps userId=" + userId
                                + ", package=" + intent.getPackage() + ", count=" + out.size());
                        return out;
                    }
                }
            } catch (Throwable t) {
                logOperation(currentApplicationContext(), "PROFILE_QUERY",
                        "launcher_apps_failed userId=" + userId + ", error=" + shortError(t));
            }
        }
        try {
            Method method = PackageManager.class.getMethod("queryIntentActivitiesAsUser",
                    Intent.class, Integer.TYPE, Integer.TYPE);
            Object list = method.invoke(pm, intent, flags, userId);
            if (list instanceof List) {
                return (List) list;
            }
        } catch (Throwable ignored) {
        }
        try {
            List list = pm.queryIntentActivities(intent, flags);
            if (list != null) {
                out.addAll(list);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static List queryProfileLauncherActivities(Context context, String packageName, int userId) {
        ArrayList out = new ArrayList();
        if (context == null || TextUtils.isEmpty(packageName) || userId <= 0
                || Build.VERSION.SDK_INT < 21) {
            return out;
        }
        try {
            LauncherApps launcherApps =
                    (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            List<UserHandle> profiles = launcherApps == null ? null : launcherApps.getProfiles();
            if (profiles == null) {
                return out;
            }
            PackageManager pm = context.getPackageManager();
            for (UserHandle profile : profiles) {
                if (profile == null || userIdentifier(profile) != userId) {
                    continue;
                }
                List<LauncherActivityInfo> activities = launcherApps.getActivityList(packageName, profile);
                if (activities != null) {
                    for (LauncherActivityInfo activity : activities) {
                        ResolveInfo resolved = resolveInfoFromLauncherActivity(pm, activity, 0);
                        if (resolved != null) {
                            out.add(resolved);
                        }
                    }
                }
                logOperation(context, "PROFILE_QUERY", "direct_context userId=" + userId
                        + ", package=" + packageName + ", count=" + out.size());
                return out;
            }
        } catch (Throwable t) {
            logOperation(context, "PROFILE_QUERY", "direct_context_failed userId=" + userId
                    + ", package=" + packageName + ", error=" + shortError(t));
        }
        return out;
    }

    private static void addDoppelgangerPackage(HashMap<Integer, HashMap<String, Boolean>> packagesByUser,
                                               int userId, String pkg) {
        if (!isDoppelgangerUserId(userId) || pkg == null || pkg.length() == 0) {
            return;
        }
        HashMap<String, Boolean> packages = packagesByUser.get(Integer.valueOf(userId));
        if (packages == null) {
            packages = new HashMap<String, Boolean>();
            packagesByUser.put(Integer.valueOf(userId), packages);
        }
        packages.put(pkg, Boolean.TRUE);
    }

    private static ArrayList<Integer> doppelgangerUserIds(Context context) {
        ArrayList<Integer> out = new ArrayList<Integer>();
        try {
            android.os.UserManager manager =
                    (android.os.UserManager) context.getSystemService(Context.USER_SERVICE);
            if (manager != null) {
                List<UserHandle> profiles = manager.getUserProfiles();
                if (profiles != null) {
                    for (int i = 0; i < profiles.size(); i++) {
                        int id = userIdentifier(profiles.get(i));
                        if (isDoppelgangerUserId(id) && !out.contains(Integer.valueOf(id))) {
                            out.add(Integer.valueOf(id));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        int[] commonCloneUsers = new int[]{10, 999, 888, 100, 95};
        for (int i = 0; i < commonCloneUsers.length; i++) {
            Integer value = Integer.valueOf(commonCloneUsers[i]);
            if (!out.contains(value)) {
                out.add(value);
            }
        }
        return out;
    }

    private static int userIdentifier(UserHandle user) {
        try {
            Object id = UserHandle.class.getMethod("getIdentifier").invoke(user);
            return id instanceof Integer ? ((Integer) id).intValue() : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static boolean isDoppelgangerUserId(int userId) {
        return userId > 0;
    }

    private static UserHandle userHandleForIdentifier(int id) {
        try {
            java.lang.reflect.Constructor<UserHandle> constructor = UserHandle.class.getDeclaredConstructor(Integer.TYPE);
            constructor.setAccessible(true);
            return constructor.newInstance(Integer.valueOf(id));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void postDatabaseUserPackageAdded(ArrayList params) {
        postDatabaseUserPackageEvent("EVENT_USER_PACKAGE_ADDED", params);
    }

    private static void postDatabaseUserPackageChanged(ArrayList params) {
        postDatabaseUserPackageEvent("EVENT_USER_PACKAGE_CHANGED", params);
    }

    private static void refreshEnabledDoppelgangerIcons(final Context context) {
        if (context == null || !hasEnabledProfileApps(context)) {
            return;
        }
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (sDoppelgangerIconRefreshRunning) {
                return;
            }
            sDoppelgangerIconRefreshRunning = true;
        }
        final Context app = context.getApplicationContext() == null
                ? context : context.getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                boolean changed = false;
                try {
                    List<ProfileAppEntry> entries = discoverProfileApps(app, true);
                    for (ProfileAppEntry entry : entries) {
                        if (entry == null || !isProfileAppEnabled(app, entry)) {
                            continue;
                        }
                        ArrayList params = new ArrayList();
                        params.add(entry.packageName);
                        params.add(Integer.valueOf(entry.userId));
                        postDatabaseUserPackageChanged(params);
                        changed = true;
                    }
                } finally {
                    synchronized (MaintainedLauncherSettingsHost.class) {
                        sDoppelgangerIconRefreshRunning = false;
                    }
                }
                if (changed) {
                    requestLauncherFrameFromContext(app);
                }
            }
        }, "DoppelgangerIconRefresh").start();
    }

    private static void postDatabaseUserPackageRemoved(ArrayList params) {
        postDatabaseUserPackageEvent("EVENT_USER_PACKAGE_REMOVED", params);
    }

    private static void postDatabaseUserPackageEvent(String eventName, ArrayList params) {
        WeatherBridge.invalidateWeatherApplicationCache();
        try {
            Class actionClass = Class.forName("com.smartisanos.launcher.data.DatabaseUpdater$Action");
            Object action = java.lang.Enum.valueOf(actionClass, eventName);
            Class updater = Class.forName("com.smartisanos.launcher.data.F");
            updater.getMethod("b", actionClass, List.class, ArrayList.class).invoke(null, action, null, params);
        } catch (Throwable ignored) {
        }
    }

    private static void postDatabaseRefreshEvent() {
        try {
            Class actionClass = Class.forName("com.smartisanos.launcher.data.DatabaseUpdater$Action");
            Object action = java.lang.Enum.valueOf(actionClass, "EVENT_REFRESH");
            Class updater = Class.forName("com.smartisanos.launcher.data.F");
            updater.getMethod("b", actionClass).invoke(null, action);
        } catch (Throwable ignored) {
        }
    }

    static boolean isSettingsDarkMode(Context context) {
        if (context == null || context.getResources() == null) return false;
        Context owner = context;
        while (owner instanceof ContextWrapper && !(owner instanceof Activity)) {
            Context base = ((ContextWrapper) owner).getBaseContext();
            if (base == null || base == owner) break;
            owner = base;
        }
        int night = owner.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return night == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    static void tuneWindow(Activity activity) {
        if (LauncherSettingsOverlayHost.isLauncherActivity(activity)) {
            LauncherSettingsOverlayHost.tuneWindow(activity);
            return;
        }
        boolean darkSettings = isSettingsDarkMode(activity);
        activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        if (Build.VERSION.SDK_INT >= 21) {
            activity.getWindow().setStatusBarColor(darkSettings ? 0xff161618 : 0xfff7f7f7);
        }
        View contentHost = activity.findViewById(android.R.id.content);
        if (contentHost != null) {
            contentHost.setBackgroundColor(darkSettings ? 0xff161618 : 0xfff7f7f7);
        }
        if (Build.VERSION.SDK_INT >= 23) {
            View decor = activity.getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (darkSettings) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (decor.getSystemUiVisibility() != flags) decor.setSystemUiVisibility(flags);
        }
        applyLauncherNavigationBarSetting(activity);
    }

    private static File copySettingsResources(Context context) throws Exception {
        File out = new File(context.getCacheDir(), "maintained-settings-res.apk");
        long updateTime = 0L;
        try {
            updateTime = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0).lastUpdateTime;
        } catch (Throwable ignored) {
        }
        SharedPreferences prefs = context.getSharedPreferences("maintained_settings_res", Context.MODE_PRIVATE);
        long copiedUpdateTime = prefs.getLong("copied_last_update_time", -1L);
        if (out.exists() && out.length() > 0 && copiedUpdateTime == updateTime) {
            return out;
        }
        InputStream in = context.getAssets().open(SETTINGS_ASSET);
        try {
            FileOutputStream fos = new FileOutputStream(out);
            try {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    fos.write(buffer, 0, read);
                }
            } finally {
                fos.close();
            }
        } finally {
            in.close();
        }
        prefs.edit().putLong("copied_last_update_time", updateTime).apply();
        return out;
    }

    private static Resources loadExternalResources(Context base, String apkPath) throws Exception {
        AssetManager assetManager = AssetManager.class.newInstance();
        Method addAssetPath = AssetManager.class.getMethod("addAssetPath", String.class);
        Integer cookie = (Integer) addAssetPath.invoke(assetManager, apkPath);
        if (cookie == null || cookie.intValue() == 0) {
            throw new IllegalStateException("addAssetPath failed: " + apkPath);
        }
        Resources baseRes = base.getResources();
        return new Resources(assetManager, baseRes.getDisplayMetrics(), baseRes.getConfiguration());
    }

    static SettingsResourceContext createSettingsContext(Activity activity) throws Exception {
        Resources resources = settingsResources(activity);
        return new SettingsResourceContext(activity, resources);
    }

    static SettingsResourceContext createSettingsContext(Context context) throws Exception {
        Resources resources = settingsResources(context);
        return new SettingsResourceContext(context, resources);
    }

    static final String PREF_SETTINGS_LANGUAGE = LauncherUiLanguage.PREFERENCE;

    private static void applySettingsLocaleConfiguration(Context context, Resources target) {
        if (context == null || target == null || context.getResources() == null) return;
        try {
            Resources baseRes = context.getResources();
            target.updateConfiguration(LauncherUiLanguage.configuration(context),
                    baseRes.getDisplayMetrics());
        } catch (Throwable ignored) {
        }
    }

    static synchronized Resources settingsResources(Context context) throws Exception {
        if (sSettingsResources != null) {
            applySettingsLocaleConfiguration(context, sSettingsResources);
            return sSettingsResources;
        }
        sSettingsApk = copySettingsResources(context);
        sSettingsResources = loadExternalResources(context, sSettingsApk.getAbsolutePath());
        applySettingsLocaleConfiguration(context, sSettingsResources);
        return sSettingsResources;
    }

    /** Loads an exact drawable from the bundled maintained/original resource archive. */
    public static Drawable loadMaintainedDrawableResource(Context context, String name) {
        if (context == null || TextUtils.isEmpty(name)) return null;
        try {
            Resources resources = settingsResources(context);
            int drawableId = resources.getIdentifier(name, "drawable", SETTINGS_PKG);
            return drawableId == 0 ? null : resources.getDrawable(drawableId).mutate();
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Maintained drawable unavailable: " + name, error);
            return null;
        }
    }

    static View inflate(Activity activity, SettingsResourceContext context, String layoutName) {
        Resources resources = context.getResources();
        int layoutId = resources.getIdentifier(layoutName, "layout", SETTINGS_PKG);
        if (layoutId == 0) {
            throw new Resources.NotFoundException("layout/" + layoutName);
        }
        LayoutInflater inflater = settingsInflater(activity, context);
        return inflater.inflate(layoutId, null);
    }

    private static LayoutInflater settingsInflater(Activity activity, SettingsResourceContext context) {
        LayoutInflater inflater = LayoutInflater.from(activity).cloneInContext(context);
        inflater.setFactory2(new LayoutInflater.Factory2() {
            public View onCreateView(View parent, String name, Context context, android.util.AttributeSet attrs) {
                return onCreateView(name, context, attrs);
            }
            public View onCreateView(String name, Context context, android.util.AttributeSet attrs) {
                if ("com.smartisanos.home.widget.sys.GridViewWithHeaderAndFooter".equals(name)
                        || "com.smartisanos.launcher.theme.ThemePreviewGridView".equals(name)) {
                    return new WrapContentGridView(context, attrs);
                }
                if ("com.smartisanos.home.widget.sys.VideoPlayerView".equals(name)) {
                    ImageView iv = new ImageView(context, attrs);
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    return iv;
                }
                if ("com.smartisanos.home.widget.sys.SelectOptionsView".equals(name)) {
                    return new LinearLayout(context, attrs);
                }
                if ("com.smartisan.moreapps.AppsView".equals(name)) {
                    LinearLayout placeholder = new LinearLayout(context, attrs);
                    placeholder.setVisibility(View.GONE);
                    return placeholder;
                }
                return null;
            }
        });
        return inflater;
    }

    private static void bindPage(Activity activity, Resources resources, View root) {
        MainSettingsPage.bind(activity, resources, root);
    }

    static void showLanguagePage(final Activity activity) {
        LanguageSettingsPage.showLanguagePage(activity);
    }

    static void selectSettingsLanguage(Activity activity, SharedPreferences prefs, String code) {
        if (code.equals(prefs.getString(PREF_SETTINGS_LANGUAGE, ""))) return;
        prefs.edit().putString(PREF_SETTINGS_LANGUAGE, code).commit();
        SearchIndexRepository.onUiLanguageChanged();
        LauncherSettingsOverlayHost.clearMainRoot(activity);
        try {
            settingsResources(activity);
        } catch (Throwable ignored) {
        }
        sImmediateSettingsNavigation = true;
        try {
            showLanguagePage(activity);
        } finally {
            sImmediateSettingsNavigation = false;
        }
    }

    public static void applyLauncherNavigationBarSetting(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        // Existing resume/focus entry shared by Launcher-owned settings and search windows.
        LauncherSettingBridge.applyLauncherWindowRefresh(activity.getWindow());
        if ("com.smartisanos.launcher.Launcher".equals(activity.getClass().getName())) {
            applyNavigationBarIfChanged(activity);
            return;
        }
        applyNavigationBarToWindow(activity, activity.getWindow());
    }

    public static void applyNavigationBarToWindow(Context context, Window window) {
        if (context == null || window == null) return;
        // Keep each page's status-bar and layout policy; only apply the navigation preference.
        View decor = window.getDecorView();
        if (decor == null) return;
        boolean hide = LauncherSettingBridge.readBool(context,
                "launcher_hide_navigation_bar", false);
        int flags = decor.getSystemUiVisibility();
        if (hide) {
            flags |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        } else {
            flags &= ~(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
        if (decor.getSystemUiVisibility() != flags) decor.setSystemUiVisibility(flags);
        if (Build.VERSION.SDK_INT >= 30 && window.getInsetsController() != null) {
            if (hide) window.getInsetsController().hide(
                    android.view.WindowInsets.Type.navigationBars());
            else window.getInsetsController().show(
                    android.view.WindowInsets.Type.navigationBars());
        }
    }

    private static final Object SYSTEM_WALLPAPER_WRITE_LOCK = new Object();
    private static final Object WALLPAPER_SELECTION_LOCK = new Object();
    private static final java.util.concurrent.atomic.AtomicInteger WALLPAPER_PICK_GENERATION =
            new java.util.concurrent.atomic.AtomicInteger();
    private static String sThemeWallpaperRequestKey;
    private static final String PREF_SYSTEM_WALLPAPER_SOURCE = "launcher_system_theme_wallpaper_source_v1";
    private static final String PREF_SYSTEM_WALLPAPER_ID = "launcher_system_theme_wallpaper_id_v1";

    /** Reuses the active theme's original background; never runs image work on HOME resume. */
    public static void ensureThemeSystemWallpaper(final Context context) {
        if (context == null) return;
        Activity starting = sDeferredLauncherActivity == null ? null : sDeferredLauncherActivity.get();
        if (starting != null && !starting.isFinishing() && !starting.isDestroyed()
                && !sLauncherPageTasksPosted) return;
        final Context app = context.getApplicationContext();
        final ThemeWallpaperSource source;
        try {
            source = themeWallpaperSource(app);
        } catch (ReflectiveOperationException error) {
            Log.w(LOG_TAG, "THEME_WALLPAPER_SOURCE_UNAVAILABLE", error);
            return;
        }
        if (source == null) return;
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (source.requestKey.equals(sThemeWallpaperRequestKey)) return;
            sThemeWallpaperRequestKey = source.requestKey;
        }
        THEME_PREVIEW_FETCH_EXECUTOR.execute(new Runnable() {
            @Override public void run() {
                synchronized (SYSTEM_WALLPAPER_WRITE_LOCK) {
                    Bitmap bitmap = null;
                    Bitmap prepared = null;
                    try {
                        if (!isCurrentWallpaperSource(app, source)) return;
                        String fingerprint = source.contentIdentityPrefix + wallpaperSourceDigest(app, source);
                        WallpaperManager manager = WallpaperManager.getInstance(app);
                        SharedPreferences prefs = app.getSharedPreferences(WALLPAPER_PREFS, Context.MODE_PRIVATE);
                        int existingId = Build.VERSION.SDK_INT >= 24
                                ? manager.getWallpaperId(WallpaperManager.FLAG_SYSTEM) : 0;
                        boolean wallpaperCurrent = fingerprint.equals(prefs.getString(PREF_SYSTEM_WALLPAPER_SOURCE, ""))
                                && (Build.VERSION.SDK_INT < 24 || existingId == prefs.getInt(PREF_SYSTEM_WALLPAPER_ID, -1));
                        boolean defaultSourceCurrent = !source.defaultRender
                                || (source.defaultKey.equals(prefs.getString("launcher_theme_default_source", ""))
                                && prefs.getString("launcher_theme_default_uri", "").length() > 0);
                        if (wallpaperCurrent && defaultSourceCurrent) {
                            Log.i(LOG_TAG, "THEME_WALLPAPER_SYNC_ALREADY_CURRENT theme=" + source.themeId);
                            return;
                        }
                        if (source.uri.length() > 0) {
                            bitmap = decodeLauncherWallpaperBitmap(app, source.uri);
                        } else {
                            InputStream input = source.resources.getAssets().open(source.asset);
                            try { bitmap = BitmapFactory.decodeStream(input); }
                            finally { input.close(); }
                        }
                        if (bitmap == null) throw new java.io.IOException("Theme background decode failed");
                        // The original ordinary-theme quad spans the entire window.
                        // User wallpapers retain the existing center-crop policy.
                        prepared = source.uri.length() > 0 ? centerCropToScreen(app, bitmap)
                                : Bitmap.createScaledBitmap(bitmap, source.width, source.height, true);
                        if (prepared == null || !isCurrentWallpaperSource(app, source)) return;
                        if (source.defaultRender && !defaultSourceCurrent) publishDefaultWallpaperSource(app, source, prepared);
                        if (wallpaperCurrent) return;
                        int writtenId = writeSystemWallpaperBitmap(manager, prepared);
                        prefs.edit().putString(PREF_SYSTEM_WALLPAPER_SOURCE, fingerprint)
                                .putInt(PREF_SYSTEM_WALLPAPER_ID, writtenId).commit();
                        Log.i(LOG_TAG, "THEME_WALLPAPER_SYNC_APPLIED theme=" + source.themeId
                                + " source=" + (source.uri.length() > 0 ? "selected" : "theme_asset")
                                + " wallpaperId=" + writtenId + " width=" + prepared.getWidth()
                                + " height=" + prepared.getHeight());
                    } catch (Exception error) {
                        Log.w(LOG_TAG, "THEME_WALLPAPER_SYNC_FAILED theme=" + source.themeId, error);
                        if (isCurrentWallpaperRequest(source)) {
                            new Handler(Looper.getMainLooper()).post(new Runnable() {
                                @Override public void run() {
                                    if (isCurrentWallpaperRequest(source)) SmartisanToast.show(app,
                                            "系统壁纸同步失败，桌面主题已保留", Toast.LENGTH_SHORT);
                                }
                            });
                        }
                    } finally {
                        if (prepared != null && prepared != bitmap) prepared.recycle();
                        if (bitmap != null) bitmap.recycle();
                    }
                }
            }
        });
    }

    private static boolean isCurrentWallpaperRequest(ThemeWallpaperSource source) {
        synchronized (MaintainedLauncherSettingsHost.class) {
            return source.requestKey.equals(sThemeWallpaperRequestKey);
        }
    }

    private static boolean isCurrentWallpaperSource(Context app, ThemeWallpaperSource source)
            throws ReflectiveOperationException {
        ThemeWallpaperSource current = themeWallpaperSource(app);
        return isCurrentWallpaperRequest(source) && current != null
                && source.requestKey.equals(current.requestKey);
    }

    private static ThemeWallpaperSource themeWallpaperSource(Context context)
            throws ReflectiveOperationException {
        Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
        if (constants.getField("ENABLE_LARGE_SCREEN_MODE").getBoolean(null)) return null;
        Class<?> themeManager = Class.forName("com.smartisanos.launcher.theme.X");
        Object theme = themeManager.getMethod("eg").invoke(null);
        if (theme == null) return null;
        boolean transparent = isTransparentThemeEnabled(context);
        // The transparent package's background is an alpha-only overlay, not a wallpaper.
        // Its default image comes from the original saved underlying theme.
        if (transparent && selectedWallpaperUri(context).length() == 0
                && "smartisan_theme_trans".equals(theme.getClass().getField("mId").get(theme))) {
            theme = themeManager.getMethod("fa", String.class).invoke(null, readTransparentPreviousTheme(context));
            if (theme == null) return null;
        }
        Resources resources = (Resources) theme.getClass().getField("mResources").get(theme);
        if (resources == null) return null;
        String id = (String) theme.getClass().getField("mId").get(theme);
        String pkg = (String) theme.getClass().getField("mPackage").get(theme);
        String path = (String) theme.getClass().getField("mPath").get(theme);
        String texture = (String) Class.forName("com.smartisanos.launcher.pb")
                .getMethod("path", String.class).invoke(null, "background.png");
        boolean usesSelected = transparent || "smartisan_theme_aero".equals(id);
        String uri = usesSelected ? selectedWallpaperUri(context) : "";
        if (uri == null) uri = "";
        int width = constants.getField("window_width").getInt(null);
        int height = constants.getField("window_height").getInt(null);
        if (width <= 0 || height <= 0) {
            width = context.getResources().getDisplayMetrics().widthPixels;
            height = context.getResources().getDisplayMetrics().heightPixels;
        }
        if (width <= 0 || height <= 0) return null;
        return new ThemeWallpaperSource(resources, id, String.valueOf(pkg),
                (path == null ? "" : path) + texture, uri, width, height, transparent);
    }

    private static String wallpaperSourceDigest(Context context, ThemeWallpaperSource source)
            throws java.io.IOException, java.security.NoSuchAlgorithmException {
        InputStream input = source.uri.length() > 0
                ? context.getContentResolver().openInputStream(Uri.parse(source.uri))
                : source.resources.getAssets().open(source.asset);
        if (input == null) throw new java.io.IOException("Background source unavailable");
        java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
        try {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
        } finally { input.close(); }
        StringBuilder result = new StringBuilder(64);
        for (byte value : digest.digest()) result.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
        return result.toString();
    }

    private static int writeSystemWallpaperBitmap(WallpaperManager manager, Bitmap bitmap)
            throws java.io.IOException {
        if ((Build.VERSION.SDK_INT >= 23 && !manager.isWallpaperSupported())
                || (Build.VERSION.SDK_INT >= 24 && !manager.isSetWallpaperAllowed())) {
            throw new java.io.IOException("System wallpaper changes are not allowed");
        }
        manager.suggestDesiredDimensions(bitmap.getWidth(), bitmap.getHeight());
        if (Build.VERSION.SDK_INT >= 24) {
            int id = manager.setBitmap(bitmap, new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight()),
                    true, WallpaperManager.FLAG_SYSTEM);
            if (id <= 0 || manager.getWallpaperId(WallpaperManager.FLAG_SYSTEM) != id) {
                throw new java.io.IOException("System wallpaper was not applied");
            }
            return id;
        }
        manager.setBitmap(bitmap);
        return 0;
    }

    private static void invalidateThemeWallpaperSync() {
        synchronized (MaintainedLauncherSettingsHost.class) { sThemeWallpaperRequestKey = null; }
    }

    private static final class ThemeWallpaperSource {
        final Resources resources;
        final String themeId, asset, uri, requestKey, contentIdentityPrefix;
        final int width, height;
        final boolean defaultRender;
        final String defaultKey;
        ThemeWallpaperSource(Resources resources, String id, String pkg, String asset, String uri,
                int width, int height, boolean transparent) {
            this.resources = resources; this.themeId = id; this.asset = asset; this.uri = uri;
            this.width = width; this.height = height;
            defaultRender = uri.length() == 0 && (transparent || "smartisan_theme_aero".equals(id));
            defaultKey = id + ":" + pkg + ":" + asset + ":" + width + "x" + height
                    + ":" + System.identityHashCode(resources);
            String requestIdentity = "v1:" + id + ":" + pkg + ":" + asset + ":" + uri
                    + ":" + width + "x" + height + ":" + transparent + ":";
            requestKey = requestIdentity + System.identityHashCode(resources);
            contentIdentityPrefix = (uri.length() > 0 ? "crop-v1:" : "stretch-v1:")
                    + width + "x" + height + ":";
        }
    }

    public static void applyNavigationBarIfChanged(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        try {
            Window window = activity.getWindow();
            View decor = window.getDecorView();
            if (decor == null) {
                return;
            }
            // Reapply after Window/Insets restoration even when navigation flags are cached.
            LauncherSettingBridge.applyCurrentDesktopStatusBarAppearance(window);
            int visibility = decor.getSystemUiVisibility();
            visibility |= View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
            visibility |= View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
            // Layout behind the navigation bar even when its controls are visible.
            // The preference changes controls, not the size of the Launcher scene.
            visibility |= View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            boolean hideNavigation = LauncherSettingBridge.readBool(
                    activity, "launcher_hide_navigation_bar", false);
            if (hideNavigation) {
                visibility |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
                visibility |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            } else {
                visibility &= ~View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
                visibility &= ~View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            }
            Object windowToken = decor.getWindowToken();
            if (windowToken == null) {
                windowToken = window;
            }
            int navigationBarColor = Build.VERSION.SDK_INT >= 21
                    ? window.getNavigationBarColor() : Color.TRANSPARENT;
            boolean cacheMatches = windowToken == sLastNavigationWindowToken
                    && hideNavigation == sLastHideNavigationBar
                    && visibility == sLastSystemUiVisibility
                    && navigationBarColor == sLastNavigationBarColor;
            boolean flagsMatch = (window.getAttributes().flags
                    & WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS) != 0
                    && (window.getAttributes().flags
                    & WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS) == 0;
            boolean cutoutMatches = Build.VERSION.SDK_INT < 28
                    || window.getAttributes().layoutInDisplayCutoutMode
                    == WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            if (cacheMatches && decor.getSystemUiVisibility() == visibility
                    && flagsMatch && cutoutMatches) {
                return;
            }
            if (decor.getSystemUiVisibility() != visibility) {
                decor.setSystemUiVisibility(visibility);
            }
            if (!flagsMatch) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            }
            if (Build.VERSION.SDK_INT >= 21) {
                if (window.getStatusBarColor() != Color.TRANSPARENT) {
                    window.setStatusBarColor(Color.TRANSPARENT);
                }
                // Keep both system bars on the same Launcher surface while a
                // theme reload recreates the activity. Leaving navigation at
                // the ROM default produced a visibly different bottom strip.
                if (window.getNavigationBarColor() != Color.TRANSPARENT) {
                    window.setNavigationBarColor(Color.TRANSPARENT);
                }
                if (Build.VERSION.SDK_INT >= 29 && window.isNavigationBarContrastEnforced()) {
                    window.setNavigationBarContrastEnforced(false);
                }
            }
            if (Build.VERSION.SDK_INT >= 28 && !cutoutMatches) {
                WindowManager.LayoutParams attrs = window.getAttributes();
                attrs.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                window.setAttributes(attrs);
            }
            sLastNavigationWindowToken = windowToken;
            sLastHideNavigationBar = hideNavigation;
            sLastSystemUiVisibility = visibility;
            sLastNavigationBarColor = Color.TRANSPARENT;
        } catch (Throwable ignored) {
        }
    }

    public static void openLauncherSearch(Context context) {
        openLauncherSearchInternal(context, false);
    }

    public static void openQuickDesktopSettings(Context context) {
        if (context == null) return;
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.setClassName(context.getPackageName(),
                "com.smartisanos.launcher.theme.ThemeChooserActivity");
        intent.putExtra(EXTRA_SHOW_QUICK_DESKTOP_SETTINGS, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    public static boolean isSwipeUpSearchEnabled(Context context) {
        migrateSearchGestureSetting(context);
        return readSystemBool(context, KEY_SWIPE_UP_SEARCH_ENABLED, true);
    }

    static boolean isSearchCommonAppsEnabled(Context context) {
        return readSystemBool(context, KEY_SEARCH_COMMON_APPS_ENABLED, false);
    }

    /** Q7 presentation bridge: reads the existing setting without querying UsageStats. */
    public static boolean shouldShowQuickSearchTopApps(Context context) {
        return isSearchCommonAppsEnabled(context);
    }

    public static void openLauncherSearchFromSwipeUp(Context context) {
        if (!isSwipeUpSearchEnabled(context)) {
            Log.i(LOG_TAG, "SWIPE_UP_SEARCH_DISABLED");
            return;
        }
        Log.i(LOG_TAG, "SWIPE_UP_SEARCH_GESTURE_DETECTED");
        openLauncherSearchInternal(context, true);
        Log.i(LOG_TAG, "SWIPE_UP_SEARCH_LAUNCHED");
    }

    private static void openLauncherSearchInternal(Context context, boolean gestureTriggered) {
        long session = QS_PERF_SESSION_COUNTER.incrementAndGet();
        String source = gestureTriggered ? "SWIPE_UP" : "DIRECT";
        qsShow(session, "QS_SHOW_TRIGGER", gestureTriggered ? "source=gesture" : "source=direct");
        if (gestureTriggered) {
            qsPerf(session, "QS_GESTURE_TRIGGER");
        }
        qsPerf(session, "QS_OPEN_REQUEST");
        Log.i(QS_INDEX_TAG, "QS_FORMAL_ENTRY_REQUEST source=" + source
                + " session=" + session);
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.setClassName(context.getPackageName(),
                    "com.smartisanos.launcher.quicksearch.ui.OriginalQuickSearchActivity");
            intent.putExtra(EXTRA_QS_PERF_SESSION, session);
            intent.putExtra(EXTRA_QS_FORMAL_REQUEST_UPTIME,
                    android.os.SystemClock.elapsedRealtime());
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            if (gestureTriggered && context instanceof Activity) {
                com.smartisanos.launcher.quicksearch.transition.OriginalSearchTransitionHost
                        .open((Activity) context, intent);
            } else {
                context.startActivity(intent);
            }
            Log.i(QS_INDEX_TAG, "QS_FORMAL_ENTRY_TARGET target=ORIGINAL source=" + source
                    + " session=" + session);
        } catch (Throwable t) {
            Log.e(QS_INDEX_TAG, "QS_FORMAL_ENTRY_FALLBACK reason="
                    + t.getClass().getSimpleName() + " session=" + session, t);
            openMaintainedSearchFallback(context, session);
        }
    }

    private static void openMaintainedSearchFallback(Context context, long session) {
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.setClassName(context.getPackageName(),
                    "com.smartisanos.launcher.theme.ThemeChooserActivity");
            intent.putExtra("launcher_show_search", true);
            intent.putExtra(EXTRA_QS_PERF_SESSION, session);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable fallbackError) {
            SmartisanToast.show(context, "无法打开搜索", Toast.LENGTH_SHORT);
        }
    }

    public static void showSearchPage(final Activity activity) {
        Intent intent = activity == null ? null : activity.getIntent();
        SearchPage.showSearchPage(activity, intent == null ? 0L
                : intent.getLongExtra(EXTRA_QS_PERF_SESSION, 0L));
    }

    static Drawable roundedDrawable(int color, int strokeColor, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        drawable.setStroke(1, strokeColor);
        return drawable;
    }

    /** Q7 presentation bridge: preserves component/profile/shortcut identity from Snapshot. */
    public static boolean launchQuickSearchSnapshotEntry(Activity activity,
            com.smartisanos.launcher.quicksearch.SearchEntry source) {
        if (activity == null || source == null) return false;
        UserHandle profileUser = source.userId > 0
                ? resolveLaunchProfile(activity, source.profileSerial) : null;
        return launchSearchEntry(activity, SearchEntry.snapshot(source, null, profileUser), false);
    }

    static void launchSearchEntry(Activity activity, SearchEntry entry) {
        launchSearchEntry(activity, entry, true);
    }

    private static boolean launchSearchEntry(Activity activity, SearchEntry entry,
            boolean finishOnSuccess) {
        try {
            recordSearchHistory(activity, entry);
            com.smartisanos.launcher.badge.BadgeBridge.onPackageLaunched(
                    activity, entry.packageName);
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.setClassName(entry.packageName, entry.className);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            if (shouldVerifySearchLaunch(activity, entry)) {
                openLauncherPasswordForSearchTarget(activity, entry);
                activity.finish();
                return true;
            }
            if (entry.isPinnedShortcut()) {
                LauncherApps launcherApps = (LauncherApps) activity.getSystemService(Context.LAUNCHER_APPS_SERVICE);
                if (launcherApps == null || entry.profileUser == null
                        || (entry.userId > 0 && userIdentifier(entry.profileUser) != entry.userId)) {
                    throw new IllegalStateException("LauncherApps shortcut target unavailable");
                }
                launcherApps.startShortcut(entry.packageName, entry.shortcutId,
                        null, null, entry.profileUser);
            } else {
                int targetUserId = entry.userId > 0 ? entry.userId
                        : (entry.profileUser != null ? userIdentifier(entry.profileUser) : 0);
                startActivityForUser(activity, intent, null, targetUserId);
            }
            if (finishOnSuccess) activity.finish();
            return true;
        } catch (Throwable t) {
            SmartisanToast.show(activity, "无法启动应用", Toast.LENGTH_SHORT);
            return false;
        }
    }

    private static void loadSearchEntries(Context context, ArrayList<SearchEntry> out,
                                          long searchSession) {
        out.clear();
        try {
            PackageManager pm = context.getPackageManager();
            final ArrayList<String> history = readSearchHistory(context);
            final HashMap<String, Long> usageForegroundTimes = readUsageForegroundTimes(context);
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            qsPerf(searchSession, "QS_LOAD_PM_QUERY_BEGIN");
            List<ResolveInfo> infos = pm.queryIntentActivities(intent, 0);
            qsPerf(searchSession, "QS_LOAD_PM_QUERY_END", "count=" + infos.size());
            for (ResolveInfo info : infos) {
                if (info == null || info.activityInfo == null) {
                    continue;
                }
                String pkg = info.activityInfo.packageName;
                String cls = info.activityInfo.name;
                if (pkg == null || cls == null) {
                    continue;
                }
                CharSequence label = info.loadLabel(pm);
                int userId = userIdForResolveInfo(info);
                Drawable icon = loadIcon(info, pm);
                if (icon == null) {
                    icon = info.loadIcon(pm);
                }
                if (isDoppelgangerUserId(userId)) {
                    icon = doppelgangerBadgeDrawable(icon, pm, null);
                }
                String title = label == null ? pkg : label.toString();
                SearchEntry entry = new SearchEntry(title, pkg, cls, userId, icon);
                entry.historyRank = history.indexOf(entry.key);
                entry.usageForegroundTime = usageForegroundTime(usageForegroundTimes, pkg);
                out.add(entry);
            }
            qsPerf(searchSession, "QS_LOAD_BASE_APPS_END", "count=" + out.size());
            qsPerf(searchSession, "QS_LOAD_ICON_STAGE_END", "count=" + out.size());
            qsPerf(searchSession, "QS_LOAD_PROFILE_BEGIN");
            List<ProfileAppEntry> profileApps = discoverProfileApps(context, false);
            for (ProfileAppEntry profile : profileApps) {
                if (profile == null || profile.componentName == null) {
                    continue;
                }
                Drawable icon = profile.icon;
                if (icon == null) {
                    try {
                        icon = pm.getApplicationIcon(profile.packageName);
                    } catch (Throwable ignored) {
                    }
                }
                icon = doppelgangerBadgeDrawable(icon, pm, null);
                SearchEntry entry = new SearchEntry(profile.label, profile.packageName,
                        profile.componentName.getClassName(), profile.userId, icon,
                        profile.profileUser, profile.profileSerial);
                entry.historyRank = history.indexOf(entry.key);
                entry.usageForegroundTime = usageForegroundTime(usageForegroundTimes,
                        profile.packageName);
                out.add(entry);
            }
            qsPerf(searchSession, "QS_LOAD_PROFILE_END", "count=" + profileApps.size());
            qsPerf(searchSession, "QS_LOAD_SHORTCUT_BEGIN");
            loadPinnedShortcutSearchEntries(context, pm, history, out);
            qsPerf(searchSession, "QS_LOAD_SHORTCUT_END", "total=" + out.size());
            Collections.sort(out, new Comparator<SearchEntry>() {
                public int compare(SearchEntry a, SearchEntry b) {
                    if (a.historyRank != b.historyRank) {
                        if (a.historyRank < 0) return 1;
                        if (b.historyRank < 0) return -1;
                        return a.historyRank - b.historyRank;
                    }
                    int byLabel = a.label.compareToIgnoreCase(b.label);
                    if (byLabel != 0) {
                        return byLabel;
                    }
                    return a.userId - b.userId;
                }
            });
            qsPerf(searchSession, "QS_LOAD_SORT_END", "total=" + out.size());
        } catch (Throwable ignored) {
        } finally {
            qsPerf(searchSession, "QS_LOAD_ENTRIES_END", "total=" + out.size());
        }
    }

    /** Adds only shortcuts pinned to this launcher; unpinned dynamic shortcuts remain out of search. */
    private static void loadPinnedShortcutSearchEntries(Context context, PackageManager pm,
                                                        ArrayList<String> history,
                                                        ArrayList<SearchEntry> out) {
        if (context == null || pm == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            return;
        }
        try {
            LauncherApps launcherApps = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (launcherApps == null) {
                return;
            }
            List<UserHandle> profiles = launcherApps.getProfiles();
            if (profiles == null) {
                return;
            }
            HashMap<String, Boolean> seen = new HashMap<String, Boolean>();
            for (SearchEntry entry : out) {
                if (entry.isPinnedShortcut()) {
                    seen.put(entry.key, Boolean.TRUE);
                }
            }
            for (UserHandle profile : profiles) {
                if (profile == null) {
                    continue;
                }
                long serial = profileSerial(context, profile);
                int userId = userIdentifier(profile);
                List<ShortcutInfo> shortcuts;
                try {
                    LauncherApps.ShortcutQuery query = new LauncherApps.ShortcutQuery()
                            .setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED);
                    shortcuts = launcherApps.getShortcuts(query, profile);
                } catch (Throwable ignored) {
                    continue;
                }
                if (shortcuts == null) {
                    continue;
                }
                for (ShortcutInfo shortcut : shortcuts) {
                    if (shortcut == null || TextUtils.isEmpty(shortcut.getPackage())
                            || TextUtils.isEmpty(shortcut.getId())) {
                        continue;
                    }
                    CharSequence title = shortcut.getShortLabel();
                    if (TextUtils.isEmpty(title)) {
                        title = shortcut.getLongLabel();
                    }
                    String label = TextUtils.isEmpty(title) ? shortcut.getId() : title.toString();
                    Drawable icon = null;
                    try {
                        icon = launcherApps.getShortcutIconDrawable(shortcut,
                                context.getResources().getDisplayMetrics().densityDpi);
                    } catch (Throwable ignored) {
                    }
                    if (icon == null) {
                        try {
                            icon = pm.getApplicationIcon(shortcut.getPackage());
                        } catch (Throwable ignored) {
                        }
                    }
                    if (isDoppelgangerUserId(userId)) {
                        icon = doppelgangerBadgeDrawable(icon, pm, null);
                    }
                    SearchEntry entry = SearchEntry.pinnedShortcut(label, shortcut.getPackage(),
                            shortcut.getId(), userId, icon, profile, serial);
                    if (seen.containsKey(entry.key)) {
                        continue;
                    }
                    entry.historyRank = history.indexOf(entry.key);
                    out.add(entry);
                    seen.put(entry.key, Boolean.TRUE);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static void filterSearchEntries(String query, ArrayList<SearchEntry> all,
                                            ArrayList<SearchEntry> visible, SearchAdapter adapter) {
        visible.clear();
        String needle = query == null ? "" : query.trim().toLowerCase();
        adapter.setQuery(needle);
        for (SearchEntry entry : all) {
            int score = scoreSearchEntry(needle, entry);
            if (score >= 0) {
                entry.lastScore = score;
                visible.add(entry);
            }
        }
        Collections.sort(visible, new Comparator<SearchEntry>() {
            public int compare(SearchEntry a, SearchEntry b) {
                if (a.lastScore != b.lastScore) {
                    return a.lastScore - b.lastScore;
                }
                if (a.historyRank != b.historyRank) {
                    if (a.historyRank < 0) return 1;
                    if (b.historyRank < 0) return -1;
                    return a.historyRank - b.historyRank;
                }
                return a.label.compareToIgnoreCase(b.label);
            }
        });
        adapter.notifyDataSetChanged();
    }

    private static int scoreSearchEntry(String needle, SearchEntry entry) {
        return entry == null ? -1 : scoreSharedSearchMatch(needle, entry.matchModel);
    }

    private static int scoreSharedSearchMatch(String needle, SharedSearchMatchModel model) {
        if (model == null) return -1;
        if (needle == null || needle.length() == 0) {
            return 0;
        }
        boolean t9 = isDigitQuery(needle);
        if (t9) {
            if (model.labelLower.startsWith(needle)) return 0;
            if (model.t9Initials.startsWith(needle)) return 10;
            if (model.t9FullPinyin.startsWith(needle)) return 20;
            return -1;
        }
        if (model.labelLower.equals(needle)) return 0;
        if (model.labelLower.startsWith(needle)) return 10;
        if (matchesTokenForms(needle, model.pinyinForms)) return 15;
        if (matchesTokenForms(needle, model.initialForms)) return 16;
        if (model.packageLower.contains(needle)) return 28;
        if (model.labelLower.contains(needle)) return 32;
        return -1;
    }

    /** Mirrors the pristine searchkey trie: every whitespace-delimited query token
     * must be a prefix of at least one indexed pinyin/initial token form. */
    private static boolean matchesTokenForms(String needle, ArrayList<String> forms) {
        if (forms == null || forms.isEmpty() || needle == null || needle.length() == 0) {
            return false;
        }
        String[] parts = needle.trim().split("\\s+");
        for (String part : parts) {
            if (part.length() == 0) continue;
            boolean hit = false;
            for (String form : forms) {
                if (form != null && form.startsWith(part)) {
                    hit = true;
                    break;
                }
            }
            if (!hit) return false;
        }
        return true;
    }

    public interface QuickSearchTokenReadyListener {
        void onQuickSearchTokensReady();
    }

    /** Q5/Q6 presentation bridge: returns the process-shared production matcher model. */
    public static Object getQuickSearchMatchModel(String label, String packageName) {
        return obtainSharedSearchMatchModel(label, packageName);
    }

    /** Contact rows are created on the matcher worker, so prepare before scoring them. */
    public static void prepareQuickSearchMatchModel(Object model) {
        if (model instanceof SharedSearchMatchModel) {
            prepareSharedSearchMatchModel((SharedSearchMatchModel) model);
        }
    }

    /** Q6 presentation bridge: reuses the exact Q5 production scorer and token state. */
    public static int scorePreparedQuickSearchMatch(String query, Object preparedModel) {
        if (!(preparedModel instanceof SharedSearchMatchModel)) return -1;
        String needle = query == null ? "" : query.trim().toLowerCase();
        return scoreSharedSearchMatch(needle, (SharedSearchMatchModel) preparedModel);
    }

    public static boolean areQuickSearchMatchModelsReady(List<Object> models) {
        if (models == null || models.isEmpty()) return true;
        for (Object value : models) {
            if (!(value instanceof SharedSearchMatchModel)
                    || !((SharedSearchMatchModel) value).ready) return false;
        }
        return true;
    }

    public static void prepareQuickSearchMatchModelsAsync(List<Object> models,
            QuickSearchTokenReadyListener listener) {
        boolean ready;
        synchronized (QUICK_SEARCH_TOKEN_LOCK) {
            addQuickSearchTokenListenerLocked(listener);
            if (models != null) {
                for (Object value : models) {
                    if (!(value instanceof SharedSearchMatchModel)) continue;
                    SharedSearchMatchModel model = (SharedSearchMatchModel) value;
                    if (!model.ready && !model.queued) {
                        model.queued = true;
                        QUICK_SEARCH_TOKEN_PENDING.add(model);
                    }
                }
            }
            ready = true;
            if (models != null) {
                for (Object value : models) {
                    if (!(value instanceof SharedSearchMatchModel)
                            || !((SharedSearchMatchModel) value).ready) {
                        ready = false;
                        break;
                    }
                }
            }
            if (!ready && sQuickSearchTokenThread == null) {
                sQuickSearchTokenThread = new Thread(new Runnable() {
                    public void run() {
                        drainQuickSearchTokenQueue();
                    }
                }, "launcher-search-tokens");
                sQuickSearchTokenThread.setDaemon(true);
                sQuickSearchTokenThread.start();
            }
        }
        if (ready && listener != null) listener.onQuickSearchTokensReady();
    }

    public static void removeQuickSearchTokenReadyListener(
            QuickSearchTokenReadyListener listener) {
        synchronized (QUICK_SEARCH_TOKEN_LOCK) {
            for (int i = QUICK_SEARCH_TOKEN_LISTENERS.size() - 1; i >= 0; i--) {
                QuickSearchTokenReadyListener current =
                        QUICK_SEARCH_TOKEN_LISTENERS.get(i).get();
                if (current == null || current == listener) {
                    QUICK_SEARCH_TOKEN_LISTENERS.remove(i);
                }
            }
        }
    }

    /** Returns "query\tcount" for the best real-data single-letter scroll sample. */
    public static String findQuickSearchScrollSample(List<Object> models) {
        if (!areQuickSearchMatchModelsReady(models)) return "";
        String bestQuery = "";
        int bestCount = 0;
        for (char candidate = 'a'; candidate <= 'z'; candidate++) {
            String query = String.valueOf(candidate);
            int count = 0;
            for (Object value : models) {
                if (value instanceof SharedSearchMatchModel
                        && scoreSharedSearchMatch(query,
                                (SharedSearchMatchModel) value) >= 0) count++;
            }
            if (count > bestCount) {
                bestQuery = query;
                bestCount = count;
            }
        }
        return bestQuery.length() == 0 ? "" : bestQuery + "\t" + bestCount;
    }

    private static SharedSearchMatchModel obtainSharedSearchMatchModel(String label,
            String packageName) {
        String safeLabel = label == null ? "" : label;
        String safePackage = packageName == null ? "" : packageName;
        String key = safeLabel + "\u0000" + safePackage;
        synchronized (QUICK_SEARCH_TOKEN_LOCK) {
            SharedSearchMatchModel model = QUICK_SEARCH_MATCH_MODELS.get(key);
            if (model == null) {
                model = new SharedSearchMatchModel(safeLabel, safePackage);
                QUICK_SEARCH_MATCH_MODELS.put(key, model);
            }
            return model;
        }
    }

    private static void prepareSharedSearchMatchModel(SharedSearchMatchModel model) {
        if (model == null || model.ready) return;
        synchronized (model) {
            if (model.ready) return;
            String spaced = toLatinPinyin(model.label);
            String compact = compactLetters(spaced);
            String initialValues = pinyinInitials(spaced);
            model.pinyinSpaced = spaced;
            model.pinyinCompact = compact;
            model.initials = initialValues;
            model.pinyinForms = buildTokenForms(spaced, false);
            model.initialForms = buildTokenForms(spaced, true);
            model.t9Initials = toT9Code(initialValues);
            model.t9FullPinyin = toT9Code(compact);
            model.ready = true;
        }
    }

    private static void drainQuickSearchTokenQueue() {
        while (true) {
            SharedSearchMatchModel model;
            synchronized (QUICK_SEARCH_TOKEN_LOCK) {
                if (QUICK_SEARCH_TOKEN_PENDING.isEmpty()) {
                    sQuickSearchTokenThread = null;
                    break;
                }
                model = QUICK_SEARCH_TOKEN_PENDING.remove(0);
            }
            prepareSharedSearchMatchModel(model);
            synchronized (QUICK_SEARCH_TOKEN_LOCK) {
                model.queued = false;
            }
        }
        publishQuickSearchTokenReady();
    }

    private static void addQuickSearchTokenListenerLocked(
            QuickSearchTokenReadyListener listener) {
        if (listener == null) return;
        for (int i = QUICK_SEARCH_TOKEN_LISTENERS.size() - 1; i >= 0; i--) {
            QuickSearchTokenReadyListener current = QUICK_SEARCH_TOKEN_LISTENERS.get(i).get();
            if (current == null) QUICK_SEARCH_TOKEN_LISTENERS.remove(i);
            else if (current == listener) return;
        }
        QUICK_SEARCH_TOKEN_LISTENERS.add(
                new WeakReference<QuickSearchTokenReadyListener>(listener));
    }

    private static void publishQuickSearchTokenReady() {
        ArrayList<QuickSearchTokenReadyListener> listeners =
                new ArrayList<QuickSearchTokenReadyListener>();
        synchronized (QUICK_SEARCH_TOKEN_LOCK) {
            for (int i = QUICK_SEARCH_TOKEN_LISTENERS.size() - 1; i >= 0; i--) {
                QuickSearchTokenReadyListener listener =
                        QUICK_SEARCH_TOKEN_LISTENERS.get(i).get();
                if (listener == null) QUICK_SEARCH_TOKEN_LISTENERS.remove(i);
                else listeners.add(listener);
            }
        }
        for (QuickSearchTokenReadyListener listener : listeners) {
            try {
                listener.onQuickSearchTokensReady();
            } catch (Throwable ignored) {
            }
        }
    }

    private static ArrayList<String> readSearchHistory(Context context) {
        ArrayList<String> out = new ArrayList<String>();
        try {
            String raw = context.getSharedPreferences(SEARCH_PREFS, Context.MODE_PRIVATE)
                    .getString(SEARCH_HISTORY_KEY, "");
            if (raw == null || raw.length() == 0) {
                return out;
            }
            String[] parts = raw.split("\\|");
            for (String part : parts) {
                if (part != null && part.length() > 0 && !out.contains(part)) {
                    out.add(part);
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void recordSearchHistory(Context context, SearchEntry entry) {
        if (context == null || entry == null) {
            return;
        }
        try {
            ArrayList<String> history = readSearchHistory(context);
            history.remove(entry.key);
            history.add(0, entry.key);
            while (history.size() > 16) {
                history.remove(history.size() - 1);
            }
            StringBuilder raw = new StringBuilder();
            for (int i = 0; i < history.size(); i++) {
                if (i > 0) {
                    raw.append('|');
                }
                raw.append(history.get(i));
            }
            context.getSharedPreferences(SEARCH_PREFS, Context.MODE_PRIVATE).edit()
                    .putString(SEARCH_HISTORY_KEY, raw.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    static void clearSearchHistory(Context context) {
        if (context == null) {
            return;
        }
        try {
            context.getSharedPreferences(SEARCH_PREFS, Context.MODE_PRIVATE).edit()
                    .remove(SEARCH_HISTORY_KEY).apply();
        } catch (Throwable ignored) {
        }
    }

    private static void downloadQuickSearchApk(final Context context) {
        if (!requireLauncherNetwork(context)) return;
        File baseDir = null;
        try {
            baseDir = context.getExternalCacheDir();
        } catch (Throwable ignored) {
        }
        if (baseDir == null) {
            baseDir = context.getFilesDir();
        }
        File dir = new File(baseDir, "downloaded_apps");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        final File out = new File(dir, "SmartisanQuickSearch.apk");
        try {
            if (out.exists()) {
                out.delete();
            }
        } catch (Throwable ignored) {
        }
        SmartisanToast.show(context, "开始下载内置搜索...", Toast.LENGTH_SHORT);
        notifyUpdateDownload(context, "正在下载内置搜索...", -1, false);
        final Handler handler = new Handler(Looper.getMainLooper());
        final UpdateSettingsPage.UpdateDownloadProgress ui = context instanceof Activity
                ? showApkDownloadProgress((Activity) context, "内置搜索", "正在下载内置搜索...")
                : null;
        new Thread(new Runnable() {
            public void run() {
                HttpURLConnection conn = null;
                InputStream input = null;
                FileOutputStream output = null;
                try {
                    conn = openDownloadConnection(QUICK_SEARCH_DOWNLOAD_URL);
                    int code = conn.getResponseCode();
                    if (code < 200 || code >= 300) {
                        throw new IllegalStateException("HTTP " + code);
                    }
                    long total = conn.getContentLength();
                    input = conn.getInputStream();
                    output = new FileOutputStream(out);
                    byte[] buffer = new byte[32768];
                    long downloaded = 0;
                    long lastUpdate = 0;
                    int read;
                    while ((read = input.read(buffer)) != -1) {
                        output.write(buffer, 0, read);
                        downloaded += read;
                        long now = System.currentTimeMillis();
                        if (now - lastUpdate > 300) {
                            lastUpdate = now;
                            final int percent = total > 0
                                    ? (int) Math.min(100, Math.max(0, (downloaded * 100L) / total))
                                    : -1;
                            handler.post(new Runnable() {
                                public void run() {
                                    String message = percent >= 0
                                            ? "正在下载内置搜索... " + percent + "%"
                                            : "正在下载内置搜索...";
                                    updateUpdateProgressUi(context instanceof Activity ? (Activity) context : null,
                                            ui, message, percent);
                                    notifyUpdateDownload(context, message, percent, false);
                                }
                            });
                        }
                    }
                    output.flush();
                    try {
                        out.setReadable(true, false);
                    } catch (Throwable ignored) {
                    }
                    handler.post(new Runnable() {
                        public void run() {
                            dismissUpdateDownloadProgress(ui);
                            notifyUpdateDownload(context, "内置搜索下载完成，正在启动安装...", 100, true);
                            SmartisanToast.showCrossApp(context, "内置搜索下载完成，正在启动安装...", Toast.LENGTH_LONG);
                            installApkFile(context, out);
                        }
                    });
                } catch (final Throwable t) {
                    try {
                        if (out.exists()) {
                            out.delete();
                        }
                    } catch (Throwable ignored) {
                    }
                    handler.post(new Runnable() {
                        public void run() {
                            dismissUpdateDownloadProgress(ui);
                            cancelUpdateNotification(context);
                            SmartisanToast.show(context, "内置搜索下载失败: " + shortError(t), Toast.LENGTH_LONG);
                        }
                    });
                } finally {
                    try {
                        if (output != null) output.close();
                    } catch (Throwable ignored) {
                    }
                    try {
                        if (input != null) input.close();
                    } catch (Throwable ignored) {
                    }
                    if (conn != null) {
                        LauncherNetworkPolicy.close(conn);
                    }
                }
            }
        }, "quick-search-download").start();
    }

    private static void copyAssetToFile(Context context, String assetName, File out) throws Exception {
        InputStream input = null;
        FileOutputStream output = null;
        try {
            input = context.getAssets().open(assetName);
            output = new FileOutputStream(out);
            byte[] buffer = new byte[32768];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            output.flush();
        } finally {
            try {
                if (output != null) output.close();
            } catch (Throwable ignored) {
            }
            try {
                if (input != null) input.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean isPackageInstalled(PackageManager pm, String packageName) {
        try {
            pm.getPackageInfo(packageName, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static Drawable iconOverrideDrawable(ResolveInfo info, PackageManager pm) {
        try {
            Context context = currentApplicationContext();
            if (context == null || !shouldShowIconEntry(info)) {
                return null;
            }
            // Bundled choices are defined in the settings resource table.
            // A cold warm-up cache must not resolve them against the launcher APK.
            Resources resources = settingsResources(context);
            return selectedIconDrawable(context, info, null, resources);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Drawable loadIcon(ResolveInfo info, PackageManager pm) {
        return loadIconSource(info, pm, null).drawable;
    }

    private static ManagedIconSource loadIconSource(ResolveInfo info, PackageManager pm,
                                                   Context keyContext) {
        if (info == null || pm == null) {
            return new ManagedIconSource(null, "DEFAULT");
        }
        if (!isOriginalIconForced(info)) {
            try {
                Drawable override = iconOverrideDrawable(info, pm);
                if (override != null) {
                    return new ManagedIconSource(normalizeLauncherIcon(override), "DEFAULT");
                }
            } catch (Throwable ignored) {
            }
        }
        if (keyContext != null && info.activityInfo != null) {
            String hash = defaultDesktopSourceFingerprint(keyContext, info);
            if (hash != null) return new ManagedIconSource(null, "DEFAULT", null, null, hash);
        }
        try {
            return new ManagedIconSource(normalizeLauncherIcon(loadApkIcon(info, pm)), "DEFAULT");
        } catch (Throwable ignored) {
            return new ManagedIconSource(null, "DEFAULT");
        }
    }

    private static Drawable loadApkIcon(ResolveInfo info, PackageManager pm) {
        // Load the component's APK resource before OEM PackageManager icon decoration.
        // A fixed source density also keeps bitmap artwork selection consistent across devices.
        if (info != null && info.activityInfo != null
                && info.activityInfo.applicationInfo != null) {
            Drawable raw = loadApkIconResource(pm, info.activityInfo.applicationInfo,
                    info.getIconResource(), info.resolvePackageName);
            if (raw != null) return raw;
        }
        return info.loadIcon(pm);
    }

    private static Drawable loadApkIconResource(PackageManager pm, ApplicationInfo application,
                                               int icon, String resourcePackage) {
        if (application == null || icon == 0) return null;
        try {
            Resources apk = TextUtils.isEmpty(resourcePackage)
                    ? pm.getResourcesForApplication(application)
                    : pm.getResourcesForApplication(resourcePackage);
            return apk.getDrawableForDensity(icon, android.util.DisplayMetrics.DENSITY_XXXHIGH);
        } catch (PackageManager.NameNotFoundException | Resources.NotFoundException
                | SecurityException unavailable) {
            return null;
        }
    }

    /** Unresolved Activities still use raw APK artwork before the OEM application fallback. */
    private static Drawable loadApkApplicationIcon(PackageManager pm, String packageName)
            throws PackageManager.NameNotFoundException {
        try {
            ApplicationInfo application = pm.getApplicationInfo(packageName, 0);
            Drawable raw = loadApkIconResource(pm, application,
                    application == null ? 0 : application.icon, null);
            if (raw != null) return raw;
        } catch (PackageManager.NameNotFoundException | SecurityException unavailable) {
            // Keep the previous platform fallback when application metadata is unavailable.
        }
        return pm.getApplicationIcon(packageName);
    }

    static List<WeatherBridge.CityResult> searchBundledCities(Context context, String query,
            int limit) {
        List<WeatherBridge.CityResult> all = bundledWeatherCities(context);
        ArrayList<WeatherBridge.CityResult> exact = new ArrayList<WeatherBridge.CityResult>();
        ArrayList<WeatherBridge.CityResult> partial = new ArrayList<WeatherBridge.CityResult>();
        String wanted = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (wanted.length() == 0) return exact;
        for (WeatherBridge.CityResult city : all) {
            String name = city.name.toLowerCase(Locale.ROOT);
            String admin = city.admin.toLowerCase(Locale.ROOT);
            if (name.equals(wanted)) exact.add(city);
            else if (name.contains(wanted) || admin.contains(wanted)) partial.add(city);
        }
        exact.addAll(partial);
        if (exact.size() > limit) {
            return new ArrayList<WeatherBridge.CityResult>(exact.subList(0, limit));
        }
        return exact;
    }

    static WeatherBridge.CityResult nearestBundledCity(Context context, double latitude,
            double longitude) {
        WeatherBridge.CityResult nearest = null;
        double best = Double.MAX_VALUE;
        for (WeatherBridge.CityResult city : bundledWeatherCities(context)) {
            double dy = city.latitude - latitude;
            double dx = (city.longitude - longitude)
                    * Math.cos(Math.toRadians((city.latitude + latitude) * 0.5));
            double distance = dx * dx + dy * dy;
            if (distance < best) { best = distance; nearest = city; }
        }
        // Roughly 3 degrees keeps foreign coordinates out of the China station path.
        return best <= 9.0 ? nearest : null;
    }

    private static synchronized List<WeatherBridge.CityResult> bundledWeatherCities(
            Context context) {
        if (sBundledWeatherCities != null) return sBundledWeatherCities;
        ArrayList<WeatherBridge.CityResult> result = new ArrayList<WeatherBridge.CityResult>();
        try {
            Resources resources = settingsResources(context);
            int namesId = resources.getIdentifier("city_cn", "array", SETTINGS_PKG);
            int baseId = resources.getIdentifier("city_base", "array", SETTINGS_PKG);
            String[] names = resources.getStringArray(namesId);
            String[] bases = resources.getStringArray(baseId);
            int count = Math.min(names.length, bases.length);
            for (int i = 0; i < count; i++) {
                List<String> nameFields = quotedFields(names[i]);
                List<String> baseFields = quotedFields(bases[i]);
                if (nameFields.size() < 6 || baseFields.size() < 4) continue;
                double longitude = Double.parseDouble(baseFields.get(2));
                double latitude = Double.parseDouble(baseFields.get(3));
                result.add(new WeatherBridge.CityResult(nameFields.get(2), nameFields.get(4),
                        nameFields.get(5), latitude, longitude, 0L, "PPLA",
                        nameFields.get(1)));
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to load bundled weather cities", error);
        }
        sBundledWeatherCities = result;
        return sBundledWeatherCities;
    }

    private static List<String> quotedFields(String row) {
        ArrayList<String> fields = new ArrayList<String>();
        if (row == null) return fields;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("'([^']*)'")
                .matcher(row);
        while (matcher.find()) fields.add(matcher.group(1));
        return fields;
    }

    /** Load first-frame icons through the same component-aware path as refreshes. */
    public static Drawable loadIconForComponent(Context context, String packageName, String className) {
        return loadIconForComponentSource(context, packageName, className, false, null).drawable;
    }

    private static ManagedIconSource loadIconForComponentSource(Context context, String packageName,
                                                               String className, boolean keyOnly,
                                                               ResolveInfo prepared) {
        if (context == null || TextUtils.isEmpty(packageName)) {
            return new ManagedIconSource(null, "DEFAULT");
        }
        try {
            PackageManager pm = context.getPackageManager();
            ResolveInfo info = prepared == null
                    ? resolveLauncherActivity(pm, packageName, className) : prepared;
            if (info != null) {
                boolean exact = info.activityInfo != null
                        && packageName.equals(info.activityInfo.packageName)
                        && className != null && className.equals(info.activityInfo.name);
                return loadIconSource(info, pm, keyOnly && exact ? context : null);
            }
            return new ManagedIconSource(normalizeLauncherIcon(loadApkApplicationIcon(pm, packageName)), "DEFAULT");
        } catch (Throwable ignored) {
            return new ManagedIconSource(null, "DEFAULT");
        }
    }

    /**
     * Desktop icon source selection is component-first.  A stored title is
     * display metadata and must never override two launcher Activities that
     * share a package (for example OPPO dialer and contacts).
     */
    public static Drawable loadIconForDesktopItem(Context context, String packageName,
                                                  String className, String title) {
        return loadIconForDesktopItem(context, packageName, className, title, 0);
    }

    /** Component-aware source resolver for an existing desktop item/profile. */
    public static Drawable loadIconForDesktopItem(Context context, String packageName,
                                                  String className, String title, int userId) {
        if (context == null || TextUtils.isEmpty(packageName)) {
            return null;
        }
        RedirectIconInfo redirect = desktopRedirectIconInfo(context, packageName, className);
        try {
            SettingsResourceContext settings = createSettingsContext(context);
            Resources resources = settings.getResources();
            // The icon-choice page always resolves choices with this maintained
            // resource context. Do the same for an existing desktop Cell instead
            // of relying on the optional sSettingsResources warm cache in
            // iconOverrideDrawable(): when that cache is not ready, a selected
            // library icon silently falls back to the vendor application icon.
            String resolvedClass = redirect == null ? className : redirect.componentName;
            ResolveInfo resolved = userId > 0
                    ? firstProfileResolveInfo(context, packageName, resolvedClass, userId)
                    : resolveLauncherActivity(context.getPackageManager(), packageName, resolvedClass);
            if ("com.android.contacts".equals(packageName)) {
                ActivityInfo resolvedActivity = resolved == null ? null : resolved.activityInfo;
                String sourceId = smartisanSystemIconAlias(context, resolved);
                Log.i("LauncherIconSource", "DESKTOP_CONTACTS_SOURCE inputComponent=" + className
                        + " storedComponent=" + (redirect == null ? "" : redirect.componentName)
                        + " title=" + title
                        + " originalName=" + (redirect == null ? "" : redirect.originalName)
                        + " drawableName=" + (redirect == null ? "" : redirect.drawableName)
                        + " mode=" + RedirectIconDB.modeOf(redirect)
                        + " resolvedComponent=" + (resolvedActivity == null ? "" : resolvedActivity.name)
                        + " sourceId=" + sourceId);
            }
            Drawable selected = selectedIconDrawable(context, resolved, null, resources);
            if (selected != null) {
                return normalizeLauncherIcon(selected);
            }
            if (userId > 0) {
                Drawable profileIcon = profileLauncherIcon(context, packageName, resolvedClass, userId);
                if (profileIcon != null) return normalizeLauncherIcon(profileIcon);
            }
        } catch (Throwable ignored) {
        }
        return loadIconForComponent(context, packageName, className);
    }

    /** RAW APK/profile source only; managed selection is deliberately bypassed. */
    public static Drawable loadDefaultIconForDesktopItem(Context context, String packageName,
                                                         String className, int userId) {
        if (context == null || TextUtils.isEmpty(packageName)) return null;
        try {
            if (userId > 0) {
                Drawable profile = profileLauncherIcon(context, packageName, className, userId);
                if (profile != null) return profile;
            }
            ResolveInfo info = resolveLauncherActivity(
                    context.getPackageManager(), packageName, className);
            if (info != null) return loadApkIcon(info, context.getPackageManager());
            return loadApkApplicationIcon(context.getPackageManager(), packageName);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ResolveInfo firstProfileResolveInfo(Context context, String packageName,
                                                       String className, int userId) {
        List list = queryProfileLauncherActivities(context, packageName, userId);
        if (list == null) return null;
        for (Object value : list) {
            if (!(value instanceof ResolveInfo)) continue;
            ResolveInfo info = (ResolveInfo) value;
            if (info.activityInfo == null) continue;
            if (TextUtils.isEmpty(className) || className.equals(info.activityInfo.name)) return info;
        }
        return list.isEmpty() ? null : (list.get(0) instanceof ResolveInfo
                ? (ResolveInfo) list.get(0) : null);
    }

    private static Drawable profileLauncherIcon(Context context, String packageName,
                                                String className, int userId) {
        try {
            LauncherApps apps = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (apps == null) return null;
            List<UserHandle> profiles = apps.getProfiles();
            if (profiles == null) return null;
            for (UserHandle profile : profiles) {
                if (profile == null || userIdentifier(profile) != userId) continue;
                List<LauncherActivityInfo> activities = apps.getActivityList(packageName, profile);
                if (activities == null) return null;
                for (LauncherActivityInfo activity : activities) {
                    if (activity == null || activity.getComponentName() == null) continue;
                    if (TextUtils.isEmpty(className)
                            || className.equals(activity.getComponentName().getClassName())) {
                        return activity.getIcon(0);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * Keeps the default desktop frame on the original PackageManager path.
     * This predicate only reads persisted mode metadata; it never decodes an
     * icon, parses appfilter or starts an online request.
     */
    public static boolean shouldUseManagedIcon(Context context, String packageName,
                                               String className) {
        if (context == null || TextUtils.isEmpty(packageName)) {
            return false;
        }
        boolean iconPackEnabled = com.smartisanos.home.settings.icons.IconPackManager
                .isIconPackSelectionEnabled(context);
        if (isImprovedIconEnabled(context) || iconPackEnabled) {
            return true;
        }
        RedirectIconInfo redirect = desktopRedirectIconInfo(context, packageName, className);
        return redirect != null && redirect.useImprovedAppIcon
                && !RedirectIconDB.MODE_ORIGINAL.equals(RedirectIconDB.modeOf(redirect));
    }

    /**
     * Desktop database rows from an older launcher session can retain an obsolete
     * component name even though the package now exposes one current launcher
     * Activity. Settings always saves the current ActivityInfo.name, so preserve
     * the exact-component lookup first and use the current record only when the
     * package has exactly one launcher entry. Multi-entry applications never
     * receive this fallback and therefore cannot have choices crossed.
     */
    private static RedirectIconInfo desktopRedirectIconInfo(Context context, String packageName,
                                                            String componentName) {
        RedirectIconInfo exact = RedirectIconDB.getRedirectIconInfo(context, packageName, componentName);
        if (exact != null || context == null || TextUtils.isEmpty(packageName)) {
            return exact;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.setPackage(packageName);
            List<ResolveInfo> activities = context.getPackageManager().queryIntentActivities(intent, 0);
            if (activities == null || activities.size() != 1) {
                return null;
            }
            ActivityInfo activity = activities.get(0) == null ? null : activities.get(0).activityInfo;
            if (activity == null || TextUtils.isEmpty(activity.name)) {
                return null;
            }
            RedirectIconInfo current = RedirectIconDB.getRedirectIconInfo(context,
                    packageName, activity.name);
            if (current != null) {
                Log.i(LOG_TAG, "DESKTOP_ICON_COMPONENT_FALLBACK package=" + packageName
                        + " storedComponent=" + componentName
                        + " currentComponent=" + activity.name);
            }
            return current;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Shared hot-update path for a pack's preload completion and package install/remove/replace. */
    public static void onIconPackOverridesChanged(final Context context, final String packPackage) {
        if (context == null || TextUtils.isEmpty(packPackage)) return;
        final Context app = context.getApplicationContext() == null
                ? context : context.getApplicationContext();
        // Read the persisted selection before uninstall fallback or a later source switch.
        final boolean selectedPackChanged = packPackage.equals(
                IconPackManager.getSelectedIconPackPackage(app));
        final IconPreviewRepository previews = IconPreviewRepository.get(app);
        previews.invalidateCandidates();
        previews.schedule(IconPreviewRepository.Priority.P1_ADJACENT, new Runnable() {
            public void run() {
                final java.util.HashSet<String> affected = new java.util.HashSet<String>();
                if (selectedPackChanged) {
                    // AUTO rows may have no redirect record, and removed appfilter
                    // mappings are absent from getLoadedIconPackages() after preload.
                    for (String pkg : allLauncherPackages(app).split(",")) {
                        if (!TextUtils.isEmpty(pkg)) affected.add(pkg);
                    }
                }
                for (RedirectIconInfo entry : RedirectIconDB.listAllInfo(app)) {
                    if (RedirectIconDB.MODE_PACK.equals(RedirectIconDB.modeOf(entry))
                            && packPackage.equals(RedirectIconDB.packNameOf(entry))) affected.add(entry.packageName);
                }
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        if (!affected.isEmpty()) {
                            applyIconChanges(app, affected);
                            refreshEnabledDoppelgangerIcons(app);
                        }
                        invalidateActiveIconAdapter();
                    }
                });
            }
        });
    }

    public static void onSelectedIconPackPreloaded(final Context context) {
        if (context == null) return;
        final Context app = context.getApplicationContext() == null
                ? context : context.getApplicationContext();
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            public void run() {
                applyIconChanges(app, com.smartisanos.home.settings.icons.IconPackManager
                        .getLoadedIconPackages());
            }
        });
    }

    private static ResolveInfo resolveLauncherActivity(PackageManager pm, String packageName, String className) {
        if (pm == null || TextUtils.isEmpty(packageName)) {
            return null;
        }
        String normalizedClass = className;
        if (!TextUtils.isEmpty(normalizedClass)) {
            try {
                ComponentName component;
                if (normalizedClass.indexOf('/') >= 0) {
                    component = ComponentName.unflattenFromString(normalizedClass);
                } else {
                    if (normalizedClass.startsWith(".")) normalizedClass = packageName + normalizedClass;
                    component = new ComponentName(packageName, normalizedClass);
                }
                if (component != null) {
                    ActivityInfo activityInfo = pm.getActivityInfo(component, 0);
                    if (activityInfo != null) {
                        ResolveInfo exact = new ResolveInfo();
                        exact.activityInfo = activityInfo;
                        exact.resolvePackageName = packageName;
                        return exact;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.setPackage(packageName);
            List<ResolveInfo> matches = pm.queryIntentActivities(intent, 0);
            if (matches == null || matches.isEmpty()) return null;
            if (!TextUtils.isEmpty(className)) {
                for (ResolveInfo candidate : matches) {
                    ActivityInfo ai = candidate == null ? null : candidate.activityInfo;
                    if (ai != null && (className.equals(ai.name) || className.endsWith("/" + ai.name))) {
                        return candidate;
                    }
                }
            }
            return matches.get(0);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Bundle launcherIconBundle(Context context, Bundle extras) {
        Bundle result = new Bundle();
        if (context == null || extras == null) {
            return result;
        }
        try {
            String packageName = extras.getString("key_pkg");
            if (TextUtils.isEmpty(packageName)) {
                java.util.ArrayList<String> packages = extras.getStringArrayList("key_pkg_arraylist");
                if (packages != null && !packages.isEmpty()) {
                    packageName = packages.get(0);
                }
            }
            if (TextUtils.isEmpty(packageName)) {
                return result;
            }

            String className = extras.getString("key_component");
            if (TextUtils.isEmpty(className)) className = extras.getString("key_componentname");
            if (TextUtils.isEmpty(className)) className = extras.getString("key_class");
            if (TextUtils.isEmpty(className)) className = extras.getString("extra_componentname");
            PackageManager pm = context.getPackageManager();
            ResolveInfo best = resolveLauncherActivity(pm, packageName, className);
            if (best == null) return result;

            Drawable icon = null;
            if (!isOriginalIconForced(best) && shouldShowIconEntry(best)) {
                try {
                    SettingsResourceContext settings = createSettingsContext(context);
                    CharSequence label = best.loadLabel(pm);
                    icon = selectedIconDrawable(context, best, label, settings.getResources());
                } catch (Throwable ignored) {
                }
            }
            if (icon == null) {
                icon = loadApkIcon(best, pm);
            }
            icon = normalizeLauncherIcon(icon);
            Bitmap bitmap = drawableToBitmapForBadge(icon);
            if (bitmap == null) {
                return result;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            result.putByteArray("key_icon_png", out.toByteArray());
        } catch (Throwable ignored) {
        }
        return result;
    }

    public static Drawable normalizeLauncherIcon(Drawable icon) {
        return icon;
    }

    /**
     * Kept for smali/API compatibility. Source drawables remain untouched;
     * the common static raster path applies the one authoritative geometry.
     */
    public static Drawable normalizeImprovedIcon(Drawable icon) {
        return icon;
    }

    public static Drawable doppelgangerBadgeDrawable(Drawable original, PackageManager pm, Drawable systemBadged) {
        try {
            if (original == null) {
                return systemBadged;
            }
            Bitmap bitmap = drawableToBitmapForBadge(original);
            if (bitmap == null) {
                return original;
            }
            Bitmap badged = drawDoppelgangerBadge(bitmap);
            return badged == null ? original : new android.graphics.drawable.BitmapDrawable(null, badged);
        } catch (Throwable ignored) {
            return systemBadged == null ? original : systemBadged;
        }
    }

    public static Bitmap doppelgangerBitmap(Bitmap bitmap) {
        try {
            return bitmap == null ? null : drawDoppelgangerBadge(bitmap);
        } catch (Throwable ignored) {
            return bitmap;
        }
    }

    public static byte[] doppelgangerIconBytes(byte[] data, int userId) {
        if (data == null || !isDoppelgangerUserId(userId)) {
            return data;
        }
        ByteArrayOutputStream out = null;
        try {
            Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
            Bitmap badged = doppelgangerBitmap(bitmap);
            if (badged == null || badged == bitmap) {
                return data;
            }
            out = new ByteArrayOutputStream();
            badged.compress(Bitmap.CompressFormat.PNG, 100, out);
            return out.toByteArray();
        } catch (Throwable ignored) {
            return data;
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static Bitmap drawableToBitmapForBadge(Drawable drawable) {
        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();
        if (width <= 0) {
            width = 96;
        }
        if (height <= 0) {
            height = width;
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Rect oldBounds = new Rect(drawable.getBounds());
        drawable.setBounds(0, 0, width, height);
        drawable.draw(canvas);
        drawable.setBounds(oldBounds);
        return bitmap;
    }

    private static Bitmap drawDoppelgangerBadge(Bitmap base) {
        int width = base.getWidth();
        int height = base.getHeight();
        if (width <= 0 || height <= 0) {
            return base;
        }
        if (hasDoppelgangerBadge(base, width, height)) {
            return base;
        }
        Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        canvas.drawBitmap(base, 0, 0, paint);

        float size = Math.max(13f, Math.min(width, height) * 0.19f);
        float left = Math.max(1f, width * 0.125f);
        float bottom = height - Math.max(1f, height * DOPPELGANGER_BADGE_BOTTOM_MARGIN);
        float top = bottom - size;
        RectF shield = new RectF(left, top, left + size, bottom);
        Path shieldPath = buildDoppelgangerBadgePath(shield);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x2a000000);
        canvas.save();
        canvas.translate(Math.max(0.8f, size * 0.035f), Math.max(1.2f, size * 0.055f));
        canvas.drawPath(shieldPath, paint);
        canvas.restore();

        paint.setColor(0xff2b3036);
        canvas.drawPath(shieldPath, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.05f, size * 0.06f));
        paint.setColor(0xfafafafa);
        canvas.drawPath(shieldPath, paint);

        RectF inner = new RectF(shield.left + size * 0.15f, shield.top + size * 0.15f,
                shield.right - size * 0.15f, shield.bottom - size * 0.18f);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xffffffff);
        canvas.drawCircle(inner.left + size * 0.20f, inner.top + size * 0.28f, size * 0.045f, paint);
        canvas.drawCircle(inner.left + size * 0.48f, inner.top + size * 0.28f, size * 0.045f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(0.9f, size * 0.045f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        RectF smile = new RectF(inner.left + size * 0.12f, inner.top + size * 0.27f,
                inner.left + size * 0.57f, inner.top + size * 0.63f);
        canvas.drawArc(smile, 20, 140, false, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeCap(Paint.Cap.BUTT);
        return out;
    }

    private static boolean hasDoppelgangerBadge(Bitmap bitmap, int width, int height) {
        try {
            float size = Math.max(13f, Math.min(width, height) * 0.19f);
            float left = Math.max(1f, width * 0.125f);
            float bottom = height - Math.max(1f, height * DOPPELGANGER_BADGE_BOTTOM_MARGIN);
            float top = bottom - size;
            int sampleX = clamp(Math.round(left + size * 0.5f), 0, width - 1);
            int sampleY = clamp(Math.round(top + size * 0.45f), 0, height - 1);
            int center = bitmap.getPixel(sampleX, sampleY);
            if (!isNearColor(center, 0xff2b3036, 52)) {
                return false;
            }
            int borderX = clamp(Math.round(left + size * 0.22f), 0, width - 1);
            int borderY = clamp(Math.round(top + size * 0.18f), 0, height - 1);
            int border = bitmap.getPixel(borderX, borderY);
            return isNearColor(border, 0xffffffff, 72) || isNearColor(border, 0xfff0f0f0, 72);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Path buildDoppelgangerBadgePath(RectF rect) {
        float width = rect.width();
        float height = rect.height();
        float radius = width * 0.18f;
        float bottomArcDepth = height * 0.18f;
        Path path = new Path();
        path.moveTo(rect.left + radius, rect.top);
        path.lineTo(rect.right - radius, rect.top);
        path.quadTo(rect.right, rect.top, rect.right, rect.top + radius);
        path.lineTo(rect.right, rect.bottom - height * 0.34f);
        path.quadTo(rect.right, rect.bottom - height * 0.08f,
                rect.centerX(), rect.bottom + bottomArcDepth * 0.16f);
        path.quadTo(rect.left, rect.bottom - height * 0.08f,
                rect.left, rect.bottom - height * 0.34f);
        path.lineTo(rect.left, rect.top + radius);
        path.quadTo(rect.left, rect.top, rect.left + radius, rect.top);
        path.close();
        return path;
    }

    private static int clamp(int value, int min, int max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    private static boolean isNearColor(int color, int expected, int tolerance) {
        return Math.abs(Color.red(color) - Color.red(expected)) <= tolerance
                && Math.abs(Color.green(color) - Color.green(expected)) <= tolerance
                && Math.abs(Color.blue(color) - Color.blue(expected)) <= tolerance
                && Math.abs(Color.alpha(color) - Color.alpha(expected)) <= tolerance;
    }

    static void launchIconHubContribution(final Activity activity, final RedirectIconInfo info,
            final boolean request) {
        if (!requireIconHub(activity)) return;
        final Intent intent = new Intent("com.smartisan.iconhub.action."
                + (request ? "REQUEST_ADAPTATION" : "PREPARE_UPLOAD")).setPackage("com.smartisan.iconhub")
                .putExtra("com.smartisan.iconhub.extra.PROTOCOL", 1)
                .putExtra("com.smartisan.iconhub.extra.PACKAGE", info.packageName)
                .putExtra("com.smartisan.iconhub.extra.ACTIVITY",
                        TextUtils.isEmpty(info.componentName) ? null :
                        info.componentName.contains("/") ? info.componentName :
                        info.packageName + "/" + info.componentName)
                .putExtra("com.smartisan.iconhub.extra.APP_LABEL", info.displayName);
        if (request) {
            startIconHubContribution(activity, intent);
            return;
        }
        SMARTISAN_ICON_FETCH_EXECUTOR.execute(new Runnable() {
            public void run() {
                byte[] image = null;
                RedirectIconInfo selected = RedirectIconDB.getRedirectIconInfo(
                        activity, info.packageName, info.componentName);
                String mode = RedirectIconDB.modeOf(selected);
                if (RedirectIconDB.MODE_CUSTOM.equals(mode) && selected != null) {
                    image = selected.iconData;
                    File original = customShareOriginal(activity, info.packageName, info.componentName);
                    if (original.isFile()) {
                        try (InputStream input = new java.io.FileInputStream(original)) {
                            image = readAllBytes(input, 512 * 1024);
                        } catch (java.io.IOException ignored) {
                        }
                    }
                } else if (RedirectIconDB.MODE_RESOURCE.equals(mode)) {
                    String source = RedirectIconDB.resourceNameOf(selected);
                    File file = smartisanIconCacheFile(activity, source);
                    try (InputStream input = new java.io.FileInputStream(file)) {
                        image = readAllBytes(input, 512 * 1024);
                    } catch (java.io.IOException ignored) {
                    }
                }
                if (image == null && RedirectIconDB.MODE_AUTO.equals(mode)) {
                    String source = sIconHubMatches.get(info.packageName + "/" + info.componentName);
                    if (!TextUtils.isEmpty(source) && !IconHubSource.isUnavailable(source)) {
                        File file = smartisanIconCacheFile(activity, source);
                        try (InputStream input = new java.io.FileInputStream(file)) {
                            image = readAllBytes(input, 512 * 1024);
                        } catch (java.io.IOException ignored) {
                        }
                    }
                }
                if (image == null) {
                    Drawable drawable = null;
                    if (RedirectIconDB.MODE_PACK.equals(mode)) {
                        String pack = RedirectIconDB.packNameOf(selected);
                        String name = RedirectIconDB.packDrawableNameOf(selected);
                        drawable = TextUtils.isEmpty(name)
                                ? IconPackManager.getPackedIcon(activity, pack, info.packageName, info.componentName)
                                : IconPackManager.getPackedDrawable(activity, pack, name);
                    } else {
                        ResolveInfo resolved = resolveLauncherActivity(activity.getPackageManager(),
                                info.packageName, info.componentName);
                        if (resolved != null) {
                            try {
                                drawable = resolveManagedIconSource(activity, resolved,
                                        settingsResources(activity), null, selected).drawable;
                            } catch (Exception error) {
                                Log.w(LOG_TAG, "Unable to resolve icon for sharing", error);
                            }
                            if (drawable == null) drawable = loadApkIcon(resolved, activity.getPackageManager());
                        }
                    }
                    if (drawable instanceof BitmapDrawable) {
                        Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
                        if (bitmap != null && !bitmap.isRecycled()) {
                            ByteArrayOutputStream png = new ByteArrayOutputStream();
                            if (bitmap.compress(Bitmap.CompressFormat.PNG, 100, png)
                                    && png.size() <= 512 * 1024) image = png.toByteArray();
                        }
                    }
                }
                Uri staged = null;
                if (image != null && image.length <= 512 * 1024) {
                    try {
                        staged = com.smartisanos.home.settings.icons.IconShareProvider.stage(activity, image);
                    } catch (java.io.IOException ignored) {
                    }
                }
                final Uri uri = staged;
                activity.runOnUiThread(new Runnable() {
                    public void run() {
                        if (activity.isFinishing()) return;
                        if (uri == null) {
                            SmartisanToast.show(activity, "当前图标没有可投稿的 PNG 原图", Toast.LENGTH_SHORT);
                            return;
                        }
                        intent.putExtra("com.smartisan.iconhub.extra.ICON_URI", uri);
                        intent.setClipData(android.content.ClipData.newRawUri("icon", uri));
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startIconHubContribution(activity, intent);
                    }
                });
            }
        });
    }

    private static LinearLayout.LayoutParams iconChoiceEntryParams(Activity activity) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(activity, 72));
        params.setMargins(0, dp(activity, 12), 0, 0);
        return params;
    }

    private static void startIconHubContribution(Activity activity, Intent intent) {
        try {
            activity.startActivity(intent);
        } catch (RuntimeException error) {
            SmartisanToast.show(activity, "无法打开 Smartisan Icon", Toast.LENGTH_SHORT);
        }
    }

    static void launchIconHubPicker(Activity activity, RedirectIconInfo info) {
        if (!requireIconHub(activity)) return;
        SharedPreferences prefs = activity.getSharedPreferences(ICON_OVERRIDE_PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString("pending_iconhub_pick", info.getPrimaryId()).apply();
        try {
            activity.startActivityForResult(IconHubSource.pickIcon(info.packageName, info.componentName),
                    REQUEST_PICK_ICONHUB);
        } catch (android.content.ActivityNotFoundException | SecurityException error) {
            prefs.edit().remove("pending_iconhub_pick").apply();
            SmartisanToast.show(activity, "无法打开 Smartisan Icon 选图", Toast.LENGTH_SHORT);
        }
    }

    private static void onIconHubPicked(final Activity activity, int resultCode, Intent data) {
        if (activity == null) return;
        SharedPreferences prefs = activity.getSharedPreferences(ICON_OVERRIDE_PREFS, Context.MODE_PRIVATE);
        String key = prefs.getString("pending_iconhub_pick", "");
        prefs.edit().remove("pending_iconhub_pick").apply();
        if (resultCode != Activity.RESULT_OK || key.isEmpty()) return;
        final String[] target = splitIconKey(key);
        if (target[0].isEmpty()) return;
        final String component = "null".equals(target[1]) ? null : target[1];
        final String source = IconHubSource.pickedSource(data, target[0], component);
        if (source == null) return;
        SMARTISAN_ICON_FETCH_EXECUTOR.execute(new Runnable() {
            public void run() {
                final java.util.concurrent.atomic.AtomicReference<String> digest = new java.util.concurrent.atomic.AtomicReference<>();
                final boolean ready;
                if (isImprovedIconEnabled(activity)) {
                    ready = loadChoiceLibraryIcon(activity, activity.getResources(), source, false, digest) != null;
                } else {
                    ready = IconPreviewRepository.get(activity).cacheIconHubOriginal(source);
                }
                activity.runOnUiThread(new Runnable() {
                    public void run() {
                        if (!ready) {
                            SmartisanToast.show(activity, "暂时无法读取所选图标，请重试", Toast.LENGTH_SHORT);
                            return;
                        }
                        synchronized (sSmartisanIconCache) {
                            sSmartisanIconCache.remove(source);
                        }
                        saveSelectedLibraryIcon(activity, target[0], component, source, digest.get());
                        IconPreviewRepository.get(activity).invalidateAppCandidates(target[0]);
                        applyIconChanges(activity, Collections.singleton(target[0]));
                        invalidateActiveIconAdapter();
                    }
                });
            }
        });
    }

    public static boolean onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_PICK_ICONHUB) {
            onIconHubPicked(activity, resultCode, data);
            return true;
        }
        // Some role controllers reject immediately without a pause/resume pair.
        // Both return routes consume the same pending flag; neither trusts resultCode.
        if (requestCode == REQUEST_DEFAULT_HOME) {
            checkDefaultHomeReturn(activity);
            return true;
        }
        if (requestCode == REQUEST_BACKUP_TREE || requestCode == REQUEST_RESTORE_DOCUMENT) {
            return onBackupActivityResult(activity, requestCode, resultCode, data);
        }
        if (requestCode == 10) {
            return onWallpaperPicked(activity, resultCode, data);
        }
        if (requestCode != REQUEST_PICK_CUSTOM_ICON) {
            return false;
        }
        if (activity == null || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            SmartisanToast.show(activity, "未选择图片", Toast.LENGTH_SHORT);
            return true;
        }
        SharedPreferences iconPrefs = activity.getSharedPreferences(ICON_OVERRIDE_PREFS, Context.MODE_PRIVATE);
        String key = iconPrefs.getString(PREF_PENDING_CUSTOM_ICON_KEY, "");
        if (key.length() == 0) {
            SmartisanToast.show(activity, "没有找到要替换的应用", Toast.LENGTH_SHORT);
            return true;
        }
        try {
            byte[] iconData = saveCustomIcon(activity, key, data.getData());
            String[] parts = splitIconKey(key);
            RedirectIconDB.updateCustomIcon(activity, parts[0], parts[1], iconData);
            syncLocalCustomIcon(activity, parts[0], parts[1], iconData);
            IconPreviewRepository.get(activity).invalidateAppCandidates(parts[0]);
            int returnScrollY = iconPrefs.getInt(PREF_PENDING_CUSTOM_ICON_RETURN_SCROLL_Y, 0);
            int choiceScrollY = iconPrefs.getInt(PREF_PENDING_CUSTOM_ICON_CHOICE_SCROLL_Y, 0);
            boolean restoreChoice = iconPrefs.getBoolean(PREF_PENDING_CUSTOM_ICON_RESTORE_CHOICE, false);
            iconPrefs.edit().remove(PREF_PENDING_CUSTOM_ICON_KEY)
                    .remove(PREF_PENDING_CUSTOM_ICON_RETURN_SCROLL_Y)
                    .remove(PREF_PENDING_CUSTOM_ICON_CHOICE_SCROLL_Y)
                    .remove(PREF_PENDING_CUSTOM_ICON_RESTORE_CHOICE).apply();
            applyIconChanges(activity, Collections.singleton(parts[0]));
            if (restoreChoice) {
                reopenIconChoicePage(activity, parts[0], parts[1], returnScrollY, choiceScrollY);
            } else if (!invalidateActiveIconAdapter()) {
                showIconPage(activity, returnScrollY);
            }
            SmartisanToast.show(activity, "已应用自定义图标", Toast.LENGTH_SHORT);
        } catch (Throwable t) {
            SmartisanToast.show(activity, "图片读取失败，换一张再试", Toast.LENGTH_SHORT);
        }
        return true;
    }

    private static boolean onWallpaperPicked(Activity activity, int resultCode, Intent data) {
        if (activity == null || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            SmartisanToast.show(activity, "未选择图片", Toast.LENGTH_SHORT);
            return true;
        }
        final Uri uri = data.getData();
        try {
            int flags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            activity.getContentResolver().takePersistableUriPermission(uri, flags);
        } catch (Throwable ignored) {
        }
        final int generation = WALLPAPER_PICK_GENERATION.incrementAndGet();
        final long selectedAt = android.os.SystemClock.uptimeMillis();
        THEME_PREVIEW_FETCH_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                synchronized (WALLPAPER_SELECTION_LOCK) {
                    if (generation == WALLPAPER_PICK_GENERATION.get()) {
                        persistPickedWallpaper(activity, uri, generation, selectedAt);
                    }
                }
            }
        });
        return true;
    }

    private static void persistPickedWallpaper(final Activity activity, Uri uri, int generation, final long selectedAt) {
        try {
            String launcherUri = saveLauncherWallpaperCopy(activity, uri);
            if (launcherUri == null || launcherUri.length() == 0) {
                launcherUri = uri.toString();
            }
            if (generation != WALLPAPER_PICK_GENERATION.get()) return;
            syncLauncherWallpaperUri(activity, launcherUri);
            setLauncherWallpaperConstant(launcherUri);
            try {
                activity.getSharedPreferences(WALLPAPER_PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putString(PREF_WALLPAPER_URI, launcherUri)
                        .putString(PREF_WALLPAPER_THUMB, "")
                        .putBoolean(PREF_WALLPAPER_READY, true)
                        .commit();
            } catch (Throwable ignored) {
            }
            if ("file".equals(Uri.parse(launcherUri).getScheme())) {
                cleanupOldWallpaperCopies(activity, new File(Uri.parse(launcherUri).getPath()));
            }
            invalidateThemeWallpaperSync();
            Log.i(LOG_TAG, "WALLPAPER_PICK_SOURCE_READY elapsedMs="
                    + (android.os.SystemClock.uptimeMillis() - selectedAt));
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    if (generation != WALLPAPER_PICK_GENERATION.get()) return;
                    Context app = activity.getApplicationContext();
                    boolean refreshed = refreshLauncherWallpaperNow(app);
                    markWallpaperRefreshPending(app, !refreshed);
                    Log.i(LOG_TAG, "WALLPAPER_PICK_REFRESH_REQUESTED elapsedMs="
                            + (android.os.SystemClock.uptimeMillis() - selectedAt) + " refreshed=" + refreshed);
                    if (activity.isFinishing()
                            || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) return;
                    SmartisanToast.show(activity, "桌面壁纸已应用", Toast.LENGTH_SHORT);
                }
            });
            // Publish the selected original before optional compatibility copies.
            // These operations remain on the existing worker, never blocking selection UI.
            if (generation != WALLPAPER_PICK_GENERATION.get()) return;
            ensureThemeSystemWallpaper(activity);
            saveGaussianWallpaperCopy(activity, Uri.parse(launcherUri));
            if (generation != WALLPAPER_PICK_GENERATION.get()) return;
            String thumbPath = saveWallpaperThumbnail(activity, Uri.parse(launcherUri));
            if (generation != WALLPAPER_PICK_GENERATION.get()) return;
            activity.getSharedPreferences(WALLPAPER_PREFS, Context.MODE_PRIVATE).edit()
                    .putString(PREF_WALLPAPER_THUMB, thumbPath == null ? "" : thumbPath).commit();
        } catch (Throwable t) {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    SmartisanToast.show(activity, "壁纸设置失败", Toast.LENGTH_SHORT);
                }
            });
        }
    }

    private static String saveWallpaperThumbnail(Context context, Uri uri) {
        Bitmap bitmap = decodeUriBitmap(context, uri, 256);
        if (bitmap == null) {
            return null;
        }
        File out = new File(context.getFilesDir(), "launcher_wallpaper_thumb_" + System.currentTimeMillis() + ".jpg");
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(out);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos);
            return out.getAbsolutePath();
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (Throwable ignored) {
                }
            }
            try {
                bitmap.recycle();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String saveLauncherWallpaperCopy(Context context, Uri uri) {
        InputStream in = null;
        FileOutputStream out = null;
        try {
            File file = new File(context.getFilesDir(), "launcher_wallpaper_" + System.currentTimeMillis() + ".jpg");
            in = context.getContentResolver().openInputStream(uri);
            if (in == null) {
                return null;
            }
            out = new FileOutputStream(file);
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
            return Uri.fromFile(file).toString();
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable ignored) {
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void syncLauncherWallpaperUri(Context context, String uri) {
        if (uri == null || uri.length() == 0) {
            return;
        }
        try {
            context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putString(PREF_WALLPAPER_URI, uri)
                    .putString(KEY_DESKTOP_WALLPAPER_URI, uri)
                    .putString(KEY_LOCKSCREEN_BACKGROUND, uri)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putString(PREF_WALLPAPER_URI, uri)
                    .putString(KEY_DESKTOP_WALLPAPER_URI, uri)
                    .putString(KEY_LOCKSCREEN_BACKGROUND, uri)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            Settings.Global.putString(context.getContentResolver(), PREF_WALLPAPER_URI, uri);
            logOperation(context, "WALLPAPER", "settings_global_write_ok");
        } catch (Throwable t) {
            logOperation(context, "WALLPAPER", "settings_global_write_failed " + shortError(t));
        }
    }

    private static boolean isOriginalIconForced(ResolveInfo info) {
        try {
            Context context = currentApplicationContext();
            ActivityInfo ai = info == null ? null : info.activityInfo;
            if (context == null || ai == null) {
                return false;
            }
            RedirectIconInfo redirect = RedirectIconDB.getRedirectIconMetadata(context, ai.packageName, ai.name);
            return redirect != null && RedirectIconDB.MODE_ORIGINAL.equals(RedirectIconDB.modeOf(redirect));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void saveGaussianWallpaperCopy(Context context, Uri uri) {
        Bitmap bitmap = decodeUriBitmap(context, uri, 1440);
        if (bitmap == null) {
            return;
        }
        FileOutputStream out = null;
        try {
            File file = new File(context.getFilesDir(), "gaussian_wallpaper.png");
            out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
        } catch (Throwable ignored) {
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable ignored) {
                }
            }
            try {
                bitmap.recycle();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void cleanupOldWallpaperCopies(Context context, File keep) {
        try {
            File dir = context.getFilesDir();
            File[] files = dir == null ? null : dir.listFiles();
            if (files == null) {
                return;
            }
            long keepTime = keep == null ? 0 : keep.lastModified();
            for (int i = 0; i < files.length; i++) {
                File file = files[i];
                if (file == null || file.equals(keep)) {
                    continue;
                }
                String name = file.getName();
                if (name == null) {
                    continue;
                }
                boolean wallpaperCopy = name.startsWith("launcher_wallpaper_")
                        && !name.startsWith("launcher_wallpaper_thumb_")
                        && name.endsWith(".jpg");
                boolean oldFixedCopy = "launcher_wallpaper.jpg".equals(name);
                if ((wallpaperCopy || oldFixedCopy) && keepTime > 0 && file.lastModified() < keepTime) {
                    file.delete();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static Bitmap decodeLauncherWallpaperBitmap(Context context, String uri) {
        if (context == null) {
            return null;
        }
        if (uri == null || uri.length() == 0) {
            uri = selectedWallpaperUri(context);
        }
        if (uri == null || uri.length() == 0) {
            return null;
        }
        return decodeUriBitmap(context, Uri.parse(uri), 1440);
    }

    public static Drawable transparentWallpaperDrawableFallback(Context context) {
        try {
            WallpaperManager manager = WallpaperManager.getInstance(context);
            if (manager != null) {
                try {
                    Drawable drawable = manager.peekDrawable();
                    if (drawable != null) {
                        return drawable;
                    }
                } catch (Throwable ignored) {
                }
                try {
                    Drawable drawable = manager.getFastDrawable();
                    if (drawable != null) {
                        return drawable;
                    }
                } catch (Throwable ignored) {
                }
            }
            Bitmap bitmap = decodeLauncherWallpaperBitmap(context, currentLauncherWallpaperUri(context));
            if (bitmap == null) {
                return null;
            }
            Bitmap cropped = centerCropToScreen(context, bitmap);
            return new BitmapDrawable(context.getResources(), cropped == null ? bitmap : cropped);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Bitmap centerCropToScreen(Context context, Bitmap source) {
        if (context == null || source == null || source.isRecycled()) {
            return source;
        }
        int width = 0;
        int height = 0;
        try {
            Point point = new Point();
            WindowManager manager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            if (manager != null && manager.getDefaultDisplay() != null) {
                manager.getDefaultDisplay().getRealSize(point);
                width = point.x;
                height = point.y;
            }
        } catch (Throwable ignored) {
        }
        if (width <= 0 || height <= 0) {
            try {
                width = context.getResources().getDisplayMetrics().widthPixels;
                height = context.getResources().getDisplayMetrics().heightPixels;
            } catch (Throwable ignored) {
            }
        }
        if (width <= 0 || height <= 0 || source.getWidth() <= 0 || source.getHeight() <= 0) {
            return source;
        }
        float scale = Math.max(width / (float) source.getWidth(), height / (float) source.getHeight());
        int scaledWidth = Math.round(source.getWidth() * scale);
        int scaledHeight = Math.round(source.getHeight() * scale);
        Rect src = new Rect(0, 0, source.getWidth(), source.getHeight());
        RectF dst = new RectF((width - scaledWidth) / 2f, (height - scaledHeight) / 2f,
                (width + scaledWidth) / 2f, (height + scaledHeight) / 2f);
        Bitmap result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        canvas.drawBitmap(source, src, dst, paint);
        return result;
    }

    public static java.util.Set<String> desktopBackupImprovedSourceIds(Context context,
            String packageName, String componentName) {
        java.util.HashSet<String> sources = new java.util.HashSet<String>();
        IconPreviewRepository.ImprovedCandidate candidate = IconPreviewRepository.get(context)
                .resolveImprovedCandidate(packageName, componentName);
        if (candidate.exists && !TextUtils.isEmpty(candidate.sourceId)) sources.add(candidate.sourceId);
        ResolveInfo resolved = resolveLauncherActivity(context.getPackageManager(), packageName, componentName);
        String alias = smartisanSystemIconAlias(context, resolved);
        if (!TextUtils.isEmpty(alias)) sources.add(alias);
        return sources;
    }

    public static String wallpaperBackupPreviousTheme(Context context) {
        return readTransparentPreviousTheme(context);
    }

    /** Backup only the user's original, never derived wallpaper files or a foreign URI. */
    public static boolean exportWallpaperSourceForBackup(Context context, File output,
            com.smartisanos.launcher.backup.DesktopBackupController.CancellationToken cancellation)
            throws Exception {
        synchronized (WALLPAPER_SELECTION_LOCK) {
            String uri = selectedWallpaperUri(context);
            if (uri.length() == 0) return false;
            File parent = output.getParentFile();
            if (!parent.isDirectory() && !parent.mkdirs()) throw new java.io.IOException("Wallpaper backup directory failed");
            InputStream input = context.getContentResolver().openInputStream(Uri.parse(uri));
            if (input == null) throw new java.io.IOException("Selected wallpaper is unavailable");
            try {
                FileOutputStream stream = new FileOutputStream(output);
                try {
                    byte[] buffer = new byte[16384];
                    long total = 0;
                    int read;
                    while ((read = input.read(buffer)) != -1) {
                        if (cancellation != null) cancellation.throwIfCancelled();
                        total += read;
                        if (total > 20L * 1024L * 1024L) throw new java.io.IOException("Wallpaper exceeds backup entry limit (20 MiB)");
                        stream.write(buffer, 0, read);
                    }
                    if (total == 0) throw new java.io.IOException("Selected wallpaper is empty");
                } finally { stream.close(); }
            } finally { input.close(); }
            return true;
        }
    }

    /** Restore through the same URI owner; the restore coordinator reloads the scene. */
    public static void restoreWallpaperSourceFromBackup(Context context, File source, String previousTheme)
            throws Exception {
        WALLPAPER_PICK_GENERATION.incrementAndGet();
        synchronized (WALLPAPER_SELECTION_LOCK) {
            if (previousTheme.length() > 0 && !saveTransparentPreviousTheme(context, previousTheme)) {
                throw new java.io.IOException("Underlying wallpaper theme restore failed");
            }
            if (source == null) {
                clearStoredLauncherWallpaper(context);
            } else {
                String stagedUri = saveLauncherWallpaperCopy(context, Uri.fromFile(source));
                if (stagedUri == null || stagedUri.length() == 0) {
                    throw new java.io.IOException("Wallpaper restore copy failed");
                }
                // The next Launcher process can open the existing fixed-path fallback
                // even when Android returns an older wallpaper preference at startup.
                File staged = new File(Uri.parse(stagedUri).getPath());
                File restored = new File(context.getFilesDir(), "launcher_wallpaper.jpg");
                try {
                    android.system.Os.rename(staged.getAbsolutePath(), restored.getAbsolutePath());
                } finally {
                    if (staged.exists()) staged.delete();
                }
                String uri = Uri.fromFile(restored).toString();
                syncLauncherWallpaperUri(context, uri);
                if (!context.getSharedPreferences(WALLPAPER_PREFS, Context.MODE_PRIVATE).edit()
                        .putString(PREF_WALLPAPER_URI, uri).putString(PREF_WALLPAPER_THUMB, "")
                        .putBoolean(PREF_WALLPAPER_READY, true)
                        .putBoolean(PREF_WALLPAPER_REFRESH_PENDING, true).commit()) {
                    throw new java.io.IOException("Wallpaper restore preference commit failed");
                }
                setLauncherWallpaperConstant(uri);
                cleanupOldWallpaperCopies(context, restored);
            }
            // Never write the old active theme while restore is still applying preferences.
            // The existing cold reload initializes the target theme and performs synchronization.
            invalidateThemeWallpaperSync();
            context.getSharedPreferences(WALLPAPER_PREFS, Context.MODE_PRIVATE).edit()
                    .remove("launcher_theme_default_source").remove("launcher_theme_default_uri").commit();
        }
    }

    public static String currentLauncherWallpaperUri(Context context) {
        String selected = selectedWallpaperUri(context);
        if (selected.length() > 0 || context == null) return selected;
        try {
            ThemeWallpaperSource source = themeWallpaperSource(context);
            if (source == null || !source.defaultRender) return "";
            SharedPreferences prefs = context.getSharedPreferences(WALLPAPER_PREFS, Context.MODE_PRIVATE);
            if (source.defaultKey.equals(prefs.getString("launcher_theme_default_source", ""))) {
                return prefs.getString("launcher_theme_default_uri", "");
            }
        } catch (ReflectiveOperationException error) {
            Log.w(LOG_TAG, "DEFAULT_WALLPAPER_SOURCE_UNAVAILABLE", error);
        }
        return "";
    }

    private static void publishDefaultWallpaperSource(final Context app, final ThemeWallpaperSource source,
            Bitmap prepared) throws java.io.IOException {
        // Android 14+ cannot reliably read the applied wallpaper. Keep the same
        // prepared source for the original renderer, separately from the user's photo.
        File file = new File(app.getFilesDir(), "launcher_theme_default.png");
        File temporary = new File(app.getFilesDir(), "launcher_theme_default.pending");
        try {
            FileOutputStream output = new FileOutputStream(temporary);
            try {
                if (!prepared.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    throw new java.io.IOException("Default background encode failed");
                }
            } finally { output.close(); }
            if (!isCurrentWallpaperSource(app, source)) return;
            if (!temporary.renameTo(file)) throw new java.io.IOException("Default background publish failed");
            app.getSharedPreferences(WALLPAPER_PREFS, Context.MODE_PRIVATE).edit()
                    .putString("launcher_theme_default_source", source.defaultKey)
                    .putString("launcher_theme_default_uri", Uri.fromFile(file).toString()).commit();
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() {
                    if (isCurrentWallpaperRequest(source)) refreshLauncherWallpaperSurface();
                }
            });
        } catch (ReflectiveOperationException error) {
            throw new java.io.IOException("Default background selection unavailable", error);
        } finally { temporary.delete(); }
    }

    public static boolean isLauncherWallpaperTheme(Context context) {
        return shouldShowLauncherWallpaperSetting(context);
    }

    static boolean shouldShowLauncherWallpaperSetting(Context context) {
        if (isTransparentThemeEnabled(context)) {
            return true;
        }
        return "smartisan_theme_aero".equals(currentTheme(context));
    }

    private static Bitmap decodeUriBitmap(Context context, Uri uri, int target) {
        if (uri != null && "file".equalsIgnoreCase(uri.getScheme())) {
            try {
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(uri.getPath(), bounds);
                int sample = 1;
                int max = Math.max(bounds.outWidth, bounds.outHeight);
                while (max / sample > target * 2) {
                    sample *= 2;
                }
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = sample;
                opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
                return BitmapFactory.decodeFile(uri.getPath(), opts);
            } catch (Throwable ignored) {
            }
        }
        InputStream in = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            in = context.getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, bounds);
            try {
                in.close();
            } catch (Throwable ignored) {
            }
            in = null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, target, target);
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            in = context.getContentResolver().openInputStream(uri);
            return BitmapFactory.decodeStream(in, null, options);
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    // A successful Application belongs to this process; failures and other Contexts stay retryable.
    private static volatile android.app.Application sCurrentApplication;

    public static Context currentApplicationContext() {
        android.app.Application cached = sCurrentApplication;
        if (cached != null) return cached;
        try {
            Class<?> thread = Class.forName("android.app.ActivityThread");
            Object app = thread.getMethod("currentApplication").invoke(null);
            if (app instanceof Context) {
                if (app instanceof android.app.Application) {
                    sCurrentApplication = (android.app.Application) app;
                }
                return (Context) app;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Stable source identity shared by previews, desktop source resolution and final cache keys. */
    public static String desktopIconSourceType(Object itemInfo) {
        Context context = currentApplicationContext();
        if (context == null || itemInfo == null) return "DEFAULT";
        String pkg = itemFieldValue(itemInfo, "packageName");
        String component = itemFieldValue(itemInfo, "componentName");
        RedirectIconInfo redirect = RedirectIconDB.getRedirectIconInfo(context, pkg, component);
        String mode = RedirectIconDB.modeOf(redirect);
        if (RedirectIconDB.MODE_ORIGINAL.equals(mode)) return "DEFAULT";
        if (RedirectIconDB.MODE_CUSTOM.equals(mode)) {
            return redirect != null && redirect.iconData != null ? "CUSTOM" : "DEFAULT";
        }
        if (RedirectIconDB.MODE_RESOURCE.equals(mode)) {
            return hasEffectiveManagedDesktopSource(context, pkg, component) ? "RESOURCE" : "DEFAULT";
        }
        if (RedirectIconDB.MODE_PACK.equals(mode)
                && IconSourceManager.isInstalledIconPack(context, RedirectIconDB.packNameOf(redirect))) {
            return hasEffectiveManagedDesktopSource(context, pkg, component) ? "PACK" : "DEFAULT";
        }
        IconSourceManager.Selection global = IconSourceManager.get(context);
        if (global.type == IconSourceManager.Type.IMPROVED) {
            return hasEffectiveManagedDesktopSource(context, pkg, component)
                    ? "IMPROVED" : "DEFAULT";
        }
        if (global.type == IconSourceManager.Type.PACK) {
            return hasEffectiveManagedDesktopSource(context, pkg, component) ? "PACK" : "DEFAULT";
        }
        return "DEFAULT";
    }

    public static boolean desktopDefaultCircleEnabled(Object itemInfo) {
        return desktopDefaultCircleEnabled(itemInfo, desktopIconSourceType(itemInfo));
    }

    /** Use the source actually resolved for this render, not the persisted preference. */
    public static boolean desktopDefaultCircleEnabled(Object itemInfo, String effectiveType) {
        Context context = currentApplicationContext();
        if (context == null || itemInfo == null) return false;
        return DefaultIconCircleRenderer.appliesToSelection(
                DefaultIconCircleRenderer.isCircleEnabled(context), effectiveType);
    }

    public static String desktopIconSourceIdentity(Object itemInfo) {
        return desktopIconSourceIdentity(itemInfo, desktopIconSourceType(itemInfo));
    }

    /** Reuse the effective type resolved immediately before building the same source key. */
    static String desktopIconSourceIdentity(Object itemInfo, String effectiveType) {
        Context context = currentApplicationContext();
        if (context == null || itemInfo == null) return "default";
        if ("DEFAULT".equals(effectiveType)) return "default";
        String pkg = itemFieldValue(itemInfo, "packageName");
        String component = itemFieldValue(itemInfo, "componentName");
        RedirectIconInfo redirect = RedirectIconDB.getRedirectIconInfo(context, pkg, component);
        return desktopIconSourceIdentity(context, effectiveType, redirect);
    }

    private static String desktopIconSourceIdentity(Context context, String effectiveType,
                                                     RedirectIconInfo redirect) {
        if ("DEFAULT".equals(effectiveType)) return "default";
        String mode = RedirectIconDB.modeOf(redirect);
        if (RedirectIconDB.MODE_CUSTOM.equals(mode)) {
            return "custom:" + (redirect == null || redirect.iconData == null
                    ? 0 : redirect.iconData.length);
        }
        if (RedirectIconDB.MODE_RESOURCE.equals(mode)) {
            return "resource:" + String.valueOf(RedirectIconDB.resourceNameOf(redirect));
        }
        if (RedirectIconDB.MODE_PACK.equals(mode)
                && IconSourceManager.isInstalledIconPack(context, RedirectIconDB.packNameOf(redirect))) {
            return redirect.drawableName;
        }
        IconSourceManager.Selection global = IconSourceManager.get(context);
        return global.type == IconSourceManager.Type.PACK
                ? "pack:" + String.valueOf(global.packageName)
                : global.type == IconSourceManager.Type.IMPROVED ? "improved" : "default";
    }

    /** One-call snapshot for texture keys; never retained or recycled by the caller. */
    static ManagedIconSource desktopSourceForTextureKey(Object itemInfo) {
        return desktopSourceForItem(itemInfo, true);
    }

    /** Call-local source/type/identity for drawing; no Bitmap or selection survives this call. */
    static ManagedIconSource desktopSourceForComposition(Object itemInfo) {
        return desktopSourceForItem(itemInfo, false);
    }

    private static ManagedIconSource desktopSourceForItem(Object itemInfo, boolean keyOnly) {
        Context context = currentApplicationContext();
        if (context == null || itemInfo == null
                || !"0".equals(itemFieldValue(itemInfo, "userId"))) return null;
        String pkg = itemFieldValue(itemInfo, "packageName");
        String component = itemFieldValue(itemInfo, "componentName");
        if (TextUtils.isEmpty(pkg) || TextUtils.isEmpty(component)) return null;
        try {
            RedirectIconInfo redirect = null;
            if (!keyOnly) {
                redirect = RedirectIconDB.getRedirectIconInfo(context, pkg, component);
                String mode = RedirectIconDB.modeOf(redirect);
                // The old type query decides explicit DEFAULT without resolving an Activity.
                if (RedirectIconDB.MODE_ORIGINAL.equals(mode)
                        || (RedirectIconDB.MODE_AUTO.equals(mode)
                        && IconSourceManager.get(context).type == IconSourceManager.Type.DEFAULT)) {
                    return new ManagedIconSource(null, "DEFAULT", "DEFAULT", "default");
                }
            }
            ResolveInfo resolved = resolveLauncherActivity(context.getPackageManager(), pkg, component);
            // Preserve the existing component/profile fallback rules outside this exact route.
            if (resolved == null || resolved.activityInfo == null
                    || !pkg.equals(resolved.activityInfo.packageName)
                    || !component.equals(resolved.activityInfo.name)) return null;
            if (keyOnly) redirect = RedirectIconDB.getRedirectIconInfo(context, pkg, component);
            String mode = RedirectIconDB.modeOf(redirect);
            if (keyOnly && (RedirectIconDB.MODE_ORIGINAL.equals(mode)
                    || (RedirectIconDB.MODE_AUTO.equals(mode)
                    && IconSourceManager.get(context).type == IconSourceManager.Type.DEFAULT))) {
                String hash = defaultDesktopSourceFingerprint(context, resolved);
                if (hash != null) {
                    return new ManagedIconSource(null, "DEFAULT", "DEFAULT",
                            desktopIconSourceIdentity(context, "DEFAULT", redirect), hash);
                }
            }
            if (keyOnly && (RedirectIconDB.MODE_AUTO.equals(mode)
                    && IconSourceManager.get(context).type == IconSourceManager.Type.IMPROVED
                    || (RedirectIconDB.MODE_RESOURCE.equals(mode)
                    && shouldFollowIconHub(context, pkg, component, null)))) {
                ManagedIconSource fastImproved =
                        improvedDesktopSourceFingerprint(context, resolved, redirect, mode);
                if (fastImproved != null) {
                    return fastImproved;
                }
            }
            SettingsResourceContext settings = createSettingsContext(context);
            ManagedIconSource managed = resolveManagedIconSource(context, resolved,
                    settings.getResources(), null, redirect);
            String type = "DEFAULT";
            if (RedirectIconDB.MODE_CUSTOM.equals(mode)) {
                if (redirect != null && redirect.iconData != null) type = "CUSTOM";
            } else if (managed.drawable != null) {
                if (RedirectIconDB.MODE_RESOURCE.equals(mode)) type = "RESOURCE";
                else if (managed.choiceKey.startsWith("PACK:")) type = "PACK";
                else if (!RedirectIconDB.MODE_ORIGINAL.equals(mode)) type = "IMPROVED";
            }
            if (!keyOnly) {
                // No exact redirect means the existing desktop loader may use its single-Activity fallback.
                // Reuse the type check, but let that loader recheck missing/late artwork as before.
                Drawable drawable = redirect != null && component.equals(redirect.componentName)
                        ? normalizeLauncherIcon(managed.drawable) : null;
                return new ManagedIconSource(drawable, managed.choiceKey, type,
                        desktopIconSourceIdentity(context, type, redirect));
            }
            if (managed.drawable == null) {
                // A nonblocking pack/library miss can become ready during fallback.
                // Keep that second resolution; only its confirmed APK fallback can use metadata.
                if (RedirectIconDB.MODE_AUTO.equals(mode)
                        && IconSourceManager.get(context).type == IconSourceManager.Type.IMPROVED) {
                    // Reuse only this call's validated component; the override is still rechecked.
                    return loadIconForComponentSource(context, pkg, component, true, resolved);
                }
                return new ManagedIconSource(loadIconForComponent(context, pkg, component), "DEFAULT");
            }
            return new ManagedIconSource(normalizeLauncherIcon(managed.drawable), managed.choiceKey, type,
                    desktopIconSourceIdentity(context, type, redirect));
        } catch (Throwable ignored) {
            // The original complete path remains responsible for exceptional resolution.
            return null;
        }
    }

    /** Metadata identity for verified IconHub / cached online PNGs so key lookup avoids decoding. */
    private static ManagedIconSource improvedDesktopSourceFingerprint(
            Context context, ResolveInfo resolved, RedirectIconInfo redirect, String mode) {
        ActivityInfo ai = resolved == null ? null : resolved.activityInfo;
        if (ai == null || LauncherSettingBridge.isDynamicIconPackage(ai.packageName)) return null;
        if (!sIconHubProjectionLoaded) loadStoredIconHubProjection(context);
        String target = ai.packageName + "/" + ai.name;
        Map<String, String> matches = sIconHubMatches;
        String publishedSource = matches.get(target);
        String type = RedirectIconDB.MODE_RESOURCE.equals(mode) ? "RESOURCE" : "IMPROVED";
        if (!TextUtils.isEmpty(publishedSource) && !IconHubSource.isUnavailable(publishedSource)) {
            String digest = sIconHubDigests.get(publishedSource);
            if (!TextUtils.isEmpty(digest)
                    && IconPreviewRepository.get(context).hasVerifiedIconHubRaster(digest)) {
                return new ManagedIconSource(null, "IMPROVED:" + publishedSource, type,
                        desktopIconSourceIdentity(context, type, redirect),
                        "iconhub:v1:" + publishedSource + ':' + digest);
            }
            return null;
        }
        if (matches.containsKey(target)) {
            return null;
        }
        String alias = smartisanSystemIconAlias(context, resolved);
        if (!TextUtils.isEmpty(alias) && !alias.startsWith("ch-") && !IconHubSource.isUnavailable(alias)) {
            ManagedIconSource hit = onlineFileFingerprint(context, alias, type, redirect);
            if (hit != null) return hit;
        }
        String local = smartisanIconNameFor(context, resolved);
        if (!TextUtils.isEmpty(local) && !local.startsWith("ch-") && !IconHubSource.isUnavailable(local)) {
            return null;
        }
        if (!ai.packageName.startsWith("ch-") && !IconHubSource.isUnavailable(ai.packageName)) {
            ManagedIconSource hit = onlineFileFingerprint(context, ai.packageName, type, redirect);
            if (hit != null) return hit;
        }
        return null;
    }

    private static ManagedIconSource onlineFileFingerprint(
            Context context, String sourceId, String type, RedirectIconInfo redirect) {
        File file = smartisanIconCacheFile(context, sourceId);
        if (file == null || !file.isFile()) return null;
        long length = file.length();
        if (length <= 0L) return null;
        String hash = "online-file:v1:" + sourceId + ':' + length + ':' + file.lastModified();
        return new ManagedIconSource(null, "IMPROVED:" + sourceId, type,
                desktopIconSourceIdentity(context, type, redirect), hash);
    }

    /** Installed APK/configuration identity; obtaining a texture key must not decode its icon. */
    private static String defaultDesktopSourceFingerprint(Context context, ResolveInfo resolved) {
        ActivityInfo activity = resolved.activityInfo;
        ApplicationInfo application = activity.applicationInfo;
        long installed = packageVersionStamp(context, activity.packageName);
        if (installed <= 0L || application == null || TextUtils.isEmpty(application.sourceDir)) {
            return null;
        }
        return "apk-default:v1:" + installed + ':' + application.sourceDir
                + ':' + application.publicSourceDir + ':' + application.uid
                + ':' + resolved.icon + ':' + activity.icon + ':' + application.icon
                + ':' + context.getResources().getConfiguration().toString();
    }

    private static boolean hasEffectiveManagedDesktopSource(
            Context context, String packageName, String componentName) {
        if (context == null || TextUtils.isEmpty(packageName)) return false;
        try {
            ResolveInfo resolved = resolveLauncherActivity(
                    context.getPackageManager(), packageName, componentName);
            if (resolved == null) return false;
            SettingsResourceContext settings = createSettingsContext(context);
            return resolveManagedIcon(context, resolved, settings.getResources(), null) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String itemFieldValue(Object itemInfo, String fieldName) {
        try {
            Object value = itemInfo.getClass().getField(fieldName).get(itemInfo);
            return value == null ? "" : String.valueOf(value);
        } catch (Throwable ignored) {
            return "";
        }
    }

    static void showThemePage(final Activity activity) {
        showThemePage(activity, -1);
    }

    public static String displayNameForDesktopItem(String packageName, String componentName,
                                                    String fallback) {
        try {
            Context context = currentApplicationContext();
            RedirectIconInfo info = RedirectIconDB.getRedirectIconMetadata(context, packageName, componentName);
            if (info != null && !TextUtils.isEmpty(info.displayName)) {
                return info.displayName;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    public static String localizedDesktopSettingsLabel(String fallback) {
        Context context = currentApplicationContext();
        if (context == null) return fallback;
        return getString(context, "launcher_setting_name", fallback);
    }

    public static String localizedDesktopSettingsItemLabel(String packageName, String componentName,
                                                            String fallback) {
        if ("com.smartisanos.launcher".equals(packageName)
                && "com.smartisanos.launcher.theme.ThemeChooserActivity".equals(componentName)
                && (fallback == null || "桌面设置".equals(fallback) || "桌面設定".equals(fallback)
                    || "Desktop Settings".equals(fallback)
                    || "Launcher Settings".equals(fallback))) {
            return localizedDesktopSettingsLabel("Desktop Settings");
        }
        return fallback;
    }

    static void showThemePage(final Activity activity, final int restoreScrollY) {
        showThemePage(activity, restoreScrollY, true);
    }

    private static void showThemePage(final Activity activity, final int restoreScrollY, boolean forward) {
        ThemeSettingsPage.showThemePage(activity, restoreScrollY, forward);
    }

    static void bindThemeGridContent(final Activity activity,
                                             final SettingsResourceContext context,
                                             final Resources resources,
                                             final View root,
                                             final GridView installed,
                                             final GridView notInstalled,
                                             final int restoreScrollY) {
        final ThemeListState state = loadThemeListState(activity);
        final ThemePreviewAdapter installedAdapter = installed == null ? null
                : new ThemePreviewAdapter(activity, context, resources, true, state);
        final ThemePreviewAdapter onlineAdapter = notInstalled == null ? null
                : new ThemePreviewAdapter(activity, context, resources, false, state);
        if (installed != null) {
            installed.setAdapter(installedAdapter);
            installed.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
                public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    ThemeEntry entry = installedAdapter.entryAt(position);
                    if (entry == null) return;
                    stopThemePagePolling();
                    sThemePageScrollY = currentScrollY(activity);
                    showThemeItemPage(activity, entry);
                }
            });
        }
        if (notInstalled != null) {
            notInstalled.setAdapter(onlineAdapter);
            notInstalled.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
                public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    ThemeEntry entry = onlineAdapter.entryAt(position);
                    if (entry == null) return;
                    stopThemePagePolling();
                    sThemePageScrollY = currentScrollY(activity);
                    showThemeItemPage(activity, entry);
                }
            });
        }
        startThemePagePolling(activity, installedAdapter, onlineAdapter, state.hasActiveDownload);
        restoreScroll(root, restoreScrollY);
    }

    private static void startThemePagePolling(final Activity activity,
                                              final ThemePreviewAdapter installedAdapter,
                                              final ThemePreviewAdapter onlineAdapter) {
        startThemePagePolling(activity, installedAdapter, onlineAdapter, true);
    }

    private static void startThemePagePolling(final Activity activity,
                                              final ThemePreviewAdapter installedAdapter,
                                              final ThemePreviewAdapter onlineAdapter,
                                              boolean needsRefresh) {
        stopThemePagePolling();
        sThemePollingOwner = new WeakReference<Activity>(activity);
        sThemePollingInstalled = new WeakReference<ThemePreviewAdapter>(installedAdapter);
        sThemePollingOnline = new WeakReference<ThemePreviewAdapter>(onlineAdapter);
        if (!needsRefresh) return;
        sThemePageHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        final Context app = activity.getApplicationContext();
        final WeakReference<Activity> owner = new WeakReference<Activity>(activity);
        sThemePageRunnable = new Runnable() {
            public void run() {
                final Handler handler = sThemePageHandler;
                final Runnable polling = this;
                if (handler == null || sThemePageRunnable != polling) return;
                sThemePageQuery = THEME_PREVIEW_FETCH_EXECUTOR.submit(new Runnable() {
                    public void run() {
                        final ThemeListState state = loadThemeListState(app);
                        handler.post(new Runnable() {
                            public void run() {
                                Activity current = owner.get();
                                if (current == null || current.isFinishing()
                                        || sThemePageHandler != handler || sThemePageRunnable != polling
                                        || sThemePollingOwner == null || sThemePollingOwner.get() != current) return;
                                if (installedAdapter != null) installedAdapter.applyState(state);
                                if (onlineAdapter != null) onlineAdapter.applyState(state);
                                if (state.hasActiveDownload) handler.postDelayed(polling, 1000);
                                else pauseThemePagePolling();
                            }
                        });
                    }
                });
            }
        };
        sThemePageHandler.post(sThemePageRunnable);
    }

    static void stopThemePagePolling() {
        pauseThemePagePolling();
        sThemePollingOwner = null;
        sThemePollingInstalled = null;
        sThemePollingOnline = null;
    }

    private static void pauseThemePagePolling() {
        if (sThemePageQuery != null) {
            sThemePageQuery.cancel(false);
            sThemePageQuery = null;
        }
        if (sThemePageHandler != null && sThemePageRunnable != null) {
            sThemePageHandler.removeCallbacks(sThemePageRunnable);
            sThemePageHandler = null;
            sThemePageRunnable = null;
        }
    }

    static void showThemeItemPage(final Activity activity, final ThemeEntry initialEntry) {
        ThemeSettingsPage.showThemeItemPage(activity, initialEntry);
    }

    static int currentThemePageScrollY() {
        return sThemePageScrollY;
    }

    static void fitThemeDetailPreview(final Activity activity, final Resources resources, final View root) {
        final View preview = find(resources, root, "phone_detail_preview");
        final View title = find(resources, root, "view_title");
        final View dots = find(resources, root, "theme_color_dot_list");
        final View image = find(resources, root, "theme_preview_img_large");
        final View frame = find(resources, root, "theme_preview_bg");
        if (preview == null || title == null || dots == null || image == null || frame == null) {
            return;
        }
        root.post(new Runnable() {
            public void run() {
                try {
                    int baseW = resources.getDimensionPixelSize(
                            resources.getIdentifier("theme_preview_detail_phone_black_w", "dimen", SETTINGS_PKG));
                    int baseH = resources.getDimensionPixelSize(
                            resources.getIdentifier("theme_preview_detail_phone_black_h", "dimen", SETTINGS_PKG));
                    int availableW = Math.max(1, preview.getWidth() - dp(activity, 24));
                    int availableH = Math.max(1, dots.getTop() - title.getBottom() - dp(activity, 18));
                    float scale = Math.min(1.0f, Math.min((float) availableW / baseW, (float) availableH / baseH));
                    int targetW = Math.max(1, Math.round(baseW * scale));
                    int targetH = Math.max(1, Math.round(baseH * scale));
                    resizeView(image, targetW, targetH);
                    resizeView(frame, targetW, targetH);
                    frame.setMinimumWidth(0);
                    frame.setMinimumHeight(0);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void resizeView(View view, int width, int height) {
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp == null) {
            return;
        }
        if (lp.width == width && lp.height == height) {
            return;
        }
        lp.width = width;
        lp.height = height;
        view.setLayoutParams(lp);
    }

    static void centerThemeDetailPreview(final Resources resources, final View root) {
        final View preview = find(resources, root, "phone_detail_preview");
        final View title = find(resources, root, "view_title");
        final View dots = find(resources, root, "theme_color_dot_list");
        if (preview == null || title == null || dots == null) {
            return;
        }
        root.post(new Runnable() {
            public void run() {
                int top = title.getBottom();
                int bottom = dots.getTop();
                int availableHeight = bottom - top;
                int previewHeight = preview.getHeight();
                if (availableHeight <= previewHeight || previewHeight <= 0) {
                    preview.setTranslationY(0);
                    return;
                }
                int targetTop = top + (availableHeight - previewHeight) / 2;
                preview.setTranslationY(targetTop - preview.getTop());
            }
        });
    }

    static void showWallpaperPage(final Activity activity) {
        WallpaperSettingsPage.showWallpaperPage(activity);
    }

    static void addWallpaperBlurSwitch(final Activity activity, SettingsResourceContext context,
                                               Resources resources, View replacedList) {
        if (!(replacedList instanceof ViewGroup)) {
            return;
        }
        ViewGroup scroll = (ViewGroup) replacedList;
        if (scroll.getChildCount() == 0 || !(scroll.getChildAt(0) instanceof LinearLayout)) {
            return;
        }
        LinearLayout content = (LinearLayout) scroll.getChildAt(0);
        final SettingItemSwitch item = new SettingItemSwitch(context);
        item.setTitle("桌面壁纸模糊效果");
        item.setChecked(readSystemBool(activity, KEY_TRANSPARENT_WALLPAPER_BLUR, false));
        setBackground(item, resources, "selector_setting_sub_item_bg_single");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(context, 72));
        lp.topMargin = dp(context, 12);
        content.addView(item, lp);
        View.OnClickListener listener = new View.OnClickListener() {
            public void onClick(View v) {
                boolean next = !item.isChecked();
                item.setCheckedAnimated(next);
                writeOriginalBoolIntSetting(activity, KEY_TRANSPARENT_WALLPAPER_BLUR, next);
                applyTransparentWallpaperBlur(activity);
            }
        };
        bindSwitchControlOnly(item, listener);
    }

    static void showPageFlipPage(final Activity activity) {
        WallpaperSettingsPage.showPageFlipPage(activity);
    }

    static IconPreviewRepository.RequestSession sCurrentIconPageSession;
    static WeakReference<Activity> sCurrentIconPageOwner;
    static IconLibrarySearchPage sCurrentIconLibraryPage;

    public static void onIconPackSearchDirectoryInvalidated() {
        if (sCurrentIconLibraryPage != null) sCurrentIconLibraryPage.refreshDirectory();
    }

    static void cancelCurrentIconPageSession(Context context) {
        ++sIconPageLoadGeneration;
        if (sCurrentIconLibraryPage != null) {
            sCurrentIconLibraryPage.close();
            sCurrentIconLibraryPage = null;
        }
        if (sCurrentIconPageSession != null) {
            try {
                IconPreviewRepository.get(context).cancelSession(sCurrentIconPageSession);
            } catch (Throwable ignored) {}
            sCurrentIconPageSession = null;
            sCurrentIconPageOwner = null;
        }
    }

    static void showIconPage(final Activity activity) {
        showIconPage(activity, -1);
    }

    private static void showIconPage(final Activity activity, int restoreScrollY) {
        showIconPage(activity, restoreScrollY, true);
    }

    static void showIconPage(final Activity activity, int restoreScrollY, boolean forward) {
        try {
            cancelCurrentIconPageSession(activity);
            sCurrentIconPageSession = IconPreviewRepository.get(activity).openSession("APP_ICON_LIST");
            sCurrentIconPageOwner = new WeakReference<Activity>(activity);
            sRestoreIconPageScrollY = restoreScrollY;
            try {
                Class.forName("com.smartisanos.home.settings.icons.IconPackManager")
                        .getMethod("warmUpIconPackList", Context.class).invoke(null, activity);
            } catch (Throwable ignored) {
            }
            IconSettingsPage.bindIconList(activity, forward);
        } catch (Throwable t) {
            showFailure(activity, t);
        } finally {
            sRestoreIconPageScrollY = -1;
        }
    }

    static ScrollView replaceSimpleListWithScroll(Activity activity, SettingsResourceContext context,
                                                    Resources resources, ListView list, SimpleTextAdapter adapter,
                                                    View.OnClickListener[] listeners) {
        ViewGroup parent = (ViewGroup) list.getParent();
        if (parent == null) {
            return null;
        }
        int index = parent.indexOfChild(list);
        ViewGroup.LayoutParams listLp = list.getLayoutParams();
        int id = list.getId();
        parent.removeView(list);
        ScrollView scroll = new ScrollView(context);
        scroll.setId(id);
        scroll.setFillViewport(false);
        scroll.setFocusable(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < adapter.getCount(); i++) {
            View row = adapter.getView(i, null, content);
            if (listeners != null && i < listeners.length && listeners[i] != null) {
                row.setClickable(true);
                row.setOnClickListener(guardedSettingsClick("list_row_" + i, listeners[i]));
            }
            content.addView(row);
        }
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        parent.addView(scroll, index, listLp);
        if (sRestoreIconPageScrollY > 0) {
            final ScrollView target = scroll;
            final int scrollY = sRestoreIconPageScrollY;
            target.post(new Runnable() {
                public void run() {
                    target.scrollTo(0, scrollY);
                }
            });
        }
        return scroll;
    }

    static int sAppIconFilter;

    static int nextIconPageLoadGeneration() {
        return ++sIconPageLoadGeneration;
    }

    static int currentRestoreIconPageScrollY() {
        return sRestoreIconPageScrollY;
    }

    static void applyIconListSearchQuery(ListView list, String query) {
        android.widget.ListAdapter current = list.getAdapter();
        if (current instanceof android.widget.HeaderViewListAdapter) {
            current = ((android.widget.HeaderViewListAdapter) current).getWrappedAdapter();
        }
        if (current instanceof AppIconAdapter) {
            ((AppIconAdapter) current).setSearchQuery(query);
        }
    }

    static boolean renderCachedIconPageIfAvailable(final int generation, final Activity activity,
                                                   final SettingsResourceContext context,
                                                   final Resources resources, final ListView list,
                                                   final LinearLayout footer, final int restoreY) {
        final IconPageData cached = cachedIconPageData();
        if (cached == null) {
            return false;
        }
        renderIconPageList(activity, context, resources, list, footer, cached, restoreY);
        if (!isIconPageDataFresh()) {
            list.postDelayed(new Runnable() {
                public void run() {
                    loadIconPageDataAsync(generation, activity, context, resources, list, footer, true, -1);
                }
            }, 480L);
        }
        return true;
    }

    private static IconPageData cachedIconPageData() {
        synchronized (MaintainedLauncherSettingsHost.class) {
            return sIconPageDataCache;
        }
    }

    private static boolean isIconPageDataFresh() {
        synchronized (MaintainedLauncherSettingsHost.class) {
            return sIconPageDataCache != null
                    && android.os.SystemClock.uptimeMillis() - sIconPageDataCacheUptime
                    < ICON_PAGE_CACHE_FRESH_MS;
        }
    }

    static boolean isActivityInvalid(Activity activity) {
        return activity == null || activity.isFinishing()
                || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed());
    }

    static void loadIconPageDataAsync(final int generation, final Activity activity,
                                              final SettingsResourceContext context,
                                              final Resources resources, final ListView list,
                                              final LinearLayout footer, final boolean forceRefresh,
                                              final int restorePosition) {
        if (generation != sIconPageLoadGeneration || isActivityInvalid(activity)) {
            return;
        }
        final Context appContext = activity.getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                long started = android.os.SystemClock.elapsedRealtime();
                logOperation(appContext, "ICON_LIST", forceRefresh ? "refresh_start" : "load_start");
                final IconPageData data = loadIconPageData(appContext, forceRefresh);
                logOperation(appContext, "ICON_LIST", "load_complete count=" + (data == null || data.entries == null ? 0 : data.entries.size())
                        + ", elapsed_ms=" + (android.os.SystemClock.elapsedRealtime() - started));
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        if (generation != sIconPageLoadGeneration
                                || isActivityInvalid(activity)
                                || list.getWindowToken() == null) {
                            return;
                        }
                        renderIconPageList(activity, context, resources, list, footer, data,
                                forceRefresh ? list.getFirstVisiblePosition() : restorePosition);
                    }
                });
            }
        }, "smartisan-icon-list-loader").start();
    }

    private static void renderIconPageList(Activity activity, SettingsResourceContext context,
                                           Resources resources, ListView list, LinearLayout footer,
                                           IconPageData data, int restorePosition) {
        try {
            long startMs = android.os.SystemClock.elapsedRealtime();
            IconPreviewRepository.logPerf("ICON_PAGE_BUILD_BEGIN", "", "", 0, "PAGE", 0, 0);
            AppIconAdapter adapter = new AppIconAdapter(activity, context, resources,
                    data.entries, data.iconManager);
            AppIconAdapter previousAdapter = sActiveAppIconAdapter == null ? null : sActiveAppIconAdapter.get();
            boolean seededRows = restorePosition >= 0 && adapter.seedKnownRows(previousAdapter);
            synchronized (MaintainedLauncherSettingsHost.class) {
                sActiveAppIconAdapter = new java.lang.ref.WeakReference<AppIconAdapter>(adapter);
            }
            adapter.rowsReadyAction = new Runnable() {
                private boolean first = true;
                public void run() {
                    footer.removeAllViews();
                    footer.addView(iconPageFooter(activity, context, resources),
                            new LinearLayout.LayoutParams(-1, -2));
                    if (first && restorePosition > 0) list.setSelection(restorePosition);
                    first = false;
                }
            };
            adapter.rowsFailedAction = new Runnable() {
                public void run() {
                    footer.removeAllViews();
                    TextView failure = text(context, "应用图标加载失败", 16, 0xff9d9fa6, false);
                    failure.setGravity(Gravity.CENTER);
                    footer.addView(failure, new LinearLayout.LayoutParams(-1, dp(context, 88)));
                }
            };
            if (list.getTag() instanceof EditText) {
                EditText editor = (EditText) list.getTag();
                if (seededRows) editor.setText(previousAdapter.searchQuery);
                adapter.setSearchQuery(editor.getText().toString());
            }
            list.setAdapter(adapter);
            if (seededRows) adapter.rowsReadyAction.run();
            if (!seededRows || !isIconPageDataFresh()) adapter.rebuildRows();
            IconPreviewRepository.logPerf("ICON_PAGE_BUILD_END", "", "", 0, "PAGE", 0, android.os.SystemClock.elapsedRealtime() - startMs);
            list.setOnScrollListener(new AbsListView.OnScrollListener() {
                public void onScrollStateChanged(AbsListView view, int state) {
                    if (state == AbsListView.OnScrollListener.SCROLL_STATE_IDLE) {
                        int first = list.getFirstVisiblePosition();
                        int visible = Math.max(1, list.getChildCount());
                        adapter.requestVisibleRange(first, visible,
                                IconPreviewRepository.Priority.P0_VISIBLE);
                        adapter.requestVisibleRange(Math.max(0, first - visible), visible * 3,
                                IconPreviewRepository.Priority.P1_ADJACENT);
                    }
                }
                private boolean bindPosted;
                private final Runnable bindFrame = new Runnable() { public void run() {
                    bindPosted = false;
                    adapter.requestVisibleRange(list.getFirstVisiblePosition(), list.getChildCount(),
                            IconPreviewRepository.Priority.P0_VISIBLE);
                }};
                public void onScroll(AbsListView view, int first, int visible, int total) {
                    if (bindPosted) return;
                    bindPosted = true;
                    list.postOnAnimation(bindFrame);
                }
            });
            list.post(new Runnable() {
                public void run() {
                    IconPreviewRepository.logPerf("ICON_PAGE_FIRST_VISIBLE", "", "", 0, "PAGE", 0, 0);
                    adapter.requestVisibleRange(list.getFirstVisiblePosition(),
                            Math.max(1, list.getChildCount()), IconPreviewRepository.Priority.P0_VISIBLE);
                }
            });
        } catch (Throwable ignored) {
            logOperation(activity, "ICON_LIST", "render_failed " + shortError(ignored));
            footer.removeAllViews();
            TextView failure = text(context, "应用图标加载失败", 16, 0xff9d9fa6, false);
            failure.setGravity(Gravity.CENTER);
            footer.addView(failure, new LinearLayout.LayoutParams(-1, dp(context, 88)));
        }
    }

    private static IconPageData loadIconPageData(Context context, boolean forceRefresh) {
        long now = android.os.SystemClock.uptimeMillis();
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (!forceRefresh && sIconPageDataCache != null
                    && now - sIconPageDataCacheUptime < ICON_PAGE_CACHE_FRESH_MS) {
                return sIconPageDataCache;
            }
        }
        Context appContext = context == null ? null : context.getApplicationContext();
        if (appContext == null) appContext = context;
        IconManager manager = new IconManager(appContext);
        List<RedirectIconInfo> entries = AppIconAdapter.loadEntries(appContext, manager);
        ArrayList<IconPreviewRepository.AppIconRowModel> snapshotRows =
                new ArrayList<IconPreviewRepository.AppIconRowModel>();
        Map<String, List<String>> variants = loadIconVariantMap(appContext);
        for (RedirectIconInfo entry : entries) {
            ResolveInfo resolved = manager.getResolveInfo(entry.packageName, entry.componentName);
            ActivityInfo ai = resolved == null ? null : resolved.activityInfo;
            List<String> names = variants == null ? null : variants.get(entry.packageName);
            String candidate = names == null || names.isEmpty() ? "" : names.get(0);
            String mode = RedirectIconDB.modeOf(entry);
            snapshotRows.add(new IconPreviewRepository.AppIconRowModel(entry.packageName,
                    entry.componentName, entry.ownerId,
                    manager.getLableForPackage(entry.packageName, entry.componentName), mode,
                    RedirectIconDB.resourceNameOf(entry), !TextUtils.isEmpty(candidate), candidate,
                    false, "", "", packageVersionStamp(appContext, entry.packageName)));
        }
        IconPageData data = new IconPageData(manager, entries,
                new IconPreviewRepository.AppIconSnapshot(snapshotRows));
        synchronized (MaintainedLauncherSettingsHost.class) {
            sIconPageDataCache = data;
            sIconPageDataCacheUptime = android.os.SystemClock.uptimeMillis();
        }
        return data;
    }

    static long packageVersionStamp(Context context, String packageName) {
        if (context == null || TextUtils.isEmpty(packageName)) return 0L;
        try {
            return context.getPackageManager().getPackageInfo(packageName, 0).lastUpdateTime;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    static Runnable backToMainAction(final Activity activity) {
        return new Runnable() {
            public void run() {
                cancelCurrentIconPageSession(activity);
                show(activity, settingsPageScroll("MAIN"), true);
            }
        };
    }

    private static Runnable backToOcdOptionsAction(final Activity activity) {
        return new Runnable() {
            public void run() {
                showOcdOptionsPage(activity, false);
            }
        };
    }

    static View.OnClickListener settingsTitleBackClick(final Activity activity, final String page) {
        return new View.OnClickListener() {
            public void onClick(View v) {
                Log.i("SettingsNavigation", "SETTINGS_TITLE_BACK_CLICK page=" + page);
                activity.onBackPressed();
            }
        };
    }

    static void bindBackTitle(final Activity activity, Resources resources, View root, String idName,
                                      String titleText, String page, Runnable backAction) {
        markSettingsPage(root, page);
        registerSettingsBackActionPublic(activity, page, backAction);
        TextView btnBack = (TextView) find(resources, root, "btn_back");
        if (btnBack != null) {
            btnBack.setOnClickListener(settingsTitleBackClick(activity, page));
        }
        TextView tvTitle = (TextView) find(resources, root, "tv_title");
        if (tvTitle != null) {
            tvTitle.setText(titleText);
        }
        View title = find(resources, root, idName);
        if (title instanceof Title) {
            Title smartisanTitle = (Title) title;
            smartisanTitle.setTitle(titleText);
            smartisanTitle.setBackClickListener(settingsTitleBackClick(activity, page));
        }
    }

    private static void scheduleSettingsResourcesWarm(Context context) {
        if (context == null || sSettingsResources != null) {
            return;
        }
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (sSettingsResources != null || sSettingsResourcesWarmPending) {
                return;
            }
            sSettingsResourcesWarmPending = true;
        }
        final Context app = context.getApplicationContext() == null
                ? context : context.getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                try {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                    settingsResources(app);
                } catch (Throwable ignored) {
                } finally {
                    synchronized (MaintainedLauncherSettingsHost.class) {
                        sSettingsResourcesWarmPending = false;
                    }
                }
            }
        }, "MaintainedSettingsResourcesWarm").start();
    }

    private static boolean sImmediateSettingsNavigation;

    private enum AppearanceSurface { PAGE, DIALOG, POPUP }

    private static final java.util.WeakHashMap<View, OpenAppearance> OPEN_APPEARANCES =
            new java.util.WeakHashMap<>();

    private static final class OpenAppearance {
        final WeakReference<Activity> activity;
        final Resources resources;
        final AppearanceSurface surface;
        Boolean dark;

        OpenAppearance(Activity activity, Resources resources, AppearanceSurface surface) {
            this.activity = new WeakReference<>(activity);
            this.resources = resources;
            this.surface = surface;
        }

        void apply(View root, boolean dark) {
            if (this.dark != null && this.dark == dark) return;
            this.dark = dark;
            Context context = root.getContext();
            if (dark) {
                SettingsAppearance.remember(root);
                if (surface == AppearanceSurface.PAGE) {
                    int left = root.getPaddingLeft(), top = root.getPaddingTop(),
                            right = root.getPaddingRight(), bottom = root.getPaddingBottom();
                    root.setBackground(new android.graphics.drawable.ColorDrawable(0xff141416));
                    root.setPadding(left, top, right, bottom);
                }
                SettingsAppearance.applyDarkThemeRecursive(context, resources, root, true);
            } else {
                SettingsAppearance.restoreLightTheme(context, resources, root);
            }
            root.invalidate();
        }
    }

    private static void trackSettingsAppearance(Activity activity, View root, Resources resources,
                                                AppearanceSurface surface) {
        if (root == null) return;
        ensureThemeMemoryCallbacks(root.getContext());
        OpenAppearance appearance = OPEN_APPEARANCES.get(root);
        if (appearance == null) {
            if (surface == AppearanceSurface.PAGE && resources != null) {
                SettingsAppearance.bindPageChrome(resources, root);
            }
            appearance = new OpenAppearance(activity, resources, surface);
            OPEN_APPEARANCES.put(root, appearance);
        }
        appearance.apply(root, isSettingsDarkMode(activity == null ? root.getContext() : activity));
    }

    static void refreshSettingsAppearance(int nightMode) {
        boolean dark = nightMode == Configuration.UI_MODE_NIGHT_YES;
        for (Map.Entry<View, OpenAppearance> entry :
                new ArrayList<>(OPEN_APPEARANCES.entrySet())) {
            View root = entry.getKey();
            if (root == null || !root.isAttachedToWindow()) continue;
            OpenAppearance appearance = entry.getValue();
            Activity activity = appearance.activity.get();
            if (activity != null && appearance.surface == AppearanceSurface.PAGE) tuneWindow(activity);
            appearance.apply(root, dark);
        }
    }

    public static void onSettingsConfigurationChanged(Activity activity, Configuration configuration) {
        tuneWindow(activity);
        refreshSettingsAppearance(configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK);
    }

    static void setSettingsContentView(Activity activity, Context animContext,
                                               Resources resources, View root, boolean forward) {
        setSettingsContentView(activity, animContext, resources, root, forward, true);
    }

    static void setSettingsContentView(Activity activity, Context animContext,
                                                Resources resources, final View root,
                                                boolean forward, boolean animate) {
        if (LauncherSettingsOverlayHost.isLauncherActivity(activity)
                && !LauncherSettingsOverlayHost.isShowing(activity)) return;
        boolean darkSettings = isSettingsDarkMode(activity);
        trackSettingsAppearance(activity, root, resources, AppearanceSurface.PAGE);
        tuneScrollBars(root);
        final ViewGroup overlayPages = LauncherSettingsOverlayHost.pagesFor(activity);
        if (activity != null && overlayPages == null) {
            applyLauncherNavigationBarSetting(activity);
            View contentHost = activity.findViewById(android.R.id.content);
            if (contentHost != null) {
                // Paint the extra top inset with the same color as the settings status bar.
                contentHost.setBackgroundColor(darkSettings ? 0xff161618 : 0xfff7f7f7);
                contentHost.setPadding(contentHost.getPaddingLeft(),
                        com.smartisanos.launcher.compat.StatusBarHeightCompat.settingsTopSpacing(activity),
                        contentHost.getPaddingRight(), contentHost.getPaddingBottom());
            }
        }
        if (activity == null || root == null || !animate || sImmediateSettingsNavigation) {
            if (overlayPages != null) {
                LauncherSettingsOverlayHost.showPageDirect(activity, root);
            } else if (activity != null) {
                activity.setContentView(root);
            }
            return;
        }
        ViewGroup content = overlayPages;
        try {
            if (content == null) content = (ViewGroup) activity.findViewById(android.R.id.content);
        } catch (Throwable ignored) {
        }
        if (content == null || content.getChildCount() == 0) {
            if (overlayPages != null) LauncherSettingsOverlayHost.showPageDirect(activity, root);
            else activity.setContentView(root);
            return;
        }

        // Keep the previous page attached until the incoming page has covered it.  Calling
        // setContentView() first exposes the window background for one frame on some ROMs.
        final ViewGroup host = content;
        // A rapid second navigation can arrive while the first pair is still attached.
        // Collapse that pair to the newest page before starting the next transition.
        while (host.getChildCount() > 1) {
            View stale = host.getChildAt(0);
            stale.animate().cancel();
            host.removeViewAt(0);
        }
        final View previous = host.getChildAt(host.getChildCount() - 1);
        saveSettingsPageScrollState(previous);
        Log.i("SettingsNavigation", "SETTINGS_NAV_SHOW from=" + settingsPageId(previous)
                + " to=" + settingsPageId(root) + " activity="
                + Integer.toHexString(System.identityHashCode(activity)));
        try {
            if (root.getParent() instanceof ViewGroup) {
                ((ViewGroup) root.getParent()).removeView(root);
            }
            previous.animate().cancel();
            root.animate().cancel();
            previous.clearAnimation();
            root.clearAnimation();
        } catch (Throwable ignored) {
        }

        int width = host.getWidth();
        if (width <= 0) {
            width = activity.getResources().getDisplayMetrics().widthPixels;
        }
        if (width <= 0) {
            if (overlayPages != null) LauncherSettingsOverlayHost.showPageDirect(activity, root);
            else activity.setContentView(root);
            return;
        }
        final int direction = forward ? 1 : -1;
        final float distance = width;
        root.setTranslationX(direction * distance);
        try {
            root.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            previous.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        } catch (Throwable ignored) {
        }
        host.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        restoreSettingsPageScrollState(root);

        final DecelerateInterpolator interpolator = new DecelerateInterpolator(1.35f);
        final boolean[] transitionStarted = new boolean[]{false};
        final Runnable startTransition = new Runnable() {
            public void run() {
                if (transitionStarted[0] || root.getParent() != host) {
                    return;
                }
                transitionStarted[0] = true;
                previous.animate()
                        .translationX(-direction * distance * 0.12f)
                        .setDuration(180L)
                        .setInterpolator(interpolator)
                        .start();
                root.animate()
                        .translationX(0f)
                        .setDuration(180L)
                        .setInterpolator(interpolator)
                        .withEndAction(new Runnable() {
                            public void run() {
                                try {
                                    previous.animate().cancel();
                                    previous.setTranslationX(0f);
                                    previous.setLayerType(View.LAYER_TYPE_NONE, null);
                                    root.setLayerType(View.LAYER_TYPE_NONE, null);
                                    if (previous.getParent() == host) {
                                        host.removeView(previous);
                                    }
                                } catch (Throwable ignored) {
                                }
                            }
                        })
                        .start();
            }
        };
        // Translation uses the known host width, so it can start on the next frame without
        // waiting for a pre-draw callback. This also keeps rapid back/forward taps responsive.
        root.postOnAnimation(startTransition);
    }

    static GridView asGrid(View view) {
        return view instanceof GridView ? (GridView) view : null;
    }

    static ListView asList(View view) {
        return view instanceof ListView ? (ListView) view : null;
    }

    private static void restoreScroll(final View root, final int scrollY) {
        if (root == null || scrollY < 0) {
            return;
        }
        final ViewTreeObserver observer = root.getViewTreeObserver();
        if (observer == null || !observer.isAlive()) {
            root.post(new Runnable() {
                public void run() {
                    ScrollView scrollView = firstScrollView(root);
                    if (scrollView != null) {
                        scrollView.scrollTo(0, scrollY);
                    }
                }
            });
            return;
        }
        observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            public boolean onPreDraw() {
                ViewTreeObserver currentObserver = root.getViewTreeObserver();
                if (currentObserver != null && currentObserver.isAlive()) {
                    currentObserver.removeOnPreDrawListener(this);
                }
                ScrollView scrollView = firstScrollView(root);
                if (scrollView != null) {
                    scrollView.scrollTo(0, scrollY);
                }
                return true;
            }
        });
    }

    static void tuneScrollBars(View view) {
        if (view == null) {
            return;
        }
        view.setVerticalScrollBarEnabled(false);
        view.setHorizontalScrollBarEnabled(false);
        if (view instanceof ScrollView || view instanceof AbsListView) {
            view.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        }
        if (view instanceof AbsListView) {
            AbsListView list = (AbsListView) view;
            list.setFastScrollEnabled(false);
            list.setFastScrollAlwaysVisible(false);
            list.setSmoothScrollbarEnabled(false);
            list.setScrollingCacheEnabled(false);
            list.setTextFilterEnabled(false);
            list.clearTextFilter();
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                tuneScrollBars(group.getChildAt(i));
            }
        }
    }

    static void hideInputMethod(Activity activity, View focusView) {
        try {
            Window window = activity.getWindow();
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            Object service = activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (service instanceof InputMethodManager) {
                View target = focusView == null ? window.getDecorView() : focusView;
                ((InputMethodManager) service).hideSoftInputFromWindow(target.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {
        }
    }

    static String getString(Resources resources, String name, String fallback) {
        int id = resources.getIdentifier(name, "string", SETTINGS_PKG);
        return id == 0 ? fallback : resources.getString(id);
    }

    static String getString(Context context, String name, String fallback) {
        Resources resources = context instanceof Activity
                ? getMaintainedResources((Activity) context) : null;
        if (resources == null) {
            try {
                resources = createSettingsContext(context).getResources();
            } catch (Throwable ignored) {
            }
        }
        return resources == null ? fallback : getString(resources, name, fallback);
    }

    static String getFormattedString(Resources resources, String name,
            String fallback, Object... args) {
        int id = resources.getIdentifier(name, "string", SETTINGS_PKG);
        return id == 0
                ? String.format(java.util.Locale.getDefault(), fallback, args)
                : resources.getString(id, args);
    }

    static String themeDisplayName(Resources resources, ThemeEntry entry) {
        if (entry == null) {
            return "";
        }
        String resourceName = entry.id.toLowerCase(java.util.Locale.US) + "_name";
        return getString(resources, resourceName, entry.name);
    }

    static int drawable(Resources resources, String name) {
        if (name == null) {
            return 0;
        }
        return IconPreviewRepository.drawableResourceId(resources, name, SETTINGS_PKG);
    }

    static void pickWallpaper(Activity activity) {
        if (isSettingsClickGuardActive("pick_wallpaper")) {
            return;
        }
        logOperation(activity, "ACTION", "pick_wallpaper");
        Log.d(LOG_TAG, "pickWallpaper requested by user");
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            activity.startActivityForResult(intent, 10);
        } catch (Throwable t) {
            SmartisanToast.show(activity, "当前没有可用的图片选择器", Toast.LENGTH_SHORT);
        }
    }

    static void bindGrid(final Activity activity, final Resources resources, View root) {
        final PreviewSettingItemView grid12 = asPreview(find(resources, root, "smartisan_launcher_9_grids"));
        final PreviewSettingItemView grid20 = asPreview(find(resources, root, "smartisan_launcher_16_grids"));
        if (grid12 == null || grid20 == null) {
            return;
        }
        int gridCheckId = drawable(resources, "zz_pro3_option_selected");
        int grid12Icon = drawable(resources, "zz_pro3_launcher_grid_12");
        int grid20Icon = drawable(resources, "zz_pro3_launcher_grid_20");
        if (gridCheckId != 0) {
            grid12.configurePro3Option(36, 63, gridCheckId, 11f);
            grid20.configurePro3Option(36, 63, gridCheckId, 11f);
            if (grid12Icon != 0) grid12.setPreviewResource(grid12Icon);
            if (grid20Icon != 0) grid20.setPreviewResource(grid20Icon);
        }
        grid12.setTitleText(getString(resources, "grid_12_title", "十二宫格"));
        grid20.setTitleText(getString(resources, "grid_20_title", "二十宫格"));
        updateGridChecks(activity, grid12, grid20);
        grid12.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                confirmLauncherMode(activity, 12);
            }
        });
        grid20.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                confirmLauncherMode(activity, 20);
            }
        });

        final PreviewSettingItemView themeClassic =
                asPreview(find(resources, root, "smartisan_launcher_theme_classic"));
        final PreviewSettingItemView themeTransparent =
                asPreview(find(resources, root, "smartisan_launcher_theme_transparent"));
        final boolean transparent = isTransparentThemeEnabled(activity);
        if (themeClassic != null && themeTransparent != null) {
            int themeCheckId = drawable(resources, "zz_pro3_lock_style_active");
            int transIconId = drawable(resources, "zz_pro3_transparent_theme");
            themeClassic.configurePro3Option(48, 48, themeCheckId, 11f);
            themeTransparent.configurePro3Option(48, 48, themeCheckId, 11f);
            themeClassic.setTitleText(getString(resources, "material_theme", "材质主题"));
            themeTransparent.setTitleText(getString(resources, "transparent_theme_title", "透明主题"));
            if (transIconId != 0) themeTransparent.setPreviewResource(transIconId);
            themeClassic.setCheckedState(!transparent);
            themeTransparent.setCheckedState(transparent);
            themeClassic.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (isTransparentThemeEnabled(activity)) {
                        confirmTransparentThemeMode(activity, false);
                    }
                }
            });
            themeTransparent.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (!isTransparentThemeEnabled(activity)) {
                        confirmTransparentThemeMode(activity, true);
                    }
                }
            });
            loadSingleBlockThemeDot(activity, themeClassic);
        }

        View frameView = find(resources, root, "id_launcher_mode_frame");
        if (frameView instanceof ImageView) {
            loadSingleBlockPhoneFrame(resources, (ImageView) frameView);
        }

        View previewView = find(resources, root, "id_launcher_mode_preview");
        if (previewView instanceof ImageView) {
            loadSingleBlockPhonePreview(activity, resources, (ImageView) previewView,
                    readLauncherMode(activity), transparent);
        }
    }

    private static void loadSingleBlockPhoneFrame(Resources resources, ImageView target) {
        int resId = drawable(resources, "zz_pro3_preview_phone");
        if (resId == 0) {
            return;
        }
        float density = resources.getDisplayMetrics().density;
        int targetW = Math.max(240, Math.round(94f * density));
        int targetH = Math.max(540, Math.round(211f * density));
        String cacheKey = "single_block_frame:" + targetW + "x" + targetH;
        Bitmap cached;
        synchronized (sSingleBlockPreviewCache) {
            cached = sSingleBlockPreviewCache.get(cacheKey);
        }
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            return;
        }
        Bitmap decoded = decodeSampledResourceBitmap(resources, resId, targetW, targetH);
        if (decoded != null) {
            synchronized (sSingleBlockPreviewCache) {
                sSingleBlockPreviewCache.put(cacheKey, decoded);
            }
            target.setImageBitmap(decoded);
        } else {
            target.setImageResource(resId);
        }
    }

    private static Bitmap decodeSampledResourceBitmap(
            Resources resources, int resId, int targetW, int targetH) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            bounds.inScaled = false;
            BitmapFactory.decodeResource(resources, resId, bounds);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inScaled = false;
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, targetW, targetH);
            return BitmapFactory.decodeResource(resources, resId, options);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String resolveMaterialThemeIdForPreview(Context context) {
        String id = currentTheme(context);
        if (id == null || id.length() == 0 || "smartisan_theme_trans".equals(id)) {
            id = readTransparentPreviousTheme(context);
        }
        if (id == null || id.length() == 0 || "smartisan_theme_trans".equals(id)) {
            id = "smartisan_theme_blue";
        }
        return id;
    }

    private static void loadSingleBlockThemeDot(final Activity activity, final PreviewSettingItemView target) {
        final String themeId = resolveMaterialThemeIdForPreview(activity);
        final String cacheKey = "single_block_dot:" + themeId;
        Bitmap cached;
        synchronized (sSingleBlockPreviewCache) {
            cached = sSingleBlockPreviewCache.get(cacheKey);
        }
        if (cached != null && !cached.isRecycled()) {
            target.setPreviewBitmap(cached);
            return;
        }
        final Object token = new Object();
        target.setTag(token);
        final Context app = activity.getApplicationContext();
        final WeakReference<Activity> owner = new WeakReference<Activity>(activity);
        final WeakReference<PreviewSettingItemView> viewRef = new WeakReference<PreviewSettingItemView>(target);
        THEME_PREVIEW_FETCH_EXECUTOR.execute(new Runnable() {
            @Override public void run() {
                Bitmap bmp = assetBitmap(app, "theme_preview/" + themeId + "/dot.png");
                if (bmp == null) {
                    bmp = assetBitmap(app, "theme_preview/smartisan_theme_blue/dot.png");
                }
                if (bmp == null) {
                    bmp = assetBitmap(app, "theme_preview/smartisan_theme_black/dot.png");
                }
                if (bmp != null) {
                    synchronized (sSingleBlockPreviewCache) {
                        sSingleBlockPreviewCache.put(cacheKey, bmp);
                    }
                }
                final Bitmap result = bmp;
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override public void run() {
                        Activity act = owner.get();
                        PreviewSettingItemView v = viewRef.get();
                        if (act != null && !act.isDestroyed() && !act.isFinishing()
                                && v != null && v.getTag() == token && result != null) {
                            v.setPreviewBitmap(result);
                        }
                    }
                });
            }
        });
    }

    private static void loadSingleBlockPhonePreview(final Activity activity, final Resources resources,
            final ImageView target, final int mode, final boolean transparent) {
        final int grid = mode == 20 ? 20 : 12;
        float density = resources.getDisplayMetrics().density;
        final int targetW = Math.max(220, Math.round(82.5f * density));
        final int targetH = Math.max(480, Math.round(178.5f * density));
        if (transparent) {
            int resId = drawable(resources, grid == 20
                    ? "zz_pro3_transparent_launcher_20" : "zz_pro3_transparent_launcher_12");
            if (resId != 0) {
                target.setTag(null);
                String transKey = "single_block_trans:" + grid + ":" + targetW + "x" + targetH;
                Bitmap cachedTrans;
                synchronized (sSingleBlockPreviewCache) {
                    cachedTrans = sSingleBlockPreviewCache.get(transKey);
                }
                if (cachedTrans != null && !cachedTrans.isRecycled()) {
                    target.setImageBitmap(cachedTrans);
                    return;
                }
                Bitmap decoded = decodeSampledResourceBitmap(resources, resId, targetW, targetH);
                if (decoded != null) {
                    synchronized (sSingleBlockPreviewCache) {
                        sSingleBlockPreviewCache.put(transKey, decoded);
                    }
                    target.setImageBitmap(decoded);
                } else {
                    target.setImageResource(resId);
                }
                return;
            }
        }
        final String themeId = resolveMaterialThemeIdForPreview(activity);
        final String cacheKey = "single_block_screen:" + themeId + ":" + grid + ":" + targetW + "x" + targetH;
        Bitmap cached;
        synchronized (sSingleBlockPreviewCache) {
            cached = sSingleBlockPreviewCache.get(cacheKey);
        }
        if (cached != null && !cached.isRecycled()) {
            target.setTag(null);
            target.setImageBitmap(cached);
            return;
        }
        final Object token = new Object();
        target.setTag(token);
        final Context app = activity.getApplicationContext();
        final WeakReference<Activity> owner = new WeakReference<Activity>(activity);
        final WeakReference<ImageView> viewRef = new WeakReference<ImageView>(target);
        THEME_PREVIEW_FETCH_EXECUTOR.execute(new Runnable() {
            @Override public void run() {
                String[] paths = new String[]{
                        "theme_preview/" + themeId + "/" + grid + "/delta_L.jpg",
                        "theme_preview/" + themeId + "/" + grid + "/trident_L.jpg",
                        "theme_preview/smartisan_theme_blue/" + grid + "/delta_L.jpg",
                        "theme_preview/smartisan_theme_black/" + grid + "/delta_L.jpg"
                };
                Bitmap bmp = null;
                for (int i = 0; i < paths.length && bmp == null; i++) {
                    bmp = decodeSampledAssetBitmap(app, paths[i], targetW, targetH);
                }
                if (bmp != null) {
                    synchronized (sSingleBlockPreviewCache) {
                        sSingleBlockPreviewCache.put(cacheKey, bmp);
                    }
                }
                final Bitmap result = bmp;
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override public void run() {
                        Activity act = owner.get();
                        ImageView v = viewRef.get();
                        if (act != null && !act.isDestroyed() && !act.isFinishing()
                                && v != null && v.getTag() == token && result != null) {
                            v.setImageBitmap(result);
                        }
                    }
                });
            }
        });
    }

    private static Bitmap decodeSampledAssetBitmap(Context context, String name, int targetW, int targetH) {
        InputStream in = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            in = context.getAssets().open(name);
            BitmapFactory.decodeStream(in, null, bounds);
            try {
                in.close();
            } catch (Throwable ignored) {
            }
            in = null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, targetW, targetH);
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            in = context.getAssets().open(name);
            return BitmapFactory.decodeStream(in, null, options);
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static PreviewSettingItemView asPreview(View view) {
        return view instanceof PreviewSettingItemView ? (PreviewSettingItemView) view : null;
    }

    private static void updateGridChecks(Context context, PreviewSettingItemView grid12, PreviewSettingItemView grid20) {
        int mode = readLauncherMode(context);
        grid12.setCheckedState(mode != 20);
        grid20.setCheckedState(mode == 20);
    }

    static void bindSwitch(final Context context, Resources resources, View root, String idName, final String key, boolean def) {
        SettingsSwitchBindings.bindSwitch(context, resources, root, idName, key, def);
    }

    static void bindSwitchControlOnly(SettingItemSwitch item, View.OnClickListener listener) {
        SettingsSwitchBindings.bindSwitchControlOnly(item, listener);
    }

    static void bindQuickDesktopCardSwitch(final Activity activity,
            Resources resources, View root, String idName, final String cardKey) {
        View view = find(resources, root, idName);
        if (!(view instanceof SettingItemSwitch)) {
            return;
        }
        final SettingItemSwitch item = (SettingItemSwitch) view;
        item.setChecked(QuickDesktopController.isCardEnabled(activity, cardKey));
        bindSwitchControlOnly(item, new View.OnClickListener() {
            public void onClick(View v) {
                boolean enabled = !QuickDesktopController.isCardEnabled(activity, cardKey);
                item.setCheckedAnimated(enabled);
                QuickDesktopController.setCardEnabled(activity, cardKey, enabled);
            }
        });
    }

    private static void confirmTransparentThemeMode(final Activity activity, final boolean transparent) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        if (isTransparentThemeEnabled(activity) == transparent) {
            return;
        }
        if (transparent && !packageInstalled(activity, "com.smartisanos.launcher.theme.trans")) {
            SmartisanToast.show(activity, "透明主题包未安装", Toast.LENGTH_SHORT);
            return;
        }
        Resources resources = getMaintainedResources(activity);
        String title = transparent
                ? getString(resources, "theme_switch_to_transparent_title", "切换为透明主题")
                : getString(resources, "theme_switch_to_material_title", "切换为材质主题");
        String message = transparent
                ? getString(resources, "theme_switch_to_transparent_message",
                        "透明主题将使用桌面壁纸作为背景，并仅保留默认翻页动画。更改此项设置需要重新载入桌面。")
                : getString(resources, "theme_switch_to_material_message",
                        "切换回材质主题将恢复此前使用的桌面主题。更改此项设置需要重新载入桌面。");
        showConfirmDialog(activity,
                title,
                message,
                getString(resources, "cancel", "取消"),
                getString(resources, "grid_switch_action", "切换"),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        applyTransparentThemeSetting(activity, transparent, true);
                    }
                });
    }

    static void toggleTransparentTheme(Activity activity, SettingItemSwitch item) {
        boolean next = !readTransparentModeSetting(activity);
        if (next && !packageInstalled(activity, "com.smartisanos.launcher.theme.trans")) {
            item.setChecked(false);
            SmartisanToast.show(activity, "透明主题包未安装", Toast.LENGTH_SHORT);
            return;
        }
        item.setCheckedAnimated(next);
        applyTransparentThemeSetting(activity, next, true);
    }

    static boolean isTransparentThemeEnabled(Context context) {
        return readTransparentModeSetting(context);
    }

    private static void applyTransparentThemeSetting(Context context) {
        applyTransparentThemeRuntimeFlags(context);
    }

    private static void applyTransparentThemeSetting(Activity activity, boolean transparent, boolean animate) {
        String targetTheme;
        if (transparent) {
            if (!packageInstalled(activity, "com.smartisanos.launcher.theme.trans")) {
                SmartisanToast.show(activity, "透明主题包未安装", Toast.LENGTH_SHORT);
                return;
            }
            ensureTransparentThemeRegistered(activity);
            forceDefaultPageAnimation(activity);
            String current = currentTheme(activity);
            if (!"smartisan_theme_trans".equals(current)) {
                if (!saveTransparentPreviousTheme(activity, current)) {
                    SmartisanToast.show(activity, "原主题保存失败", Toast.LENGTH_SHORT);
                    return;
                }
            }
            targetTheme = current;
            if (targetTheme == null || targetTheme.length() == 0 || "smartisan_theme_trans".equals(targetTheme)) {
                targetTheme = readTransparentPreviousTheme(activity);
            }
            if (targetTheme == null || targetTheme.length() == 0 || "smartisan_theme_trans".equals(targetTheme)) {
                targetTheme = "smartisan_theme_black";
            }
        } else {
            writeOriginalBoolIntSetting(activity, KEY_TRANSPARENT_WALLPAPER_BLUR, false);
            targetTheme = readTransparentPreviousTheme(activity);
            if (targetTheme == null || targetTheme.length() == 0 || "smartisan_theme_trans".equals(targetTheme)) {
                targetTheme = "smartisan_theme_black";
            }
        }
        if (!writeTransparentModeSetting(activity, transparent)) {
            SmartisanToast.show(activity, "透明主题设置保存失败", Toast.LENGTH_SHORT);
            return;
        }
        if (!transparent) {
            storeThemeSelection(activity, targetTheme);
        }
        if (transparent) {
            ensureTransparentThemeRegistered(activity);
        }
        SmartisanToast.showCrossApp(activity, transparent ? "正在应用透明主题" : "正在恢复桌面主题", Toast.LENGTH_SHORT);
        if (animate) {
            if (!com.smartisanos.launcher.reload.LauncherColdReloadCoordinator
                    .beginThemeReload(activity, transparent)) {
                SmartisanToast.show(activity, "无法启动桌面重载", Toast.LENGTH_SHORT);
            }
        } else {
            applyTransparentThemeRuntimeFlags(activity, transparent);
            reloadOriginalSettings(activity);
            rebuildLauncherLayoutForIconSize();
            applyIconChange(activity);
        }
    }

    private static void applyTransparentThemeRuntimeFlags(Context context) {
        applyTransparentThemeRuntimeFlags(context, isTransparentThemeEnabled(context));
    }

    private static void applyTransparentThemeRuntimeFlags(Context context, boolean transparent) {
        boolean blur = transparent && readSystemBool(context, KEY_TRANSPARENT_WALLPAPER_BLUR, false);
        if (transparent) {
            ensureTransparentThemeRegistered(context);
        }
        try {
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            constants.getField("isTransparentTheme").setBoolean(null, transparent);
            constants.getField("isTransWallpaperBlur").setBoolean(null, blur);
        } catch (Throwable ignored) {
        }
        notifyOriginalConfigChanged(KEY_TRANSPARENT_THEME_ENABLED);
        notifyOriginalConfigChanged(KEY_TRANSPARENT_WALLPAPER_BLUR);
        reloadOriginalSettings(context);
    }

    private static void applyTransparentWallpaperBlur(Context context) {
        boolean transparent = isTransparentThemeEnabled(context);
        boolean blur = transparent && readSystemBool(context, KEY_TRANSPARENT_WALLPAPER_BLUR, false);
        try {
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            constants.getField("isTransWallpaperBlur").setBoolean(null, blur);
        } catch (Throwable ignored) {
        }
        notifyOriginalConfigChanged(KEY_TRANSPARENT_WALLPAPER_BLUR);
        refreshLauncherWallpaperSurface();
    }

    private static String describeTheme(Object theme) {
        if (theme == null) {
            return "null";
        }
        try {
            Class<?> cls = theme.getClass();
            Object id = cls.getField("mId").get(theme);
            Object pkg = cls.getField("mPackage").get(theme);
            Object res = cls.getField("mResources").get(theme);
            return String.valueOf(id) + "/" + String.valueOf(pkg) + "/res=" + (res != null);
        } catch (Throwable ignored) {
            return String.valueOf(theme);
        }
    }

    private static boolean saveTransparentPreviousTheme(Context context, String theme) {
        if (theme == null || theme.length() == 0 || "smartisan_theme_trans".equals(theme)) {
            return true;
        }
        boolean committed = false;
        try {
            committed = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putString(PREF_TRANSPARENT_PREVIOUS_THEME, theme)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            Settings.Global.putString(context.getContentResolver(), PREF_TRANSPARENT_PREVIOUS_THEME, theme);
        } catch (Throwable ignored) {
        }
        try {
            Settings.System.putString(context.getContentResolver(), PREF_TRANSPARENT_PREVIOUS_THEME, theme);
        } catch (Throwable ignored) {
        }
        return committed;
    }

    private static void ensureTransparentThemeRegistered(Context context) {
        if (!packageInstalled(context, "com.smartisanos.launcher.theme.trans")) {
            return;
        }
        try {
            Class<?> themeClass = Class.forName("com.smartisanos.launcher.theme.v");
            Object theme = themeClass.getConstructor(String.class).newInstance("smartisan_theme_trans");
            themeClass.getField("mPackage").set(theme, "com.smartisanos.launcher.theme.trans");
            themeClass.getField("mName").set(theme, "透明");
            themeClass.getField("mResources").set(theme,
                    context.getPackageManager().getResourcesForApplication("com.smartisanos.launcher.theme.trans"));

            Class<?> manager = Class.forName("com.smartisanos.launcher.theme.X");
            java.lang.reflect.Field themeMapField = manager.getDeclaredField("gu");
            themeMapField.setAccessible(true);
            Object themeMapValue = themeMapField.get(null);
            if (themeMapValue instanceof Map) {
                ((Map) themeMapValue).put("smartisan_theme_trans", theme);
            }
            java.lang.reflect.Field themeListField = manager.getDeclaredField("fu");
            themeListField.setAccessible(true);
            Object themeListValue = themeListField.get(null);
            if (themeListValue instanceof List && !((List) themeListValue).contains("smartisan_theme_trans")) {
                ((List) themeListValue).add("smartisan_theme_trans");
            }
            try {
                java.lang.reflect.Field packageMapField = manager.getDeclaredField("hu");
                packageMapField.setAccessible(true);
                Object packageMapValue = packageMapField.get(null);
                if (packageMapValue instanceof Map) {
                    ((Map) packageMapValue).put("com.smartisanos.launcher.theme.trans", "smartisan_theme_trans");
                }
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    private static String readTransparentPreviousTheme(Context context) {
        try {
            String value = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .getString(PREF_TRANSPARENT_PREVIOUS_THEME, "");
            if (value != null && value.length() > 0 && !"smartisan_theme_trans".equals(value)) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        try {
            String value = context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                    .getString(PREF_TRANSPARENT_PREVIOUS_THEME, "");
            if (value != null && value.length() > 0 && !"smartisan_theme_trans".equals(value)) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        try {
            String value = Settings.Global.getString(context.getContentResolver(), PREF_TRANSPARENT_PREVIOUS_THEME);
            if (value != null && value.length() > 0 && !"smartisan_theme_trans".equals(value)) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        try {
            String value = Settings.System.getString(context.getContentResolver(), PREF_TRANSPARENT_PREVIOUS_THEME);
            if (value != null && value.length() > 0 && !"smartisan_theme_trans".equals(value)) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        try {
            return context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .getString(PREF_TRANSPARENT_PREVIOUS_THEME, "smartisan_theme_black");
        } catch (Throwable ignored) {
            return "smartisan_theme_black";
        }
    }

    static void toggleBoundSwitch(Context context, SettingItemSwitch item, String key) {
        boolean oldDynamicIconEnabled = LauncherSettingBridge.dynamicWeatherCalendarEnabled(context);
        boolean next = !item.isChecked();
        if (KEY_DYNAMIC_WEATHER_CALENDAR.equals(key)) {
            if (next && Build.VERSION.SDK_INT >= 23
                    && !WeatherBridge.hasLocationPermissionForSettings(context)) {
                if (!(context instanceof Activity)) {
                    Log.w(LOG_TAG, "DYNAMIC_ICON_PERMISSION_REQUEST_UNAVAILABLE no Activity host");
                    SmartisanToast.show(context, "无法打开定位授权页面", Toast.LENGTH_SHORT);
                    return;
                }
                requestDynamicWeatherLocationPermission((Activity) context, item);
                return;
            }
            applyDynamicWeatherCalendarSetting(context, item, oldDynamicIconEnabled, next);
            return;
        }
        item.setCheckedAnimated(next);
        writeBoolSetting(context, key, next);
        if (com.smartisanos.launcher.gesture.LauncherHomeCompat.ICON_ANIMATION_SETTING.equals(key)) {
            com.smartisanos.launcher.gesture.LauncherHomeCompat.onIconAnimationSettingChanged(context);
            return;
        }
        if ("launcher_hide_navigation_bar".equals(key) && context instanceof Activity) {
            applyLauncherNavigationBarSetting((Activity) context);
        }
        applyLauncherSettingChange(context, key);
        if (KEY_DOCK_SLIDE_REVERSE_ENABLED.equals(key)) {
            applyDockSlideDirectionPreference(context);
        }
        if ("launcher_unlock_animation_enabled".equals(key)) {
            applyUnlockAnimationEnabled(next);
        }
        if ("launcher_hide_badge".equals(key)) {
            applyBadgeVisibility(context, next, true);
        }
    }

    private static boolean hasUsageStatsAccess(Context context) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            return false;
        }
        try {
            Object service = context.getSystemService(Context.APP_OPS_SERVICE);
            if (!(service instanceof AppOpsManager)) {
                return false;
            }
            int mode = ((AppOpsManager) service).checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.getPackageName());
            return mode == AppOpsManager.MODE_ALLOWED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void showUsageStatsAccessDialog(final Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final Resources resources;
        try {
            resources = createSettingsContext(activity).getResources();
        } catch (Throwable ignored) {
            return;
        }
        showConfirmDialog(activity,
                getString(resources, "search_usage_access_title", "Usage Access"),
                getString(resources, "search_usage_access_message",
                        "Allow usage access to sort the five common apps by actual usage. "
                                + "Search remains available if you do not allow it."),
                getString(resources, "cancel", "Cancel"),
                getString(resources, "search_usage_access_action", "Go to Settings"),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        try {
                            activity.startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
                        } catch (Throwable error) {
                            SmartisanToast.show(activity, getString(resources,
                                    "search_usage_access_failed", "Unable to open Usage Access settings"),
                                    Toast.LENGTH_SHORT);
                        }
                    }
                });
    }

    static void bindSearchCommonAppsSwitch(final Activity activity,
            Resources resources, View root) {
        View view = find(resources, root, "item_id_search_common_apps_enabled");
        if (!(view instanceof SettingItemSwitch)) {
            return;
        }
        final SettingItemSwitch item = (SettingItemSwitch) view;
        sSearchCommonAppsSwitch = new WeakReference<SettingItemSwitch>(item);
        boolean enabled = readSystemBool(activity, KEY_SEARCH_COMMON_APPS_ENABLED, false);
        if (enabled && !hasUsageStatsAccess(activity)) {
            enabled = false;
            writeBoolSetting(activity, KEY_SEARCH_COMMON_APPS_ENABLED, false);
        }
        item.setChecked(enabled);
        bindSwitchControlOnly(item, new View.OnClickListener() {
            public void onClick(View v) {
                toggleSearchCommonAppsSwitch(activity, item);
            }
        });
    }

    private static void toggleSearchCommonAppsSwitch(final Activity activity,
            final SettingItemSwitch item) {
        boolean next = !item.isChecked();
        if (!next) {
            item.setCheckedAnimated(false);
            writeBoolSetting(activity, KEY_SEARCH_COMMON_APPS_ENABLED, false);
            applyLauncherSettingChange(activity, KEY_SEARCH_COMMON_APPS_ENABLED);
            return;
        }
        if (hasUsageStatsAccess(activity)) {
            item.setCheckedAnimated(true);
            writeBoolSetting(activity, KEY_SEARCH_COMMON_APPS_ENABLED, true);
            applyLauncherSettingChange(activity, KEY_SEARCH_COMMON_APPS_ENABLED);
            return;
        }
        // Never show the switch as enabled before the system grants Usage Access.
        item.setChecked(false);
        writeBoolSetting(activity, KEY_SEARCH_COMMON_APPS_ENABLED, false);
        requestSearchUsageAccess(activity);
    }

    private static void requestSearchUsageAccess(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final Resources resources = getMaintainedResources(activity);
        showConfirmDialog(activity,
                getString(resources, "search_usage_access_title", "使用情况访问"),
                getString(resources, "search_usage_access_message",
                        "允许锤子桌面访问应用使用情况后，可按实际使用频率排列 5 个常用应用。"),
                getString(resources, "cancel", "取消"),
                getString(resources, "search_usage_access_action", "前往设置"),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        activity.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                                .edit().putBoolean(PREF_SEARCH_USAGE_ACCESS_PENDING, true).apply();
                        try {
                            activity.startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
                        } catch (Throwable error) {
                            activity.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                                    .edit().remove(PREF_SEARCH_USAGE_ACCESS_PENDING).apply();
                            SmartisanToast.show(activity, getString(resources,
                                    "search_usage_access_failed", "无法打开使用情况访问设置"),
                                    Toast.LENGTH_SHORT);
                        }
                    }
                });
    }

    static void migrateSearchGestureSetting(Context context) {
        if (context == null || hasBoolSetting(context, KEY_SWIPE_UP_SEARCH_ENABLED)) {
            return;
        }
        boolean enabled = readSystemBool(context, KEY_LEGACY_SEARCH_PAGE_ENABLED, true);
        writeBoolSetting(context, KEY_SWIPE_UP_SEARCH_ENABLED, enabled);
        Log.i(LOG_TAG, "SWIPE_UP_SEARCH_SETTING_MIGRATED oldKey="
                + KEY_LEGACY_SEARCH_PAGE_ENABLED + " value=" + enabled);
    }

    private static boolean hasBoolSetting(Context context, String key) {
        try {
            if (context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE).contains(key)
                    || context.getSharedPreferences("com.smartisanos.launcher_prefs",
                    Context.MODE_PRIVATE).contains(key)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            if (Settings.System.getString(context.getContentResolver(), key) != null
                    || Settings.Global.getString(context.getContentResolver(), key) != null) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** Preserve the settings state; the loading Dialog owns its full-screen dim root. */
    public static void onOriginalThemeLoadingUiPrepared(final Context context, Dialog dialog,
            String message) {
        if (!(context instanceof Activity) || dialog == null || !isThemeChangingMessage(context, message)) {
            return;
        }
        final Activity activity = (Activity) context;
        final Window window = activity.getWindow();
        final View decor = window == null ? null : window.getDecorView();
        if (window == null || decor == null) {
            return;
        }
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (sThemeLoadingSystemBars != null && sThemeLoadingSystemBars.activity != activity) {
                restoreThemeLoadingSystemBarsLocked(false);
            }
            // Launcher colors belong to the live application text, not a pre-switch snapshot.
            // Independent settings windows retain their own saved system-bar state.
            if (!isLauncherActivity(activity) && sThemeLoadingSystemBars == null) {
                sThemeLoadingSystemBars = new ThemeLoadingSystemBarsState(activity, window,
                        window.getStatusBarColor(), window.getNavigationBarColor(),
                        decor.getSystemUiVisibility(), sPendingThemeLoadingThemeId);
            }
        }
        if (LauncherSettingBridge.readBool(context, "launcher_hide_navigation_bar", false)) {
            applyNavigationBarToWindow(context, window);
            applyNavigationBarToWindow(context, dialog.getWindow());
        }
    }

    /** Reapply the user's navigation preference after the original loading dialog is shown. */
    public static void onOriginalThemeLoadingUiShown(Dialog dialog) {
        if (dialog == null) return;
        Context context = dialog.getContext();
        if (!LauncherSettingBridge.readBool(context, "launcher_hide_navigation_bar", false)) return;
        applyNavigationBarToWindow(context, dialog.getWindow());
        if (context instanceof Activity) {
            applyNavigationBarToWindow(context, ((Activity) context).getWindow());
        }
    }

    public static void onOriginalThemeLoadingUiDismissed() {
        synchronized (MaintainedLauncherSettingsHost.class) {
            restoreThemeLoadingSystemBarsLocked(true);
        }
    }

    private static void markThemeSettingsExitRequested(Activity activity) {
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (sThemeLoadingSystemBars != null && sThemeLoadingSystemBars.activity == activity) {
                sThemeLoadingSystemBars.exitRequested = true;
            }
        }
    }

    public static boolean isThemeChangingMessage(Context context, String message) {
        if (message == null || context == null) return false;
        try {
            int id = context.getResources().getIdentifier("theme_changing", "string",
                    context.getPackageName());
            return id != 0 && message.equals(context.getString(id));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void restoreThemeLoadingSystemBarsLocked(boolean restoreIfStillVisible) {
        ThemeLoadingSystemBarsState state = sThemeLoadingSystemBars;
        sThemeLoadingSystemBars = null;
        if (state == null || state.exitRequested || state.activity == null || state.activity.isFinishing()
                || (Build.VERSION.SDK_INT >= 17 && state.activity.isDestroyed()) || !restoreIfStillVisible) {
            return;
        }
        if (isLauncherActivity(state.activity)) return;
        Window window = state.window;
        View decor = window == null ? null : window.getDecorView();
        if (window == null || decor == null) return;
        if (Build.VERSION.SDK_INT >= 21) {
            window.setStatusBarColor(state.statusBarColor);
            window.setNavigationBarColor(state.navigationBarColor);
        }
        decor.setSystemUiVisibility(state.systemUiVisibility);
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int appearance = 0;
                if ((state.systemUiVisibility & View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR) != 0) {
                    appearance |= WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                }
                if (Build.VERSION.SDK_INT >= 26 && (state.systemUiVisibility
                        & View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR) != 0) {
                    appearance |= WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                }
                controller.setSystemBarsAppearance(appearance,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        }
    }

    private static final class ThemeLoadingSystemBarsState {
        final Activity activity;
        final Window window;
        final int statusBarColor;
        final int navigationBarColor;
        final int systemUiVisibility;
        final String themeId;
        boolean exitRequested;

        ThemeLoadingSystemBarsState(Activity activity, Window window, int statusBarColor,
                int navigationBarColor, int systemUiVisibility, String themeId) {
            this.activity = activity;
            this.window = window;
            this.statusBarColor = statusBarColor;
            this.navigationBarColor = navigationBarColor;
            this.systemUiVisibility = systemUiVisibility;
            this.themeId = themeId;
        }
    }

    private static void applyDynamicWeatherCalendarSetting(Context context,
            SettingItemSwitch item, boolean oldEnabled, boolean enabled) {
        Log.i(LOG_TAG, "DYNAMIC_ICON_ENABLE_REQUEST old=" + oldEnabled + " new=" + enabled);
        if (!persistDynamicWeatherCalendarSetting(context, enabled)) {
            Log.w(LOG_TAG, "DYNAMIC_ICON_CONFIG_COMMIT_FAILED requested=" + enabled);
            SmartisanToast.show(context, "动态天气和日历设置保存失败", Toast.LENGTH_SHORT);
            return;
        }
        boolean reread = LauncherSettingBridge.dynamicWeatherCalendarEnabled(context);
        Log.i(LOG_TAG, "DYNAMIC_ICON_CONFIG_COMMITTED requested=" + enabled
                + " reread=" + reread);
        if (reread != enabled) {
            Log.w(LOG_TAG, "DYNAMIC_ICON_CONFIG_REREAD_MISMATCH requested=" + enabled
                    + " reread=" + reread);
            SmartisanToast.show(context, "动态天气和日历设置保存失败", Toast.LENGTH_SHORT);
            return;
        }
        if (item != null) {
            item.setCheckedAnimated(enabled);
        }
        SmartisanToast.showCrossApp(context, enabled
                ? "已启用动态天气和日历"
                : "已关闭动态图标，正在恢复普通图标",
                Toast.LENGTH_SHORT);
        Log.i(LOG_TAG, "DYNAMIC_ICON_RELOAD_REQUESTED reason=ACTIVE_ICON_SETTINGS_CHANGE"
                + " old=" + oldEnabled + " new=" + enabled);
        if (!LauncherColdReloadCoordinator.beginActiveIconReload(context, oldEnabled, enabled)) {
            SmartisanToast.show(context, "桌面重新载入未启动，请重试", Toast.LENGTH_SHORT);
        }
    }

    private static boolean persistDynamicWeatherCalendarSetting(Context context, boolean enabled) {
        if (context == null) {
            return false;
        }
        int value = enabled ? 1 : 0;
        try {
            Settings.System.putInt(context.getContentResolver(),
                    KEY_DYNAMIC_WEATHER_CALENDAR, value);
            Settings.System.putString(context.getContentResolver(),
                    KEY_DYNAMIC_WEATHER_CALENDAR, Boolean.toString(enabled));
        } catch (Throwable ignored) {
        }
        try {
            Settings.Global.putInt(context.getContentResolver(),
                    KEY_DYNAMIC_WEATHER_CALENDAR, value);
            Settings.Global.putString(context.getContentResolver(),
                    KEY_DYNAMIC_WEATHER_CALENDAR, Boolean.toString(enabled));
        } catch (Throwable ignored) {
        }
        boolean committed;
        try {
            committed = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_DYNAMIC_WEATHER_CALENDAR, enabled)
                    .putInt(KEY_DYNAMIC_WEATHER_CALENDAR + "_int", value)
                    .commit();
        } catch (Throwable ignored) {
            return false;
        }
        if (!committed) {
            return false;
        }
        try {
            context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_DYNAMIC_WEATHER_CALENDAR, enabled)
                    .putInt(KEY_DYNAMIC_WEATHER_CALENDAR + "_int", value)
                    .commit();
        } catch (Throwable ignored) {
        }
        return LauncherSettingBridge.dynamicWeatherCalendarEnabled(context) == enabled;
    }

    private static void requestDynamicWeatherLocationPermission(final Activity activity,
            SettingItemSwitch item) {
        if (activity == null || item == null) {
            return;
        }
        if (sDynamicWeatherLocationPermissionPending) {
            Log.i(LOG_TAG, "DYNAMIC_ICON_PERMISSION_REQUEST_IGNORED pending=true");
            return;
        }
        boolean prompted = activity.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                .getBoolean(PREF_DYNAMIC_WEATHER_LOCATION_REQUESTED, false);
        if (prompted && !activity.shouldShowRequestPermissionRationale(
                Manifest.permission.ACCESS_COARSE_LOCATION)) {
            Log.i(LOG_TAG, "DYNAMIC_ICON_PERMISSION_PERMANENTLY_DENIED");
            showDynamicWeatherPermissionSettingsDialog(activity);
            return;
        }
        sDynamicWeatherLocationPermissionPending = true;
        sDynamicWeatherLocationPermissionItem = new WeakReference<SettingItemSwitch>(item);
        activity.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE).edit()
                .putBoolean(PREF_DYNAMIC_WEATHER_LOCATION_REQUESTED, true).commit();
        Log.i(LOG_TAG, "DYNAMIC_ICON_PERMISSION_REQUESTED permission=ACCESS_COARSE_LOCATION");
        try {
            onSettingsExternalLaunch(activity);
            activity.requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQUEST_DYNAMIC_WEATHER_LOCATION);
        } catch (Throwable error) {
            clearDynamicWeatherLocationPermissionRequest();
            Log.w(LOG_TAG, "DYNAMIC_ICON_PERMISSION_REQUEST_FAILED", error);
            SmartisanToast.show(activity, "无法请求定位权限", Toast.LENGTH_SHORT);
        }
    }

    public static void onRequestPermissionsResult(Activity activity, int requestCode,
            String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_SEARCH_CONTACTS_PERMISSION) {
            boolean granted = activity != null && activity.checkSelfPermission(
                    Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED;
            SettingItemSwitch item = sSearchContactsSwitch == null ? null : sSearchContactsSwitch.get();
            sSearchContactsSwitch = null;
            if (activity != null) writeBoolSetting(activity, KEY_SEARCH_CONTACTS_ENABLED, granted);
            if (item != null) item.setChecked(granted);
            if (activity != null) {
                if (granted) com.smartisanos.launcher.quicksearch.ContactSearchRepository.get(activity).enable();
                else com.smartisanos.launcher.quicksearch.ContactSearchRepository.get(activity).disable();
            }
            Log.i(LOG_TAG, "SEARCH_CONTACTS_PERMISSION_RESULT granted=" + granted);
            return;
        }
        if (requestCode == REQUEST_BACKUP_STORAGE_PERMISSION) {
            int pendingPicker = sPendingStoragePicker;
            sPendingStoragePicker = STORAGE_PICKER_NONE;
            boolean granted = hasLegacyStoragePermission(activity);
            Log.i(LOG_TAG, "BACKUP_STORAGE_PERMISSION_RESULT granted=" + granted
                    + " pendingPicker=" + pendingPicker);
            if (!granted) {
                if (activity != null) {
                    Resources resources = getMaintainedResources(activity);
                    showInfoDialog(activity,
                            getString(resources, "desktop_backup_title", "桌面备份与恢复"),
                            getString(resources, "backup_storage_permission_required",
                                    "需要存储空间权限才能打开系统文件管理器。"));
                }
                return;
            }
            if (activity == null) return;
            if (pendingPicker == STORAGE_PICKER_BACKUP_TREE) {
                launchBackupTreePicker(activity);
            } else if (pendingPicker == STORAGE_PICKER_RESTORE_DOCUMENT) {
                launchRestoreDocumentPicker(activity);
            }
            return;
        }
        if (requestCode != REQUEST_DYNAMIC_WEATHER_LOCATION) {
            return;
        }
        SettingItemSwitch item = sDynamicWeatherLocationPermissionItem == null ? null
                : sDynamicWeatherLocationPermissionItem.get();
        clearDynamicWeatherLocationPermissionRequest();
        boolean granted = activity != null
                && WeatherBridge.hasLocationPermissionForSettings(activity);
        Log.i(LOG_TAG, "DYNAMIC_ICON_PERMISSION_RESULT granted=" + granted);
        if (!granted) {
            if (item != null) {
                item.setChecked(false);
            }
            if (activity != null) {
                SmartisanToast.show(activity, "未授予定位权限，未启用动态天气和日历",
                        Toast.LENGTH_SHORT);
            }
            if (activity != null && !activity.shouldShowRequestPermissionRationale(
                    Manifest.permission.ACCESS_COARSE_LOCATION)) {
                Log.i(LOG_TAG, "DYNAMIC_ICON_PERMISSION_PERMANENTLY_DENIED");
                showDynamicWeatherPermissionSettingsDialog(activity);
            }
            return;
        }
        if (activity != null) {
            boolean oldEnabled = LauncherSettingBridge.dynamicWeatherCalendarEnabled(activity);
            applyDynamicWeatherCalendarSetting(activity, item, oldEnabled, true);
        }
    }

    private static void clearDynamicWeatherLocationPermissionRequest() {
        sDynamicWeatherLocationPermissionPending = false;
        sDynamicWeatherLocationPermissionItem = null;
    }

    private static void showDynamicWeatherPermissionSettingsDialog(final Activity activity) {
        showConfirmDialog(activity, "需要定位权限", "动态天气需要使用粗略位置来获取当前城市天气。"
                        + "请在系统设置中允许定位权限后再开启。",
                "取消", "去设置", new View.OnClickListener() {
                    public void onClick(View v) {
                        try {
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            intent.setData(Uri.parse("package:" + activity.getPackageName()));
                            activity.startActivity(intent);
                        } catch (Throwable error) {
                            SmartisanToast.show(activity, "无法打开应用设置", Toast.LENGTH_SHORT);
                        }
                    }
                });
    }

    static void writeBoolSetting(Context context, String key, boolean value) {
        int intValue = value ? 1 : 0;
        try {
            Settings.System.putInt(context.getContentResolver(), key, intValue);
            Settings.System.putString(context.getContentResolver(), key, Boolean.toString(value));
        } catch (Throwable ignored) {
        }
        try {
            Settings.Global.putInt(context.getContentResolver(), key, intValue);
            Settings.Global.putString(context.getContentResolver(), key, Boolean.toString(value));
        } catch (Throwable ignored) {
        }
        context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                .edit()
                .putBoolean(key, value)
                .putInt(key + "_int", intValue)
                .commit();
        try {
            context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(key, value)
                    .putInt(key + "_int", intValue)
                    .commit();
        } catch (Throwable ignored) {
        }
    }

    private static void writeOriginalBoolIntSetting(Context context, String key, boolean value) {
        int intValue = value ? 1 : 0;
        try {
            Settings.Global.putInt(context.getContentResolver(), key, intValue);
        } catch (Throwable ignored) {
        }
        try {
            if (Build.VERSION.SDK_INT < 23 || Settings.System.canWrite(context)) {
                Settings.System.putInt(context.getContentResolver(), key, intValue);
            }
        } catch (Throwable ignored) {
        }
        try {
            context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(key, value)
                    .putInt(key + "_int", intValue)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(key, value)
                    .putInt(key + "_int", intValue)
                    .commit();
        } catch (Throwable ignored) {
        }
    }

    private static boolean writeTransparentModeSetting(Context context, boolean enabled) {
        int value = enabled ? 1 : 0;
        boolean committed = false;
        try {
            Settings.Global.putInt(context.getContentResolver(), KEY_TRANSPARENT_THEME_ENABLED, value);
        } catch (Throwable ignored) {
        }
        try {
            if (Build.VERSION.SDK_INT < 23 || Settings.System.canWrite(context)) {
                Settings.System.putInt(context.getContentResolver(), KEY_TRANSPARENT_THEME_ENABLED, value);
            }
        } catch (Throwable ignored) {
        }
        try {
            committed = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_TRANSPARENT_THEME_ENABLED, enabled)
                    .putInt(KEY_TRANSPARENT_THEME_ENABLED, value)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_TRANSPARENT_THEME_ENABLED, enabled)
                    .putInt(KEY_TRANSPARENT_THEME_ENABLED, value)
                    .commit();
        } catch (Throwable ignored) {
        }
        return committed;
    }

    private static boolean readTransparentModeSetting(Context context) {
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences prefs = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE);
            if (prefs.contains(KEY_TRANSPARENT_THEME_ENABLED)) {
                try {
                    return prefs.getInt(KEY_TRANSPARENT_THEME_ENABLED, 0) == 1;
                } catch (Throwable ignored) {
                    return prefs.getBoolean(KEY_TRANSPARENT_THEME_ENABLED, false);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            SharedPreferences prefs = context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE);
            if (prefs.contains(KEY_TRANSPARENT_THEME_ENABLED)) {
                try {
                    return prefs.getInt(KEY_TRANSPARENT_THEME_ENABLED, 0) == 1;
                } catch (Throwable ignored) {
                    return prefs.getBoolean(KEY_TRANSPARENT_THEME_ENABLED, false);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            return Settings.Global.getInt(context.getContentResolver(), KEY_TRANSPARENT_THEME_ENABLED, 0) == 1;
        } catch (Throwable ignored) {
        }
        try {
            return Settings.System.getInt(context.getContentResolver(), KEY_TRANSPARENT_THEME_ENABLED, 0) == 1;
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void applyLauncherSettingChange(Context context, String key) {
        try {
            Intent intent = new Intent("com.smartisanos.launcher.setting_changed");
            intent.putExtra("key", key);
            context.sendBroadcast(intent);
        } catch (Throwable ignored) {
        }
        notifyOriginalConfigChanged(key);
        reloadOriginalSettings(context);
        if ("launcher_hide_lable".equals(key)) {
            applyShowAppName(!readSystemBool(context, key, false));
        }
    }

    private static void applyBadgeVisibility(Context context, boolean hidden, boolean refresh) {
        setBadgeRuntimeVisibility(context, hidden);
        refreshBadgeSceneNodes(context);
        if (refresh) {
            postDatabaseRefreshEvent();
            requestLauncherFrameFromContext(context);
            applyIconChange(context);
        }
    }

    private static void setBadgeRuntimeVisibility(Context context, boolean hidden) {
        try {
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            constants.getField("SHOW_MESSAGE_FLAG").setBoolean(null, !hidden);
            logOperation(context, "BADGE_VISIBILITY", "hidden=" + hidden + ", runtime=true");
        } catch (Throwable t) {
            logOperation(context, "BADGE_VISIBILITY", "runtime_failed " + shortError(t));
        }
    }

    private static void refreshBadgeSceneNodes(Context context) {
        try {
            Object mainView = Class.forName("com.smartisanos.launcher.view.Eb")
                    .getMethod("getInstance").invoke(null);
            if (mainView != null) {
                mainView.getClass().getMethod("ii").invoke(mainView);
            }
        } catch (Throwable t) {
            logOperation(context, "BADGE_VISIBILITY", "scene_refresh_failed " + shortError(t));
        }
    }

    private static void requestLauncherFrameFromContext(Context context) {
        if (context instanceof Activity) {
            requestLauncherFrame((Activity) context);
        }
    }

    public static List<ResolveInfo> queryLauncherActivitiesWithProfiles(
            PackageManager packageManager, Intent intent, int flags) {
        List<ResolveInfo> result = new ArrayList<ResolveInfo>();
        if (packageManager != null) {
            try {
                List<ResolveInfo> base = packageManager.queryIntentActivities(intent, flags);
                if (base != null) {
                    result.addAll(base);
                }
            } catch (Throwable ignored) {
            }
        }

        Context context = currentApplicationContext();
        if (context == null || Build.VERSION.SDK_INT < 21) {
            return result;
        }
        boolean includeProfileApps = hasEnabledProfileApps(context);
        if (includeProfileApps) {
            scheduleDoppelgangerBootstrap(context);
        }

        try {
            LauncherApps launcherApps = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (launcherApps == null) {
                return result;
            }
            Map<String, Boolean> seen = new HashMap<String, Boolean>();
            for (ResolveInfo info : result) {
                String key = resolveInfoKey(info);
                if (key != null) {
                    seen.put(key, Boolean.TRUE);
                }
            }

            List<UserHandle> profiles = launcherApps.getProfiles();
            if (profiles == null || profiles.size() == 0) {
                profiles = new ArrayList<UserHandle>();
                profiles.add(Process.myUserHandle());
            }
            UserHandle current = Process.myUserHandle();
            String packageFilter = intent == null ? null : intent.getPackage();
            for (UserHandle profile : profiles) {
                if (profile == null) {
                    continue;
                }
                // HyperOS may return a non-empty but incomplete PackageManager
                // result. Always merge the current user's LauncherApps list;
                // only secondary profiles remain controlled by the profile-app switch.
                if (!profile.equals(current) && !includeProfileApps) {
                    continue;
                }
                List<LauncherActivityInfo> activities = launcherApps.getActivityList(packageFilter, profile);
                if (activities == null) {
                    continue;
                }
                for (LauncherActivityInfo activityInfo : activities) {
                    ComponentName component = activityInfo == null ? null : activityInfo.getComponentName();
                    if (component == null) {
                        continue;
                    }
                    ProfileAppEntry profileEntry = new ProfileAppEntry(
                            component.getPackageName(), component, profile,
                            userIdentifier(profile), profileSerial(context, profile), null);
                    if (!isProfileAppEnabled(context, profileEntry)) {
                        continue;
                    }
                    ResolveInfo clone = resolveInfoFromLauncherActivity(packageManager, activityInfo, flags);
                    String key = resolveInfoKey(clone);
                    if (clone != null && key != null && !seen.containsKey(key)) {
                        result.add(clone);
                        seen.put(key, Boolean.TRUE);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    public static int userIdForResolveInfo(ResolveInfo info) {
        try {
            if (info != null && info.activityInfo != null
                    && info.activityInfo.applicationInfo != null) {
                return userIdFromUid(info.activityInfo.applicationInfo.uid);
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static final String EXTRA_ZTE_SKIP_DOUBLE_APP_CHOOSER = "not_show_double_choose_dialog";
    private static volatile Boolean sIsZteMyOsDoubleAppDevice;

    private static boolean isZteMyOsDoubleAppDevice(Context context) {
        Boolean cached = sIsZteMyOsDoubleAppDevice;
        if (cached != null) return cached.booleanValue();
        boolean detected = false;
        if (context != null) {
            try {
                context.getPackageManager().getPackageInfo("com.zte.cn.doubleapp", 0);
                detected = true;
            } catch (Throwable ignored) {
            }
        }
        sIsZteMyOsDoubleAppDevice = Boolean.valueOf(detected);
        return detected;
    }

    private static boolean tryZteMyOsDirectLaunch(Context context, Intent originalIntent,
            ComponentName component, String targetPackage, UserHandle targetUser,
            android.os.Bundle options, int userId) {
        if (component == null || !isZteMyOsDoubleAppDevice(context)) return false;
        Intent zteIntent = new Intent(Intent.ACTION_MAIN);
        zteIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        zteIntent.setComponent(component);
        zteIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        zteIntent.setSourceBounds(originalIntent.getSourceBounds());
        zteIntent.putExtra(EXTRA_ZTE_SKIP_DOUBLE_APP_CHOOSER, true);
        if (userId <= 0) {
            try {
                context.startActivity(zteIntent, options);
                Log.i("LauncherAppLaunch", "zte_direct_ok pkg=" + targetPackage + " user=" + userId);
                return true;
            } catch (Throwable error) {
                Log.w("LauncherAppLaunch", "zte_direct_failed pkg=" + targetPackage + " user=" + userId, error);
                return false;
            }
        }
        if (targetUser == null) return false;
        try {
            Method method = Context.class.getMethod("startActivityAsUser",
                    Intent.class, android.os.Bundle.class, UserHandle.class);
            method.setAccessible(true);
            method.invoke(context, zteIntent, options, targetUser);
            Log.i("LauncherAppLaunch", "zte_as_user_ok pkg=" + targetPackage + " user=" + userId);
            return true;
        } catch (Throwable error) {
            Log.w("LauncherAppLaunch", "zte_as_user_failed pkg=" + targetPackage + " user=" + userId, error);
            return false;
        }
    }

    private static boolean prefersActivityLaunch(String vendor) {
        return "Meizu".equalsIgnoreCase(vendor) || "Xiaomi".equalsIgnoreCase(vendor)
                || "Redmi".equalsIgnoreCase(vendor) || "Poco".equalsIgnoreCase(vendor);
    }

    public static void startActivityForUser(Context context, Intent intent, android.os.Bundle options,
                                             int userId) throws Exception {
        if (context == null || intent == null) {
            return;
        }
        ComponentName component = intent.getComponent();
        String targetPackage = component == null ? intent.getPackage() : component.getPackageName();
        boolean isInternalTarget = TextUtils.isEmpty(targetPackage)
                || context.getPackageName().equals(targetPackage);
        if (!isInternalTarget) {
            com.smartisanos.launcher.badge.BadgeBridge.onPackageLaunched(context, targetPackage);
        }
        if (isInternalTarget) {
            context.startActivity(intent, options);
            return;
        }
        LauncherApps launcherApps = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
        UserHandle targetUser = null;
        if (userId <= 0) {
            targetUser = Process.myUserHandle();
        } else {
            if (launcherApps != null) {
                try {
                    List<UserHandle> profiles = launcherApps.getProfiles();
                    if (profiles != null) {
                        for (UserHandle profile : profiles) {
                            if (profile != null && userIdentifier(profile) == userId) {
                                targetUser = profile;
                                break;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if (targetUser == null) {
                targetUser = userHandleForIdentifier(userId);
            }
        }
        boolean isMainLauncherIntent = Intent.ACTION_MAIN.equals(intent.getAction())
                && intent.hasCategory(Intent.CATEGORY_LAUNCHER);
        if (isMainLauncherIntent) {
            if (tryZteMyOsDirectLaunch(context, intent, component, targetPackage,
                    targetUser, options, userId)) {
                LauncherBelowKeyguardCompat.onExternalApplicationLaunched(context);
                return;
            }
            boolean plainEntry = component != null && intent.getData() == null
                    && intent.getType() == null && intent.getSelector() == null;
            boolean useActivityRoute = plainEntry && (prefersActivityLaunch(Build.MANUFACTURER)
                    || prefersActivityLaunch(Build.BRAND));
            if (plainEntry && Process.myUserHandle().equals(targetUser)
                    && (useActivityRoute || Log.isLoggable("LauncherPrimaryRoute", Log.DEBUG))) {
                Intent primary = new Intent(Intent.ACTION_MAIN)
                        .addCategory(Intent.CATEGORY_LAUNCHER)
                        .setComponent(component)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                primary.setSourceBounds(intent.getSourceBounds());
                Log.i("LauncherAppLaunch", "current_user_direct pkg=" + targetPackage + " user=" + userId);
                try {
                    context.startActivity(primary, options);
                } catch (android.content.ActivityNotFoundException | SecurityException error) {
                    Log.w("LauncherAppLaunch", "current_user_direct_failed pkg=" + targetPackage, error);
                    primary = null;
                }
                if (primary != null) {
                    LauncherBelowKeyguardCompat.onExternalApplicationLaunched(context);
                    return;
                }
            }
            // Match maintained's profile call without forwarding the owner's animation options.
            boolean plainProfile = useActivityRoute && userId > 0
                    && !Process.myUserHandle().equals(targetUser);
            ComponentName launched = launchMainActivity(launcherApps, targetUser, component,
                    targetPackage, plainProfile ? null : intent.getSourceBounds(),
                    plainProfile ? null : options, userId);
            if (launched != null) {
                LauncherBelowKeyguardCompat.onExternalApplicationLaunched(context);
                if (userId <= 0 && component != null && !component.equals(launched)) {
                    com.smartisanos.launcher.model.LauncherModelRepository
                            .refreshLauncherComponents(context, targetPackage, 0);
                }
                return;
            }
            if (userId > 0) {
                Log.w("LauncherAppLaunch", "profile_unavailable pkg=" + targetPackage + " user=" + userId);
                throw new android.content.ActivityNotFoundException("Profile launcher entry unavailable");
            }
            Log.i("LauncherAppLaunch", "context_fallback pkg=" + targetPackage + " user=" + userId);
        }
        Intent cleanIntent = new Intent(intent);
        cleanIntent.removeExtra("com.smartisanos.userId");
        cleanIntent.removeExtra("com.smartisanos.doppelganger.had_choose");
        cleanIntent.removeExtra("intent_extra_for_flip_animation");
        cleanIntent.removeExtra("intent_extra_for_search");
        if (userId <= 0) {
            context.startActivity(cleanIntent, options);
            LauncherBelowKeyguardCompat.onExternalApplicationLaunched(context);
            return;
        }
        UserHandle user = targetUser != null ? targetUser : userHandleForIdentifier(userId);
        if (user == null) {
            java.lang.reflect.Constructor<UserHandle> constructor =
                    UserHandle.class.getDeclaredConstructor(Integer.TYPE);
            constructor.setAccessible(true);
            user = constructor.newInstance(Integer.valueOf(userId));
        }
        Method method = Context.class.getMethod("startActivityAsUser",
                Intent.class, android.os.Bundle.class, UserHandle.class);
        method.setAccessible(true);
        method.invoke(context, cleanIntent, options, user);
        LauncherBelowKeyguardCompat.onExternalApplicationLaunched(context);
    }

    private static ComponentName launchMainActivity(LauncherApps apps, UserHandle user,
            ComponentName component, String packageName, android.graphics.Rect bounds,
            android.os.Bundle options, int userId) {
        if (apps == null || user == null) return null;
        if (component != null && startMainActivity(apps, user, component, bounds, options, userId)) {
            return component;
        }
        List<LauncherActivityInfo> activities;
        try {
            activities = apps.getActivityList(packageName, user);
        } catch (RuntimeException error) {
            Log.w("LauncherAppLaunch", "query_failed pkg=" + packageName + " user=" + userId
                    + " error=" + error.getClass().getSimpleName());
            return null;
        }
        if (activities == null || activities.size() != 1 || activities.get(0) == null) return null;
        ComponentName replacement = activities.get(0).getComponentName();
        if (replacement == null || replacement.equals(component)
                || !packageName.equals(replacement.getPackageName())) return null;
        return startMainActivity(apps, user, replacement, bounds, options, userId) ? replacement : null;
    }

    private static boolean startMainActivity(LauncherApps apps, UserHandle user,
            ComponentName component, android.graphics.Rect bounds, android.os.Bundle options, int userId) {
        try {
            apps.startMainActivity(component, user, bounds, options);
        } catch (RuntimeException error) {
            Log.w("LauncherAppLaunch", "launcher_apps_failed pkg=" + component.getPackageName()
                    + " user=" + userId + " error=" + error.getClass().getSimpleName());
            return false;
        }
        Log.i("LauncherAppLaunch", "launcher_apps_requested pkg=" + component.getPackageName()
                + " user=" + userId);
        return true;
    }

    public static void openLauncherPasswordFallback(int requestCode) {
        try {
            Class<?> launcherClass = Class.forName("com.smartisanos.launcher.J");
            final Object launcher = launcherClass.getMethod("getInstance").invoke(null);
            final Context context = (Context) launcherClass.getMethod("getContext").invoke(launcher);
            if (!(context instanceof Activity)) {
                return;
            }
            if (requestCode == 20 || requestCode == 21) {
                Intent intent = new Intent();
                intent.setClassName(context.getPackageName(),
                        "com.smartisanos.launcher.ConfirmPasswordActivity");
                intent.putExtra("FROM_LAUNCHER", true);
                intent.putExtra(EXTRA_PASSWORD_SET_MODE, requestCode == 20);
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                ((Activity) context).startActivityForResult(intent, requestCode);
                ((Activity) context).overridePendingTransition(0, 0);
                return;
            }
            final int callbackRequestCode = requestCode;
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    showLauncherPagePasswordDialog((Activity) context, launcher, callbackRequestCode);
                }
            });
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    public static boolean hasLauncherPagePassword(Context context) {
        if (context == null) {
            return false;
        }
        return !TextUtils.isEmpty(context.getSharedPreferences("launcher_page_lock", Context.MODE_PRIVATE)
                .getString("password_hash", null));
    }

    static void showSettingsPagePasswordEntry(final Activity activity) {
        PrivacySettingsPage.showSettingsPagePasswordEntry(activity);
    }

    public static boolean launchSearchUriTarget(Activity activity, Uri uri) {
        if (activity == null || uri == null
                || !"content".equals(uri.getScheme())
                || !"com.smartisanos.launcher.data.SearchProvider".equals(uri.getAuthority())) {
            return false;
        }
        try {
            List<String> segments = uri.getPathSegments();
            if (segments == null || segments.size() < 2) {
                return false;
            }
            ComponentName component = new ComponentName(segments.get(0), segments.get(1));
            int userId = 0;
            if (segments.size() >= 3) {
                UserHandle profile = resolveLaunchProfile(activity, Long.parseLong(segments.get(2)));
                userId = userIdentifier(profile);
                if (userId <= 0 || Process.myUserHandle().equals(profile)) return false;
            }
            Intent target = new Intent(Intent.ACTION_MAIN);
            target.addCategory(Intent.CATEGORY_LAUNCHER);
            target.setComponent(component);
            target.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            startActivityForUser(activity, target, null, userId);
            return true;
        } catch (Throwable ignored) {
            logOperation(activity, "PROFILE_LAUNCH", "failed uri=" + uri
                    + ", error=" + shortError(ignored));
            return false;
        }
    }

    public static Uri appendProfileSerialToSearchUri(Context context, Uri uri, int userId) {
        if (uri == null || userId <= 0) {
            return uri;
        }
        long serial = context == null ? -1L : com.smartisanos.launcher.profile.DoppelgangerCompat
                .profileSerialForUserId(context, userId);
        return uri.buildUpon().appendPath(String.valueOf(serial)).build();
    }

    private static long profileSerial(Context context, UserHandle user) {
        if (context == null || user == null) {
            return -1L;
        }
        try {
            android.os.UserManager manager =
                    (android.os.UserManager) context.getSystemService(Context.USER_SERVICE);
            if (manager != null) {
                long serial = manager.getSerialNumberForUser(user);
                if (serial >= 0L) {
                    return serial;
                }
            }
        } catch (Throwable ignored) {
        }
        return userIdentifier(user);
    }

    private static UserHandle resolveLaunchProfile(Context context, long serial) {
        android.os.UserManager manager =
                (android.os.UserManager) context.getSystemService(Context.USER_SERVICE);
        return serial < 0L || manager == null ? null : manager.getUserForSerialNumber(serial);
    }

    private static UserHandle userHandleForSerial(Context context, long serial) {
        if (context == null || serial < 0L) {
            return null;
        }
        try {
            android.os.UserManager manager =
                    (android.os.UserManager) context.getSystemService(Context.USER_SERVICE);
            if (manager != null) {
                UserHandle user = manager.getUserForSerialNumber(serial);
                if (user != null) {
                    return user;
                }
            }
        } catch (Throwable ignored) {
        }
        return userHandleForIdentifier((int) serial);
    }

    private static String profileAppPreferenceKey(ProfileAppEntry entry) {
        if (entry == null || entry.componentName == null) {
            return PROFILE_DISABLED_PREFIX + "invalid";
        }
        return PROFILE_DISABLED_PREFIX + entry.profileSerial + "."
                + entry.componentName.flattenToString();
    }

    static boolean isProfileAppEnabled(Context context, ProfileAppEntry entry) {
        try {
            return !context.getSharedPreferences(PROFILE_APPS_PREFS, Context.MODE_PRIVATE)
                    .getBoolean(profileAppPreferenceKey(entry), true);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasEnabledProfileApps(Context context) {
        if (context == null) {
            return false;
        }
        try {
            Map<String, ?> values = context.getSharedPreferences(
                    PROFILE_APPS_PREFS, Context.MODE_PRIVATE).getAll();
            for (Map.Entry<String, ?> value : values.entrySet()) {
                if (value.getKey().startsWith(PROFILE_DISABLED_PREFIX)
                        && value.getValue() instanceof Boolean
                        && !((Boolean) value.getValue()).booleanValue()) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    static void bindBadgeVisibilitySwitch(Activity activity, Resources resources, View root) {
        SettingsSwitchBindings.bindBadgeVisibilitySwitch(activity, resources, root);
    }

    static void bindBadgeSwipeCleanSwitch(Activity activity, Resources resources, View root) {
        SettingsSwitchBindings.bindBadgeSwipeCleanSwitch(activity, resources, root);
    }

    static void requestBadgeNotificationAccess(final Activity activity,
            final String target, final SettingItemSwitch item) {
        if (activity == null || item == null) {
            return;
        }
        boolean access = com.smartisanos.launcher.badge.BadgeBridge
                .hasNotificationAccess(activity);
        if (access) {
            Log.i(LOG_TAG, "BADGE_NOTIFICATION_ACCESS_ALREADY_GRANTED targetSwitch=" + target);
            enableBadgeSettingAfterNotificationAccess(activity, target, item);
            return;
        }
        if (sBadgeNotificationAccessDialogShowing || !BADGE_PENDING_NONE.equals(
                readBadgeNotificationAccessPending(activity))) {
            Log.i(LOG_TAG, "BADGE_PERMISSION_REQUEST_DUPLICATE_SKIPPED targetSwitch=" + target
                    + " pendingTarget=" + readBadgeNotificationAccessPending(activity));
            return;
        }
        sBadgeNotificationAccessDialogShowing = true;
        Log.i(LOG_TAG, "BADGE_NOTIFICATION_ACCESS_DIALOG_SHOWN targetSwitch=" + target
                + " notificationAccess=false oldUiChecked=" + item.isChecked());
        Resources resources = getMaintainedResources(activity);
        String message = BADGE_PENDING_REMINDER.equals(target)
                ? getString(resources, "notification_access_badge_message",
                        "角标提醒需要读取应用通知，请在系统设置中允许“锤子桌面”访问通知。")
                : getString(resources, "notification_access_swipe_message",
                        "紧贴屏幕横扫清除角标需要通知使用权，请在系统设置中允许“锤子桌面”访问通知。");
        showConfirmDialog(activity,
                getString(resources, "notification_access_required_title", "需要通知使用权"),
                message,
                getString(resources, "cancel", "取消"),
                getString(resources, "notification_access_open_settings", "前往设置"),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (!writeBadgeNotificationAccessPending(activity, target)) {
                            SmartisanToast.show(activity, getString(activity,
                                    "notification_access_pending_save_failed", "无法保存授权等待状态"),
                                    Toast.LENGTH_SHORT);
                            return;
                        }
                        Log.i(LOG_TAG, "BADGE_NOTIFICATION_ACCESS_SETTINGS_OPENED targetSwitch="
                                + target + " pendingTarget=" + target);
                        com.smartisanos.launcher.badge.BadgeBridge
                                .openNotificationAccessSettings(activity);
                    }
                }, new Runnable() {
                    public void run() {
                        sBadgeNotificationAccessDialogShowing = false;
                    }
                });
    }

    public static void onSettingsHostResumed(Activity activity) {
        if (activity == null) {
            return;
        }
        checkDefaultHomeReturn(activity);
        if (isDefaultHomePage(settingsPageId(activity.findViewById(android.R.id.content)))) {
            showDefaultHomeCheck(activity);
            activity.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE).edit()
                    .remove(PREF_DEFAULT_HOME_RETURN_PAGE).apply();
        }
        if (ownsSettingsSession(activity)) {
            SettingsSession session = sSettingsSessions.get(activity);
            if (session == null) {
                session = new SettingsSession();
                sSettingsSessions.put(activity, session);
            }
            session.resume();
            ViewGroup settingsContent = activity.findViewById(android.R.id.content);
            View settingsRoot = settingsContent == null || settingsContent.getChildCount() == 0
                    ? null : settingsContent.getChildAt(settingsContent.getChildCount() - 1);
            if ("MAIN".equals(settingsPageId(settingsRoot))) {
                Resources mainResources = getMaintainedResources(activity);
                View wallpaperRow = find(mainResources, settingsRoot, "item_id_launcher_wallpaper");
                boolean wallpaperVisible = shouldShowLauncherWallpaperSetting(activity);
                if (wallpaperRow != null) wallpaperRow.setVisibility(
                        wallpaperVisible ? View.VISIBLE : View.GONE);
            }
            if (sCurrentIconLibraryPage != null && sCurrentIconPageOwner != null && sCurrentIconPageOwner.get() == activity)
                sCurrentIconPageSession = sCurrentIconLibraryPage.resume();
            if (sThemePollingOwner != null && sThemePollingOwner.get() == activity) {
                ViewGroup content = activity.findViewById(android.R.id.content);
                View root = content == null || content.getChildCount() == 0 ? null
                        : content.getChildAt(content.getChildCount() - 1);
                if ("THEME_LIST".equals(settingsPageId(root))) {
                    ThemePreviewAdapter installed = sThemePollingInstalled == null
                            ? null : sThemePollingInstalled.get();
                    ThemePreviewAdapter online = sThemePollingOnline == null
                            ? null : sThemePollingOnline.get();
                    startThemePagePolling(activity, installed, online);
                }
            }
        }
        applyLauncherNavigationBarSetting(activity);
        SharedPreferences settings = activity.getSharedPreferences("launcher_settings",
                Context.MODE_PRIVATE);
        boolean runtimeReturned = false;
        if (settings.getBoolean(PREF_BACKGROUND_RUNTIME_AUTOSTART_PENDING, false)) {
            settings.edit().remove(PREF_BACKGROUND_RUNTIME_AUTOSTART_PENDING)
                    .putBoolean(PREF_BACKGROUND_RUNTIME_AUTOSTART_CHECKED, true).apply();
            runtimeReturned = true;
            Log.i(LOG_TAG, "BACKGROUND_RUNTIME_PAGE autoStartChecked=true");
        }
        if (settings.getBoolean(PREF_BACKGROUND_RUNTIME_POWER_PENDING, false)) {
            settings.edit().remove(PREF_BACKGROUND_RUNTIME_POWER_PENDING)
                    .putBoolean(PREF_BACKGROUND_RUNTIME_POWER_CHECKED, true).apply();
            runtimeReturned = true;
            Log.i(LOG_TAG, "BACKGROUND_RUNTIME_PAGE powerChecked=true");
        }
        View runtimeRoot = sBackgroundRuntimePageRoot == null
                ? null : sBackgroundRuntimePageRoot.get();
        Resources runtimeResources = sBackgroundRuntimePageResources == null
                ? null : sBackgroundRuntimePageResources.get();
        if (runtimeRoot != null && runtimeRoot.isAttachedToWindow() && runtimeResources != null) {
            updateBackgroundRuntimeStatus(activity, runtimeResources, runtimeRoot);
            if (runtimeReturned) {
                Log.i(LOG_TAG, "BACKGROUND_RUNTIME_PAGE event=RETURN");
            }
        }
        if (settings.getBoolean(PREF_SEARCH_USAGE_ACCESS_PENDING, false)) {
            settings.edit().remove(PREF_SEARCH_USAGE_ACCESS_PENDING).apply();
            boolean access = hasUsageStatsAccess(activity);
            SettingItemSwitch item = sSearchCommonAppsSwitch == null
                    ? null : sSearchCommonAppsSwitch.get();
            if (access) {
                writeBoolSetting(activity, KEY_SEARCH_COMMON_APPS_ENABLED, true);
                if (item != null) item.setCheckedAnimated(true);
                applyLauncherSettingChange(activity, KEY_SEARCH_COMMON_APPS_ENABLED);
                Log.i(LOG_TAG, "SEARCH_USAGE_ACCESS_GRANTED commonApps=true");
            } else {
                writeBoolSetting(activity, KEY_SEARCH_COMMON_APPS_ENABLED, false);
                if (item != null) item.setChecked(false);
                Log.i(LOG_TAG, "SEARCH_USAGE_ACCESS_DENIED commonApps=false");
            }
        }
        if (!hasUsageStatsAccess(activity)
                && readSystemBool(activity, KEY_SEARCH_COMMON_APPS_ENABLED, false)) {
            writeBoolSetting(activity, KEY_SEARCH_COMMON_APPS_ENABLED, false);
            SettingItemSwitch item = sSearchCommonAppsSwitch == null
                    ? null : sSearchCommonAppsSwitch.get();
            if (item != null) item.setChecked(false);
            Log.i(LOG_TAG, "SEARCH_USAGE_ACCESS_REVOKED commonApps=false");
        }
        String pending = readBadgeNotificationAccessPending(activity);
        boolean access = com.smartisanos.launcher.badge.BadgeBridge.hasNotificationAccess(activity);
        if (!BADGE_PENDING_NONE.equals(pending)) {
            clearBadgeNotificationAccessPending(activity);
            if (access) {
                Log.i(LOG_TAG, "BADGE_NOTIFICATION_ACCESS_GRANTED_ON_RETURN targetSwitch="
                        + pending + " notificationAccess=true");
                enableBadgeSettingAfterNotificationAccess(activity, pending,
                        SettingsSwitchBindings.badgeSwitchForTarget(pending));
            } else {
                Log.i(LOG_TAG, "BADGE_NOTIFICATION_ACCESS_DENIED_ON_RETURN targetSwitch="
                        + pending + " notificationAccess=false");
                disableBadgeSettingWithoutNotificationAccess(activity, pending);
                SmartisanToast.show(activity, getString(activity, "notification_access_denied",
                        "未授予通知使用权，功能无法开启"), Toast.LENGTH_SHORT);
            }
        }
        synchronizeBadgeSettingsWithNotificationAccess(activity, access);
    }

    private static void enableBadgeSettingAfterNotificationAccess(Activity activity, String target,
            SettingItemSwitch item) {
        if (BADGE_PENDING_REMINDER.equals(target)) {
            applyBadgeReminderSetting(activity, item, true, true);
        } else if (BADGE_PENDING_SWIPE_CLEAN.equals(target)) {
            applyBadgeSwipeCleanSetting(activity, item, true);
        }
    }

    private static void disableBadgeSettingWithoutNotificationAccess(Activity activity,
            String target) {
        if (BADGE_PENDING_REMINDER.equals(target)) {
            applyBadgeReminderSetting(activity, SettingsSwitchBindings.badgeSwitchForTarget(target), false, false);
        } else if (BADGE_PENDING_SWIPE_CLEAN.equals(target)) {
            applyBadgeSwipeCleanSetting(activity, SettingsSwitchBindings.badgeSwitchForTarget(target), false);
        }
    }

    static void synchronizeBadgeSettingsWithNotificationAccess(Activity activity,
            boolean access) {
        if (access) {
            updateBadgeSwitchUi(activity);
            return;
        }
        boolean reminderEnabled = !readSystemBool(activity, KEY_BADGE_HIDE, false);
        boolean swipeCleanEnabled = readSystemBool(activity, KEY_BADGE_SWIPE_CLEAN, false);
        if (reminderEnabled || swipeCleanEnabled) {
            Log.i(LOG_TAG, "BADGE_NOTIFICATION_ACCESS_REVOKED notificationAccess=false"
                    + " reminderEnabled=" + reminderEnabled
                    + " swipeCleanEnabled=" + swipeCleanEnabled);
        }
        if (reminderEnabled) {
            applyBadgeReminderSetting(activity, SettingsSwitchBindings.badgeSwitchForTarget(BADGE_PENDING_REMINDER),
                    false, false);
        }
        if (swipeCleanEnabled) {
            applyBadgeSwipeCleanSetting(activity,
                    SettingsSwitchBindings.badgeSwitchForTarget(BADGE_PENDING_SWIPE_CLEAN), false);
        }
        updateBadgeSwitchUi(activity);
    }

    static void applyBadgeReminderSetting(Context context, SettingItemSwitch item,
            boolean enabled, boolean replay) {
        boolean hidden = !enabled;
        writeBoolSetting(context, KEY_BADGE_HIDE, hidden);
        applyLauncherSettingChange(context, KEY_BADGE_HIDE);
        applyBadgeVisibility(context, hidden, true);
        if (item != null) {
            item.setCheckedAnimated(enabled);
        }
        String event = enabled ? "BADGE_SWITCH_ENABLED_AFTER_ACCESS"
                : (com.smartisanos.launcher.badge.BadgeBridge.hasNotificationAccess(context)
                ? "BADGE_SWITCH_DISABLED" : "BADGE_SWITCH_DISABLED_NO_ACCESS");
        Log.i(LOG_TAG, event + " targetSwitch=badge_reminder"
                + " persistedValue=" + hidden);
        if (enabled && replay) {
            Log.i(LOG_TAG, "BADGE_REPLAY_REQUESTED targetSwitch=badge_reminder");
            com.smartisanos.launcher.badge.BadgeBridge.replay(context);
        }
    }

    static void applyBadgeSwipeCleanSetting(Context context, SettingItemSwitch item,
            boolean enabled) {
        writeBoolSetting(context, KEY_BADGE_SWIPE_CLEAN, enabled);
        applyLauncherSettingChange(context, KEY_BADGE_SWIPE_CLEAN);
        if (item != null) {
            item.setCheckedAnimated(enabled);
        }
        String event = enabled ? "BADGE_SWITCH_ENABLED_AFTER_ACCESS"
                : (com.smartisanos.launcher.badge.BadgeBridge.hasNotificationAccess(context)
                ? "BADGE_SWITCH_DISABLED" : "BADGE_SWITCH_DISABLED_NO_ACCESS");
        Log.i(LOG_TAG, event + " targetSwitch=badge_swipe_clean"
                + " persistedValue=" + enabled);
    }



    private static void updateBadgeSwitchUi(Activity activity) {
        SettingItemSwitch reminder = SettingsSwitchBindings.badgeSwitchForTarget(BADGE_PENDING_REMINDER);
        if (reminder != null) {
            reminder.setChecked(!readSystemBool(activity, KEY_BADGE_HIDE, true));
        }
        SettingItemSwitch swipeClean = SettingsSwitchBindings.badgeSwitchForTarget(BADGE_PENDING_SWIPE_CLEAN);
        if (swipeClean != null) {
            swipeClean.setChecked(readSystemBool(activity, KEY_BADGE_SWIPE_CLEAN, false));
        }
    }

    private static String readBadgeNotificationAccessPending(Context context) {
        return context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                .getString(PREF_BADGE_NOTIFICATION_ACCESS_PENDING, BADGE_PENDING_NONE);
    }

    private static boolean writeBadgeNotificationAccessPending(Context context, String target) {
        return context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE).edit()
                .putString(PREF_BADGE_NOTIFICATION_ACCESS_PENDING, target).commit();
    }

    private static void clearBadgeNotificationAccessPending(Context context) {
        context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE).edit()
                .remove(PREF_BADGE_NOTIFICATION_ACCESS_PENDING).commit();
    }

    public static boolean hasEnabledProfilePackage(Context context, String packageName) {
        if (context == null || TextUtils.isEmpty(packageName)) {
            return false;
        }
        boolean enabledRecord = false;
        try {
            Map<String, ?> values = context.getSharedPreferences(
                    PROFILE_APPS_PREFS, Context.MODE_PRIVATE).getAll();
            String componentPrefix = packageName + "/";
            for (Map.Entry<String, ?> value : values.entrySet()) {
                if (value.getKey().startsWith(PROFILE_DISABLED_PREFIX)
                        && value.getKey().contains(componentPrefix)
                        && value.getValue() instanceof Boolean
                        && !((Boolean) value.getValue()).booleanValue()) {
                    enabledRecord = true;
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
        if (!enabledRecord || Build.VERSION.SDK_INT < 21) {
            return false;
        }
        try {
            LauncherApps launcherApps =
                    (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            List<UserHandle> profiles = launcherApps == null ? null : launcherApps.getProfiles();
            UserHandle current = Process.myUserHandle();
            if (profiles != null) {
                for (UserHandle profile : profiles) {
                    if (profile == null || profile.equals(current)) {
                        continue;
                    }
                    List<LauncherActivityInfo> activities = launcherApps.getActivityList(packageName, profile);
                    if (activities != null && !activities.isEmpty()) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    static void setProfileAppEnabled(Context context, ProfileAppEntry entry, boolean enabled) {
        if (context == null || entry == null) {
            return;
        }
        try {
            context.getSharedPreferences(PROFILE_APPS_PREFS, Context.MODE_PRIVATE).edit()
                    .putBoolean(profileAppPreferenceKey(entry), !enabled).commit();
        } catch (Throwable ignored) {
        }
        logOperation(context, "PROFILE_SWITCH", "enabled=" + enabled
                + ", package=" + entry.packageName + ", component=" + entry.componentName
                + ", userId=" + entry.userId + ", serial=" + entry.profileSerial);
        removeLegacyProfileShortcutRows(context, entry);
        try {
            ArrayList params = new ArrayList();
            params.add(entry.packageName);
            params.add(Integer.valueOf(entry.userId));
            if (enabled) {
                postDatabaseUserPackageAdded(params);
                logOperation(context, "PROFILE_NATIVE_ITEM", "add package=" + entry.packageName
                        + ", userId=" + entry.userId);
            } else {
                postDatabaseUserPackageRemoved(params);
                logOperation(context, "PROFILE_NATIVE_ITEM", "remove package=" + entry.packageName
                        + ", userId=" + entry.userId);
            }
        } catch (Throwable t) {
            logOperation(context, "PROFILE_NATIVE_ITEM", "failed package=" + entry.packageName
                    + ", userId=" + entry.userId + ", error=" + shortError(t));
        }
        requestLauncherFrameFromContext(context);
    }

    private static void updateProfileShortcut(Context context, ProfileAppEntry entry,
                                              boolean enabled) {
        if (context == null || entry == null || entry.componentName == null
                || entry.profileSerial < 0L || entry.userId <= 0) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            final Context app = context.getApplicationContext() == null
                    ? context : context.getApplicationContext();
            final ProfileAppEntry queuedEntry = entry;
            final boolean queuedEnabled = enabled;
            logOperation(context, "PROFILE_SHORTCUT", "queued_on_main package=" + entry.packageName
                    + ", enabled=" + enabled);
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                public void run() {
                    updateProfileShortcut(app, queuedEntry, queuedEnabled);
                }
            });
            return;
        }
        try {
            Uri data = new Uri.Builder()
                    .scheme("content")
                    .encodedAuthority("com.smartisanos.launcher.data.SearchProvider")
                    .appendEncodedPath(entry.packageName)
                    .appendEncodedPath(entry.componentName.getClassName())
                    .appendEncodedPath(String.valueOf(entry.profileSerial))
                    .build();
            Intent target = new Intent();
            target.setClassName(context.getPackageName(),
                    "com.smartisanos.launcher.StartActivityForSearch");
            target.setData(data);

            Intent shortcut = new Intent(enabled
                    ? "com.android.launcher.action.INSTALL_SHORTCUT"
                    : "com.android.launcher.action.UNINSTALL_SHORTCUT");
            shortcut.setPackage(context.getPackageName());
            shortcut.putExtra(Intent.EXTRA_SHORTCUT_INTENT, target);
            shortcut.putExtra(Intent.EXTRA_SHORTCUT_NAME, entry.label);
            shortcut.putExtra("duplicate", false);
            shortcut.putExtra("maintained_profile_package", entry.packageName);
            shortcut.putExtra("maintained_profile_component",
                    entry.componentName.getClassName() + "#profileSerial=" + entry.profileSerial);
            shortcut.putExtra("maintained_profile_shortcut_id", "profile:"
                    + entry.profileSerial + ":" + entry.componentName.flattenToString());
            if (enabled && entry.icon != null) {
                Bitmap icon = drawableToBitmapForBadge(entry.icon);
                Bitmap badged = icon == null ? null : drawDoppelgangerBadge(icon);
                if (badged != null) {
                    shortcut.putExtra(Intent.EXTRA_SHORTCUT_ICON, badged);
                }
            }
            String handlerName = enabled ? "a" : "b";
            boolean handledDirectly = false;
            try {
                Class<?> handler = Class.forName("com.smartisanos.launcher.a.L");
                if (enabled) {
                    removeLegacyProfileShortcutRows(context, entry);
                }
                Method method = handler.getDeclaredMethod(handlerName, Context.class, Intent.class);
                method.setAccessible(true);
                method.invoke(null, context, shortcut);
                handledDirectly = true;
            } catch (Throwable directError) {
                logOperation(context, "PROFILE_SHORTCUT", "direct_failed enabled=" + enabled
                        + ", package=" + entry.packageName + ", error=" + shortError(directError));
            }
            if (!handledDirectly) {
                context.sendBroadcast(shortcut);
            }
            logOperation(context, "PROFILE_SHORTCUT", "enabled=" + enabled
                    + ", package=" + entry.packageName + ", component=" + entry.componentName
                    + ", userId=" + entry.userId + ", serial=" + entry.profileSerial
                    + ", direct=" + handledDirectly + ", uri=" + data);
        } catch (Throwable t) {
            Log.w(LOG_TAG, "Unable to update profile shortcut", t);
            logOperation(context, "PROFILE_SHORTCUT", "failed enabled=" + enabled
                    + ", package=" + entry.packageName + ", error=" + shortError(t));
        }
    }

    private static void removeLegacyProfileShortcutRows(Context context, ProfileAppEntry entry) {
        if (context == null || entry == null) {
            return;
        }
        String[] packages = new String[]{entry.packageName, context.getPackageName()};
        int[] users = new int[]{-1, 0, entry.userId};
        for (String pkg : packages) {
            for (int userId : users) {
                try {
                    ArrayList params = new ArrayList();
                    params.add(pkg);
                    params.add(Integer.valueOf(userId));
                    params.add(new ArrayList());
                    postDatabaseUserPackageEvent("EVENT_UNINSTALL_SHORTCUT", params);
                    logOperation(context, "PROFILE_CLEANUP", "package=" + pkg
                            + ", userId=" + userId);
                } catch (Throwable t) {
                    logOperation(context, "PROFILE_CLEANUP", "failed package=" + pkg
                            + ", userId=" + userId + ", error=" + shortError(t));
                }
            }
        }
    }

    static List<ProfileAppEntry> discoverProfileApps(Context context, boolean includeDisabled) {
        ArrayList<ProfileAppEntry> result = new ArrayList<ProfileAppEntry>();
        if (context == null || Build.VERSION.SDK_INT < 21) {
            return result;
        }
        try {
            LauncherApps launcherApps =
                    (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (launcherApps == null) {
                return result;
            }
            List<UserHandle> profiles = launcherApps.getProfiles();
            logOperation(context, "PROFILE_DISCOVERY", "profiles="
                    + (profiles == null ? "null" : String.valueOf(profiles.size()))
                    + ", includeDisabled=" + includeDisabled);
            if (profiles == null || profiles.size() <= 1) {
                return result;
            }
            UserHandle current = Process.myUserHandle();
            HashMap<String, Boolean> seen = new HashMap<String, Boolean>();
            for (UserHandle profile : profiles) {
                if (profile == null || profile.equals(current)) {
                    continue;
                }
                int userId = userIdentifier(profile);
                long serial = profileSerial(context, profile);
                logOperation(context, "PROFILE_DISCOVERY", "profile userId=" + userId
                        + ", serial=" + serial + ", handle=" + profile);
                if (userId < 0 || serial < 0L) {
                    continue;
                }
                List<LauncherActivityInfo> activities;
                try {
                    activities = launcherApps.getActivityList(null, profile);
                } catch (Throwable ignored) {
                    logOperation(context, "PROFILE_DISCOVERY", "activity_list_failed userId=" + userId
                            + ", error=" + shortError(ignored));
                    continue;
                }
                logOperation(context, "PROFILE_DISCOVERY", "activity_count userId=" + userId
                        + ", count=" + (activities == null ? "null" : String.valueOf(activities.size())));
                if (activities == null) {
                    continue;
                }
                for (LauncherActivityInfo info : activities) {
                    if (info == null || info.getComponentName() == null) {
                        continue;
                    }
                    ComponentName component = info.getComponentName();
                    String key = serial + "\t" + component.flattenToString();
                    if (seen.containsKey(key)) {
                        continue;
                    }
                    CharSequence labelValue = null;
                    Drawable icon = null;
                    // ColorOS returns an already badged and framed drawable for MultiApp.
                    // Always prefer the ordinary user-0 app/activity artwork, then add only
                    // the Smartisan mask badge ourselves.
                    icon = loadMainProfileLauncherIcon(context, component.getPackageName());
                    try {
                        labelValue = info.getLabel();
                    } catch (Throwable ignored) {
                    }
                    if (icon == null) {
                        try {
                            icon = info.getIcon(0);
                        } catch (Throwable ignored) {
                            try {
                                icon = info.getBadgedIcon(0);
                            } catch (Throwable ignored2) {
                            }
                        }
                    }
                    ProfileAppEntry entry = new ProfileAppEntry(
                            labelValue == null ? component.getPackageName() : labelValue.toString(),
                            component, profile, userId, serial, icon);
                    if (includeDisabled || isProfileAppEnabled(context, entry)) {
                        result.add(entry);
                        seen.put(key, Boolean.TRUE);
                        logOperation(context, "PROFILE_APP", "package=" + entry.packageName
                                + ", component=" + component + ", userId=" + userId
                                + ", serial=" + serial + ", enabled="
                                + isProfileAppEnabled(context, entry));
                    }
                }
            }
        } catch (Throwable ignored) {
            logOperation(context, "PROFILE_DISCOVERY", "failed " + shortError(ignored));
        }
        Collections.sort(result, new Comparator<ProfileAppEntry>() {
            public int compare(ProfileAppEntry a, ProfileAppEntry b) {
                int label = a.label.compareToIgnoreCase(b.label);
                if (label != 0) {
                    return label;
                }
                return a.profileSerial < b.profileSerial ? -1
                        : (a.profileSerial == b.profileSerial ? 0 : 1);
            }
        });
        return result;
    }

    private static Drawable loadMainProfileLauncherIcon(Context context, String packageName) {
        if (context == null || TextUtils.isEmpty(packageName)) {
            return null;
        }
        try {
            PackageManager pm = context.getPackageManager();
            Intent query = new Intent(Intent.ACTION_MAIN);
            query.addCategory(Intent.CATEGORY_LAUNCHER);
            query.setPackage(packageName);
            List<ResolveInfo> matches = pm.queryIntentActivities(query, 0);
            if (matches != null) {
                for (ResolveInfo info : matches) {
                    if (info != null && info.activityInfo != null
                            && packageName.equals(info.activityInfo.packageName)) {
                        Drawable icon = loadIcon(info, pm);
                        if (icon != null) {
                            return icon;
                        }
                    }
                }
            }
            return pm.getApplicationIcon(packageName);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Fast guard for the original fixed-user doppelganger package event path. */
    public static boolean hasSecondaryLauncherProfile(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 21) {
            return false;
        }
        // No enabled record means the user has never switched on a cloned app.
        // Check this cheap local preference before asking LauncherApps for profiles.
        if (!hasEnabledProfileApps(context)) {
            return false;
        }
        try {
            LauncherApps launcherApps =
                    (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            List<UserHandle> profiles = launcherApps == null ? null : launcherApps.getProfiles();
            if (profiles == null || profiles.size() <= 1) {
                return false;
            }
            UserHandle current = Process.myUserHandle();
            for (UserHandle profile : profiles) {
                if (profile != null && !profile.equals(current)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean shouldVerifySearchLaunch(Context context, SearchEntry entry) {
        if (context == null || entry == null || !hasLauncherPagePassword(context)) {
            return false;
        }
        return isSearchEntryOnLockedPage(entry);
    }

    private static boolean isSearchEntryOnLockedPage(SearchEntry entry) {
        if (entry == null || TextUtils.isEmpty(entry.packageName)) {
            return false;
        }
        try {
            Class<?> ebClass = Class.forName("com.smartisanos.launcher.view.Eb");
            Object mainView = ebClass.getMethod("getInstance").invoke(null);
            if (mainView == null) {
                return false;
            }
            Object pageContainer = ebClass.getMethod("Ih").invoke(mainView);
            if (pageContainer == null) {
                return false;
            }
            Object value = pageContainer.getClass().getMethod("Ua", String.class)
                    .invoke(pageContainer, entry.packageName);
            if (!(value instanceof java.util.Collection)) {
                return false;
            }
            for (Object cell : (java.util.Collection<?>) value) {
                if (cell == null) {
                    continue;
                }
                try {
                    Object itemInfo = cell.getClass().getMethod("Rl").invoke(cell);
                    if (itemInfo != null) {
                        try {
                            int cellUserId = itemInfo.getClass().getField("userId").getInt(itemInfo);
                            if (cellUserId != entry.userId) {
                                continue;
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    Object page = cell.getClass().getMethod("Af").invoke(cell);
                    if (page == null) {
                        continue;
                    }
                    Object locked = page.getClass().getMethod("On").invoke(page);
                    if (locked instanceof Boolean && ((Boolean) locked).booleanValue()) {
                        return true;
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void openLauncherPasswordForSearchTarget(Activity activity, SearchEntry entry) {
        Intent intent = new Intent();
        intent.setClassName(activity.getPackageName(), "com.smartisanos.launcher.ConfirmPasswordActivity");
        intent.putExtra("FROM_LAUNCHER", true);
        intent.putExtra(EXTRA_PASSWORD_TARGET_PACKAGE, entry.packageName);
        intent.putExtra(EXTRA_PASSWORD_TARGET_CLASS, entry.className);
        intent.putExtra(EXTRA_PASSWORD_TARGET_USER, entry.userId);
        intent.putExtra(EXTRA_PASSWORD_TARGET_SERIAL, entry.profileSerial);
        if (entry.isPinnedShortcut()) {
            intent.putExtra(EXTRA_PASSWORD_TARGET_SHORTCUT_ID, entry.shortcutId);
        }
        int flags = Intent.FLAG_ACTIVITY_NO_ANIMATION;
        if (isDoppelgangerUserId(entry.userId)) {
            flags |= Intent.FLAG_ACTIVITY_NEW_TASK;
        }
        intent.setFlags(flags);
        activity.startActivity(intent);
        activity.overridePendingTransition(0, 0);
    }

    private static Integer findLauncherPageForPackage(Context context, String packageName,
            String className, int userId) {
        if (TextUtils.isEmpty(packageName)) {
            return null;
        }
        Cursor cursor = null;
        try {
            Uri uri = Uri.parse("content://com.smartisanos.launcher.settings/favorites");
            String selection = "packageName=? AND pageIndex>=0";
            String[] args = new String[]{packageName};
            cursor = context.getContentResolver().query(uri,
                    new String[]{"pageIndex", "componentName", "user"}, selection, args, null);
            if (cursor == null) {
                return null;
            }
            int pageCol = cursor.getColumnIndex("pageIndex");
            int componentCol = cursor.getColumnIndex("componentName");
            int userCol = cursor.getColumnIndex("user");
            while (cursor.moveToNext()) {
                int rowUser = userCol >= 0 ? cursor.getInt(userCol) : 0;
                if (rowUser != userId && !(rowUser == 0 && userId == 0)) {
                    continue;
                }
                String component = componentCol >= 0 ? cursor.getString(componentCol) : "";
                if (!TextUtils.isEmpty(className) && !TextUtils.isEmpty(component)
                        && component.indexOf(className) < 0) {
                    continue;
                }
                if (pageCol >= 0) {
                    return Integer.valueOf(cursor.getInt(pageCol));
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    private static boolean isLauncherPageLocked(int pageIndex) {
        try {
            Class<?> ebClass = Class.forName("com.smartisanos.launcher.view.Eb");
            Object mainView = ebClass.getMethod("getInstance").invoke(null);
            if (mainView == null) {
                return false;
            }
            Object pageContainer = ebClass.getMethod("Ih").invoke(mainView);
            if (pageContainer == null) {
                return false;
            }
            Object page = null;
            for (String methodName : new String[]{"Db", "getPage", "Eb"}) {
                try {
                    page = pageContainer.getClass().getMethod(methodName, Integer.TYPE)
                            .invoke(pageContainer, Integer.valueOf(pageIndex));
                    if (page != null) {
                        break;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (page == null) {
                return false;
            }
            for (String methodName : new String[]{"isLocked", "isLock", "Fp", "Gp", "Ud"}) {
                try {
                    Object value = page.getClass().getMethod(methodName).invoke(page);
                    if (value instanceof Boolean) {
                        return ((Boolean) value).booleanValue();
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void showSettingsPagePasswordVerify(final Activity activity, final Runnable onVerified) {
        PrivacySettingsPage.showSettingsPagePasswordVerify(activity, onVerified);
    }

    static void showSettingsPagePasswordSet(final Activity activity, boolean changing) {
        PrivacySettingsPage.showSettingsPagePasswordSet(activity, changing, null);
    }

    static void showSettingsPagePasswordSet(final Activity activity, boolean changing, final Runnable onSaved) {
        PrivacySettingsPage.showSettingsPagePasswordSet(activity, changing, onSaved);
    }

    static void showProfileAppsPage(final Activity activity) {
        IconSettingsPage.showProfileAppsPage(activity);
    }

    private static void showPrivacyPasswordPage(final Activity activity) {
        showPrivacyPasswordPage(activity, true);
    }

    static void showPrivacyPasswordPage(final Activity activity, boolean forward) {
        PrivacySettingsPage.showPrivacyPasswordPage(activity, forward);
    }

    static void showDesktopBlockLockInfoPage(final Activity activity) {
        PrivacySettingsPage.showDesktopBlockLockInfoPage(activity);
    }

    static void bindTitleBar(final Activity activity, Resources resources, View root,
            String titleText, String page, Runnable backAction) {
        markSettingsPage(root, page);
        registerSettingsBackActionPublic(activity, page, backAction);
        TextView btnBack = (TextView) find(resources, root, "btn_back");
        if (btnBack != null) {
            btnBack.setOnClickListener(settingsTitleBackClick(activity, page));
        }
        TextView tvTitle = (TextView) find(resources, root, "tv_title");
        if (tvTitle != null) {
            tvTitle.setText(titleText);
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.addRule(RelativeLayout.CENTER_VERTICAL);
            tvTitle.setLayoutParams(lp);
            tvTitle.setGravity(Gravity.CENTER);
        }
        if (btnBack != null) {
            btnBack.bringToFront();
        }
    }

    static TextView privacySectionLabel(Context context, String text) {
        return settingsSectionHeader(context, context.getResources(), text);
    }

    /** Route a dynamic-icon mode change through the original per-package update pipeline. */
    private static void refreshDynamicIconMode(final Context context, final boolean enabled) {
        final Context app = context.getApplicationContext() == null
                ? context : context.getApplicationContext();
        applyDynamicIconChange(app);
    }

    private static void applyUnlockAnimationEnabled(boolean enabled) {
        try {
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            constants.getField("ENABLE_UNLOCK_ANIMATION").setBoolean(null, enabled);
        } catch (Throwable ignored) {
        }
        LauncherBelowKeyguardCompat.onUnlockSettingChanged(enabled);
    }

    static int settingDimen(Resources resources, String name, int fallback) {
        try {
            int id = resources.getIdentifier(name, "dimen", SETTINGS_PKG);
            if (id != 0) {
                return resources.getDimensionPixelSize(id);
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static boolean isValidPagePassword(String value) {
        if (value == null || value.length() != 6) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    private static void showLauncherPagePasswordDialog(final Activity activity,
            final Object launcher, final int requestCode) {
        final boolean settingPassword = requestCode == 20;
        final LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(activity, 24);
        content.setPadding(padding, dp(activity, 8), padding, 0);

        final EditText password = new EditText(activity);
        password.setHint(settingPassword ? "请输入6位页面密码" : "请输入页面密码");
        password.setSingleLine(true);
        password.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        content.addView(password, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final EditText confirmation;
        if (settingPassword) {
            confirmation = new EditText(activity);
            confirmation.setHint("请再次输入页面密码");
            confirmation.setSingleLine(true);
            confirmation.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                    | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            content.addView(confirmation, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            confirmation = null;
        }

        final Dialog dialog = new Dialog(activity);
        LinearLayout root = new LinearLayout(activity);
        prepareSmartisanDialogRoot(activity, root);
        root.addView(smartisanDialogTitle(activity, settingPassword ? "设置页面密码" : "解锁页面"),
                new LinearLayout.LayoutParams(-1, dp(activity, 53)));
        root.addView(smartisanDivider(activity), new LinearLayout.LayoutParams(-1, 1));
        root.addView(content, new LinearLayout.LayoutParams(-1, -2));
        root.addView(smartisanDivider(activity), new LinearLayout.LayoutParams(-1, 1));
        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancel = smartisanDialogActionButton(activity, "取消", false, -1);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View ignored) { dialog.cancel(); }
        });
        TextView confirm = smartisanDialogActionButton(activity,
                settingPassword ? "确定" : "解锁", true, 1);
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View ignored) {
                String value = password.getText().toString();
                if (!isValidPagePassword(value)) {
                    password.setError("密码需为6位数字");
                    return;
                }
                if (settingPassword) {
                    if (confirmation == null || !value.equals(confirmation.getText().toString())) {
                        if (confirmation != null) confirmation.setError("两次输入的密码不一致");
                        return;
                    }
                    activity.getSharedPreferences("launcher_page_lock", Context.MODE_PRIVATE)
                            .edit().putString("password_hash", launcherPagePasswordHash(value)).commit();
                } else {
                    String saved = activity.getSharedPreferences("launcher_page_lock", Context.MODE_PRIVATE)
                            .getString("password_hash", "");
                    if (!saved.equals(launcherPagePasswordHash(value))) {
                        password.setError("密码错误");
                        password.setText("");
                        return;
                    }
                }
                dispatchLauncherPasswordResult(launcher, requestCode, Activity.RESULT_OK);
                dialog.dismiss();
            }
        });
        buttons.addView(cancel, new LinearLayout.LayoutParams(0, dp(activity, 47), 1.0f));
        buttons.addView(smartisanDivider(activity), new LinearLayout.LayoutParams(1, dp(activity, 47)));
        buttons.addView(confirm, new LinearLayout.LayoutParams(0, dp(activity, 47), 1.0f));
        root.addView(buttons, new LinearLayout.LayoutParams(-1, dp(activity, 47)));
        setSmartisanDialogContent(dialog, root);
        dialog.setOnCancelListener(new android.content.DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(android.content.DialogInterface ignored) {
                finishLauncherPasswordVerification();
            }
        });
        dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(android.content.DialogInterface ignored) {
                finishLauncherPasswordVerification();
            }
        });
        showDialogWithNavigation(dialog);
        Window passwordWindow = dialog.getWindow();
        if (passwordWindow != null) {
            passwordWindow.setBackgroundDrawableResource(android.R.color.transparent);
            passwordWindow.setLayout(Math.min(dp(activity, 380),
                    activity.getResources().getDisplayMetrics().widthPixels - dp(activity, 32)), -2);
            passwordWindow.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        password.requestFocus();
    }

    static String launcherPagePasswordHash(String value) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(("smartisan-launcher-page:" + value)
                    .getBytes(java.nio.charset.Charset.forName("UTF-8")));
            StringBuilder out = new StringBuilder(bytes.length * 2);
            for (byte item : bytes) out.append(String.format(java.util.Locale.US, "%02x", item & 0xff));
            return out.toString();
        } catch (Throwable ignored) {
            return String.valueOf(value.hashCode());
        }
    }

    private static void dispatchLauncherPasswordResult(Object launcher, int requestCode, int resultCode) {
        try {
            launcher.getClass().getMethod("onActivityResult", Integer.TYPE, Integer.TYPE, Intent.class)
                    .invoke(launcher, Integer.valueOf(requestCode), Integer.valueOf(resultCode), new Intent());
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    static void finishLauncherPasswordVerification() {
        try {
            Class<?> mainViewClass = Class.forName("com.smartisanos.launcher.view.Eb");
            Object mainView = mainViewClass.getMethod("getInstance").invoke(null);
            if (mainView != null) mainViewClass.getMethod("ca", Boolean.TYPE).invoke(mainView, Boolean.FALSE);
        } catch (Throwable ignored) {
        }
    }

    public static void showLauncherPasswordActivity(final Activity activity) {
        PrivacySettingsPage.showLauncherPasswordActivity(activity);
    }

    public static boolean interceptLauncherPasswordActivityFinish(final Activity activity) {
        return PrivacySettingsPage.interceptLauncherPasswordActivityFinish(activity);
    }

    static Intent passwordTargetIntent(Activity activity) {
        try {
            Intent source = activity.getIntent();
            if (source == null) {
                return null;
            }
            String pkg = source.getStringExtra(EXTRA_PASSWORD_TARGET_PACKAGE);
            String cls = source.getStringExtra(EXTRA_PASSWORD_TARGET_CLASS);
            String shortcutId = source.getStringExtra(EXTRA_PASSWORD_TARGET_SHORTCUT_ID);
            if (TextUtils.isEmpty(pkg) || (TextUtils.isEmpty(cls) && TextUtils.isEmpty(shortcutId))) {
                return null;
            }
            Intent target;
            if (!TextUtils.isEmpty(shortcutId)) {
                long serial = source.getLongExtra(EXTRA_PASSWORD_TARGET_SERIAL, -1L);
                int userId = source.getIntExtra(EXTRA_PASSWORD_TARGET_USER, 0);
                target = com.smartisanos.launcher.ShortcutCompatBridge.createLaunchIntent(activity,
                        pkg, shortcutId, serial, userId <= 0 && serial >= 0L);
            } else {
                target = new Intent(Intent.ACTION_MAIN);
                target.addCategory(Intent.CATEGORY_LAUNCHER);
                target.setClassName(pkg, cls);
                target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            }
            target.putExtra(EXTRA_PASSWORD_TARGET_USER,
                    source.getIntExtra(EXTRA_PASSWORD_TARGET_USER, 0));
            target.putExtra(EXTRA_PASSWORD_TARGET_SERIAL,
                    source.getLongExtra(EXTRA_PASSWORD_TARGET_SERIAL, -1L));
            return target;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void startPasswordTarget(Activity activity, Intent target) {
        try {
            int userId = target.getIntExtra(EXTRA_PASSWORD_TARGET_USER, 0);
            long serial = target.getLongExtra(EXTRA_PASSWORD_TARGET_SERIAL, -1L);
            target.removeExtra(EXTRA_PASSWORD_TARGET_USER);
            target.removeExtra(EXTRA_PASSWORD_TARGET_SERIAL);
            if (userId > 0 && serial >= 0L
                    && userIdentifier(resolveLaunchProfile(activity, serial)) != userId) {
                throw new android.content.ActivityNotFoundException("Profile identity changed");
            }
            if (target.hasExtra(com.smartisanos.launcher.ShortcutCompatBridge.EXTRA_ID)) {
                activity.startActivity(target);
                return;
            }
            startActivityForUser(activity, target, null, userId);
        } catch (Throwable t) {
            SmartisanToast.show(activity, "无法启动应用", Toast.LENGTH_SHORT);
        }
    }

    private static ResolveInfo resolveInfoFromLauncherActivity(PackageManager packageManager,
                                                               LauncherActivityInfo launcherInfo,
                                                               int flags) {
        if (launcherInfo == null || launcherInfo.getComponentName() == null) {
            return null;
        }
        try {
            ComponentName component = launcherInfo.getComponentName();
            ActivityInfo activityInfo = null;
            try {
                if (packageManager != null) {
                    activityInfo = packageManager.getActivityInfo(component, flags);
                }
            } catch (Throwable ignored) {
            }
            if (activityInfo == null) {
                activityInfo = new ActivityInfo();
            }
            activityInfo.packageName = component.getPackageName();
            activityInfo.name = component.getClassName();
            ApplicationInfo appInfo = launcherInfo.getApplicationInfo();
            if (appInfo != null) {
                activityInfo.applicationInfo = appInfo;
            }
            ResolveInfo result = new ResolveInfo();
            result.activityInfo = activityInfo;
            result.nonLocalizedLabel = launcherInfo.getLabel();
            return result;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String resolveInfoKey(ResolveInfo info) {
        try {
            if (info == null || info.activityInfo == null) {
                return null;
            }
            String pkg = info.activityInfo.packageName;
            String cls = info.activityInfo.name;
            if (pkg == null || cls == null) {
                return null;
            }
            int userId = 0;
            if (info.activityInfo.applicationInfo != null) {
                userId = userIdFromUid(info.activityInfo.applicationInfo.uid);
            }
            return pkg + "/" + cls + "#" + userId;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int userIdFromUid(int uid) {
        if (uid <= 0) {
            return 0;
        }
        return uid / 100000;
    }

    private static void applyWallpaperChange(Context context) {
        String uri = selectedWallpaperUri(context);
        if (uri != null && uri.length() > 0) {
            syncLauncherWallpaperUri(context, uri);
            setLauncherWallpaperConstant(uri);
        }
        logOperation(context, "WALLPAPER", "apply_change uri=" + uri
                + ", transparent=" + isTransparentThemeEnabled(context)
                + ", wallpaperTheme=" + isLauncherWallpaperTheme(context));
        try {
            Intent intent = new Intent("com.smartisanos.launcher.wallpaper_changed");
            context.sendBroadcast(intent);
        } catch (Throwable ignored) {
        }
        try {
            Intent intent = new Intent("CHANGE_LOCKSCREEN_WALLPAPER");
            intent.putExtra("WALLPAPER_URI", uri);
            context.sendBroadcast(intent);
        } catch (Throwable ignored) {
        }
        logOperation(context, "WALLPAPER", "skip_protected_wallpaper_changed_broadcast");
        try {
            notifyOriginalConfigChanged("launcher_wallpaper_uri");
            notifyOriginalConfigChanged(KEY_LOCKSCREEN_BACKGROUND);
            notifyOriginalConfigChanged(KEY_DESKTOP_WALLPAPER_URI);
        } catch (Throwable ignored) {
        }
        setLauncherWallpaperConstant(uri);
        try {
            Object mainView = Class.forName("com.smartisanos.launcher.view.Eb")
                    .getMethod("getInstance").invoke(null);
            if (mainView != null) {
                mainView.getClass().getMethod("lh").invoke(mainView);
            }
        } catch (Throwable ignored) {
        }
        try {
            Object renderer = Class.forName("com.smartisanos.smengine.Ra")
                    .getMethod("getInstance").invoke(null);
            if (renderer != null) {
                renderer.getClass().getMethod("wt").invoke(renderer);
            }
        } catch (Throwable ignored) {
        }
    }

    static void restoreDefaultWallpaper(final Activity activity) {
        logOperation(activity, "ACTION", "restore_default_wallpaper");
        final int generation = WALLPAPER_PICK_GENERATION.incrementAndGet();
        invalidateThemeWallpaperSync();
        THEME_PREVIEW_FETCH_EXECUTOR.execute(new Runnable() {
            @Override public void run() {
                synchronized (WALLPAPER_SELECTION_LOCK) {
                    if (generation != WALLPAPER_PICK_GENERATION.get()) return;
                    clearLauncherWallpaper(activity);
                }
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override public void run() {
                        if (generation != WALLPAPER_PICK_GENERATION.get() || activity.isFinishing()
                                || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) return;
                        SmartisanToast.show(activity, "已恢复默认壁纸", Toast.LENGTH_SHORT);
                    }
                });
            }
        });
    }

    private static void clearStoredLauncherWallpaper(Context context) {
        clearWallpaperPrefs(context, WALLPAPER_PREFS);
        clearWallpaperPrefs(context, "com.smartisanos.launcher_prefs");
        clearWallpaperSettings(context);
        deleteLauncherWallpaperFiles(context);
        setLauncherWallpaperConstant("");
        markWallpaperRefreshPending(context, false);
    }

    private static void clearLauncherWallpaper(Context context) {
        if (context == null) return;
        invalidateThemeWallpaperSync();
        clearStoredLauncherWallpaper(context);
        final int generation = WALLPAPER_PICK_GENERATION.get();
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() {
                if (generation != WALLPAPER_PICK_GENERATION.get()) return;
                notifyOriginalConfigChanged("launcher_wallpaper_uri");
                notifyOriginalConfigChanged(KEY_LOCKSCREEN_BACKGROUND);
                notifyOriginalConfigChanged(KEY_DESKTOP_WALLPAPER_URI);
                refreshLauncherWallpaperSurface();
            }
        });
        ensureThemeSystemWallpaper(context);
    }

    private static void clearWallpaperPrefs(Context context, String prefs) {
        try {
            context.getSharedPreferences(prefs, Context.MODE_PRIVATE).edit()
                    .remove(PREF_WALLPAPER_URI)
                    .remove(KEY_DESKTOP_WALLPAPER_URI)
                    .remove(KEY_LOCKSCREEN_BACKGROUND)
                    .remove(PREF_WALLPAPER_THUMB)
                    .putBoolean(PREF_WALLPAPER_READY, false)
                    .putBoolean(PREF_WALLPAPER_REFRESH_PENDING, false)
                    .commit();
        } catch (Throwable ignored) {
        }
    }

    private static void clearWallpaperSettings(Context context) {
        try {
            Settings.Global.putString(context.getContentResolver(), PREF_WALLPAPER_URI, "");
            Settings.Global.putString(context.getContentResolver(), KEY_DESKTOP_WALLPAPER_URI, "");
            Settings.Global.putString(context.getContentResolver(), KEY_LOCKSCREEN_BACKGROUND, "");
        } catch (Throwable ignored) {
        }
        try {
            Settings.System.putString(context.getContentResolver(), PREF_WALLPAPER_URI, "");
            Settings.System.putString(context.getContentResolver(), KEY_DESKTOP_WALLPAPER_URI, "");
            Settings.System.putString(context.getContentResolver(), KEY_LOCKSCREEN_BACKGROUND, "");
        } catch (Throwable ignored) {
        }
    }

    private static void deleteLauncherWallpaperFiles(Context context) {
        try {
            File[] files = context.getFilesDir().listFiles();
            if (files == null) {
                return;
            }
            for (int i = 0; i < files.length; i++) {
                File file = files[i];
                String name = file.getName();
                if ("gaussian_wallpaper.png".equals(name)
                        || "launcher_wallpaper.jpg".equals(name)
                        || name.startsWith("launcher_wallpaper_")) {
                    file.delete();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void confirmLauncherMode(final Activity activity, final int mode) {
        Resources resources = getMaintainedResources(activity);
        int current = readLauncherMode(activity);
        if (current == mode) {
            SmartisanToast.show(activity, getFormattedString(resources,
                    "grid_mode_already_selected", "当前已经是%1$d宫格",
                    Integer.valueOf(mode)), Toast.LENGTH_SHORT);
            return;
        }
        String message;
        if (current == 20 && mode == 12) {
            message = getString(resources, "grid_switch_20_to_12_message",
                    "单个二十宫格（包括隐藏与加密板块）内的图标如果超过十二个，"
                            + "切换到十二宫格后，会被自动按顺序放入两个十二宫格内，而之后再切换回"
                            + "二十宫格时，这两个板块内的应用不会自动回到一个板块内。"
                            + "更改此项设置需要重新载入桌面。");
        } else {
            message = getString(resources, "grid_switch_reload_message",
                    "更改此项设置需要重新载入桌面。");
        }
        showConfirmDialog(activity,
                getString(resources, "grid_switch_title", "切换桌面宫格"),
                message,
                getString(resources, "cancel", "取消"),
                getString(resources, "grid_switch_action", "切换"),
                new View.OnClickListener() {
                    public void onClick(View v) {
                        saveLauncherMode(activity, mode);
                    }
                });
    }

    private static void saveLauncherMode(Context context, int mode) {
        // The settings UI stores cell counts, whereas the original database
        // migrator consumes base-page ids: PAGE_1_3X4 is 0x0c and
        // PAGE_1_4X5 is 0x09. The latter still has 20 cells.
        int oldPageMode = pageModeForLauncherCellCount(readLauncherMode(context));
        int pageMode = pageModeForLauncherCellCount(mode);
        if (!writeLauncherModePref(context, mode)) {
            logOperation(context, "GRID_MIGRATION", "private_pref_commit_failed mode=" + mode);
            SmartisanToast.show(context, getString(context, "grid_mode_save_failed",
                    "桌面宫格设置保存失败"), Toast.LENGTH_SHORT);
            return;
        }
        int multiBlockMode = mode == 20 ? 0x50 : 0x30;
        int maintainedMultiBlockMode = mode == 20 ? 0x40 : 0x24;
        try {
            // Settings.Global is only a best-effort mirror on non-Smartisan ROMs.
            // The committed private preference above remains authoritative.
            Settings.Global.putInt(context.getContentResolver(), "launcher_mode", mode);
            Settings.Global.putInt(context.getContentResolver(), "launcher_multi_block_mode", multiBlockMode);
            Settings.Global.putInt(context.getContentResolver(), "multi_block_mode", maintainedMultiBlockMode);
            Settings.Global.putInt(context.getContentResolver(), "launcher_grids_x", mode == 20 ? 4 : 3);
            Settings.Global.putInt(context.getContentResolver(), "launcher_grids_y", mode == 20 ? 5 : 4);
        } catch (Throwable ignored) {
        }
        migrateLauncherModeAndRestart(context, oldPageMode, pageMode);
    }

    private static int pageModeForLauncherCellCount(int cellCount) {
        try {
            Object value = Class.forName("com.smartisanos.launcher.data.Constants")
                    .getMethod("getPageModeFromMode", Integer.TYPE)
                    .invoke(null, cellCount);
            if (value instanceof Integer) {
                return ((Integer) value).intValue();
            }
        } catch (Throwable ignored) {
        }
        // Preserve the verified original mapping if reflection is unavailable.
        return cellCount == 20 ? 9 : 12;
    }

    /**
     * The stock launcher reads its base mode from Smartisan's privileged
     * Settings.Global provider. Other ROMs expose no value there, and some
     * devices leave a legacy 3 x 3 value behind. The port only offers 12 and
     * 20 cells, so preserve those explicit choices locally and ignore every
     * other system value.
     */
    public static int resolvePortLauncherMode(Context context, int systemMode) {
        if (context != null) {
            try {
                int saved = context.getSharedPreferences("com.smartisanos.launcher_prefs",
                        Context.MODE_PRIVATE).getInt("prefs_key_launcher_mode", -1);
                if (saved == 12 || saved == 20) {
                    return saved;
                }
            } catch (Throwable ignored) {
            }
        }
        return systemMode == 20 ? 20 : 12;
    }

    /** Keeps the original single/multi mode pair valid after device adaptation. */
    public static int resolvePortLauncherMultiMode(Context context, int systemMode,
            int adaptedBasePageMode) {
        boolean hasPortMode = false;
        if (context != null) {
            try {
                int saved = context.getSharedPreferences("com.smartisanos.launcher_prefs",
                        Context.MODE_PRIVATE).getInt("prefs_key_launcher_mode", -1);
                hasPortMode = saved == 12 || saved == 20;
            } catch (Throwable ignored) {
            }
        }
        if (!hasPortMode) {
            return systemMode;
        }
        if (adaptedBasePageMode == 4) {
            return 0x40;
        }
        if (adaptedBasePageMode == com.smartisanos.launcher.data.DesktopLabelMetrics.LEGACY_ENGINE_KEY_GRID_20) {
            return 0x50;
        }
        if (adaptedBasePageMode == 12) {
            return 0x30;
        }
        if (adaptedBasePageMode == 1) {
            return 0x24;
        }
        return systemMode;
    }

    public static void migrateLauncherModeAndRestart(final Context context,
                                                     final int oldPageMode,
                                                     final int newPageMode) {
        if (oldPageMode == newPageMode) {
            logOperation(context, "GRID_MIGRATION", "skip_same_mode=" + newPageMode);
            return;
        }
        try {
            Class<?> databaseHandler = Class.forName("com.smartisanos.launcher.data.A");
            java.lang.reflect.Field workerField = databaseHandler.getDeclaredField("mWorker");
            workerField.setAccessible(true);
            Handler worker = (Handler) workerField.get(null);
            if (worker == null) {
                throw new IllegalStateException("DatabaseHandler worker is null");
            }
            boolean posted = worker.post(new Runnable() {
                public void run() {
                    try {
                        Class<?> preferences = Class.forName("com.smartisanos.launcher.data.N");
                        Object instance = preferences.getMethod("getInstance").invoke(null);
                        preferences.getMethod("d", Context.class, Integer.TYPE)
                                .invoke(instance, context, newPageMode);
                        // Keep the original mode conversion intact.  On a
                        // 12 -> 20 change F.i only refreshes page metadata;
                        // it leaves every item in its existing board and cell.
                        // On a 20 -> 12 change it performs the stock splitter.
                        Class.forName("com.smartisanos.launcher.data.F")
                                .getMethod("i", Integer.TYPE, Integer.TYPE)
                                .invoke(null, oldPageMode, newPageMode);
                        logOperation(context, "GRID_MIGRATION", "complete old=" + oldPageMode
                                + ", new=" + newPageMode);
                    } catch (Throwable t) {
                        logOperation(context, "GRID_MIGRATION", "failed old=" + oldPageMode
                                + ", new=" + newPageMode + ", error=" + shortError(t));
                    }
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        public void run() {
                            restartLauncherAfterGridMigration(context);
                        }
                    });
                }
            });
            if (!posted) {
                throw new IllegalStateException("DatabaseHandler rejected migration");
            }
        } catch (Throwable t) {
            logOperation(context, "GRID_MIGRATION", "schedule_failed old=" + oldPageMode
                    + ", new=" + newPageMode + ", error=" + shortError(t));
            restartLauncherAfterGridMigration(context);
        }
    }

    /** Grid migration is complete; use the verified cold-scene fallback. */
    private static void restartLauncherAfterGridMigration(Context context) {
        int gridMode = readLauncherMode(context);
        if (!com.smartisanos.launcher.reload.LauncherColdReloadCoordinator
                .beginGridReload(context, gridMode)) {
            logOperation(context, "RESTART", "grid_transition_start_failed");
        }
    }

    private static void restartLauncher(final Context context) {
        markThemeReloadLoadingPending(context, "正在加载桌面...");
        if (reloadLauncherSceneInPlace(context)) {
            return;
        }
        // Last-resort path for devices where the active Launcher activity
        // cannot be reached.  Normal settings changes use the in-process
        // recreation above and never expose the underlying wallpaper.
        if (context instanceof Activity) {
            showRestartLoading((Activity) context);
        }
        scheduleLauncherRestart(context);
        if (context instanceof Activity) {
            logOperation(context, "RESTART", "process_rebirth_for_launcher_reload");
        } else {
            logOperation(context, "RESTART", "scheduled_process_rebirth_for_launcher_reload");
        }
        try {
            Process.killProcess(Process.myPid());
        } catch (Throwable ignored) {
            startLauncherFromForeground(context);
        }
    }

    /**
     * The launcher lives below the settings task in the same process. Mark the
     * original scene dirty and bring that activity forward so J.onResume() can
     * run its existing v -> J.Hv() configuration and PageView update chain on
     * the current EGL surface. Dismiss settings only after the next frame.
     */
    private static boolean reloadLauncherSceneInPlace(final Context context) {
        try {
            final Activity launcherActivity = activeLauncherActivity();
            if (launcherActivity == null) {
                logOperation(context, "RESTART", "fallback_no_launcher_activity");
                return false;
            }
            if (launcherActivity.isFinishing()) {
                logOperation(context, "RESTART", "fallback_launcher_finishing");
                return false;
            }
            final Activity settingsActivity = context instanceof Activity
                    && context != launcherActivity ? (Activity) context : null;
            synchronized (MaintainedLauncherSettingsHost.class) {
                sPendingReloadSettingsActivity = settingsActivity == null
                        ? null : new WeakReference<Activity>(settingsActivity);
                sDeferredLauncherActivity = new WeakReference<Activity>(launcherActivity);
                sLauncherFirstFrameReady = false;
                sDeferredLauncherTasksPosted = false;
        sLauncherPageTasksPosted = false;
                sLauncherFrameReportPending = true;
            }
            Class.forName("com.smartisanos.launcher.Aa")
                    .getMethod("p", Boolean.TYPE).invoke(null, Boolean.TRUE);
            showRestartLoading(launcherActivity, "正在加载桌面...", true);
            Intent intent = launcherActivityIntent(context);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            context.startActivity(intent);
            if (settingsActivity != null) {
                settingsActivity.overridePendingTransition(0, 0);
            }
            logOperation(context, "RESTART", "in_process_original_dirty_scene_reload");
            return true;
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to find active Launcher for in-process reload", error);
            logOperation(context, "RESTART", "fallback_launcher_lookup_failed error="
                    + shortError(error));
            return false;
        }
    }

    private static Activity activeLauncherActivity() {
        Activity activity = sDeferredLauncherActivity == null
                ? null : sDeferredLauncherActivity.get();
        if (isLauncherActivity(activity)) {
            return activity;
        }
        try {
            Object launcher = Class.forName("com.smartisanos.launcher.J")
                    .getMethod("getInstance").invoke(null);
            Object candidate = launcher == null ? null
                    : launcher.getClass().getMethod("getActivity").invoke(launcher);
            return candidate instanceof Activity && isLauncherActivity((Activity) candidate)
                    ? (Activity) candidate : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isLauncherActivity(Activity activity) {
        return activity != null
                && "com.smartisanos.launcher.Launcher".equals(activity.getClass().getName());
    }

    private static void fallbackToProcessRebirth(Context context) {
        scheduleLauncherRestart(context);
        logOperation(context, "RESTART", "exceptional_process_rebirth");
        try {
            Process.killProcess(Process.myPid());
        } catch (Throwable ignored) {
            startLauncherFromForeground(context);
        }
    }


    private static void markThemeReloadLoadingPending(Context context, String message) {
        if (context == null) {
            return;
        }
        if (message == null || message.length() == 0) {
            message = "正在加载桌面...";
        }
        try {
            context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(PREF_THEME_RELOAD_LOADING_PENDING, true)
                    .putString(PREF_THEME_RELOAD_LOADING_MESSAGE, message)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(PREF_THEME_RELOAD_LOADING_PENDING, true)
                    .putString(PREF_THEME_RELOAD_LOADING_MESSAGE, message)
                    .commit();
        } catch (Throwable ignored) {
        }
    }

    private static boolean consumeThemeReloadLoadingPending(Context context) {
        boolean pending = false;
        try {
            pending = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .getBoolean(PREF_THEME_RELOAD_LOADING_PENDING, false);
        } catch (Throwable ignored) {
        }
        if (!pending) {
            try {
                pending = context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                        .getBoolean(PREF_THEME_RELOAD_LOADING_PENDING, false);
            } catch (Throwable ignored) {
            }
        }
        return pending;
    }

    private static String themeReloadLoadingMessage(Context context) {
        String message = "";
        try {
            message = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .getString(PREF_THEME_RELOAD_LOADING_MESSAGE, "");
        } catch (Throwable ignored) {
        }
        if (message == null || message.length() == 0) {
            try {
                message = context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                        .getString(PREF_THEME_RELOAD_LOADING_MESSAGE, "");
            } catch (Throwable ignored) {
            }
        }
        return message == null || message.length() == 0 ? "正在加载桌面..." : message;
    }

    private static void clearThemeReloadLoadingPending(Context context) {
        try {
            context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(PREF_THEME_RELOAD_LOADING_PENDING, false)
                    .remove(PREF_THEME_RELOAD_LOADING_MESSAGE)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(PREF_THEME_RELOAD_LOADING_PENDING, false)
                    .remove(PREF_THEME_RELOAD_LOADING_MESSAGE)
                    .commit();
        } catch (Throwable ignored) {
        }
    }

    private static void reloadOriginalSettings(Context context) {
        try {
            Class<?> cls = Class.forName("com.smartisanos.launcher.data.O");
            Object instance = cls.getMethod("getInstance").invoke(null);
            cls.getMethod("init", Context.class).invoke(instance, context);
        } catch (Throwable ignored) {
        }
    }

    private static void notifyOriginalConfigChanged(String key) {
        try {
            Class<?> cls = Class.forName("com.smartisanos.launcher.ja");
            Object instance = cls.getMethod("getInstance").invoke(null);
            cls.getMethod("r", String.class).invoke(instance, key);
        } catch (Throwable ignored) {
        }
    }

    private static void applyShowAppName(boolean show) {
        try {
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            constants.getField("SHOW_APP_NAME").setBoolean(null, show);
        } catch (Throwable ignored) {
        }
        try {
            Object mainView = Class.forName("com.smartisanos.launcher.view.Eb")
                    .getMethod("getInstance").invoke(null);
            if (mainView != null) {
                Object multi = mainView.getClass().getMethod("Gh").invoke(mainView);
                if (multi != null) {
                    multi.getClass().getMethod("Mb", Boolean.TYPE).invoke(multi, show);
                }
                Object single = mainView.getClass().getMethod("Ih").invoke(mainView);
                if (single != null) {
                    single.getClass().getMethod("Mb", Boolean.TYPE).invoke(single, show);
                }
                Object page = mainView.getClass().getMethod("zh").invoke(mainView);
                if (page != null) {
                    page.getClass().getMethod("Na", Boolean.TYPE).invoke(page, show);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Object renderer = Class.forName("com.smartisanos.smengine.Ra")
                    .getMethod("getInstance").invoke(null);
            if (renderer != null) {
                renderer.getClass().getMethod("wt").invoke(renderer);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void scheduleLauncherRestart(Context context) {
        try {
            Intent intent = launcherHomeIntent(context);
            int flags = PendingIntent.FLAG_CANCEL_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }
            PendingIntent pendingIntent = PendingIntent.getActivity(context, 1001, intent, flags);
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                long trigger = android.os.SystemClock.elapsedRealtime() + 650L;
                if (Build.VERSION.SDK_INT >= 23) {
                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.ELAPSED_REALTIME_WAKEUP, trigger, pendingIntent);
                } else {
                    alarmManager.setExact(
                            AlarmManager.ELAPSED_REALTIME_WAKEUP, trigger, pendingIntent);
                }
            } else {
                context.startActivity(intent);
            }
        } catch (Throwable ignored) {
            startLauncherFromForeground(context);
        }
    }

    private static void cancelScheduledLauncherRestart(Context context) {
        try {
            Intent intent = launcherHomeIntent(context);
            int flags = PendingIntent.FLAG_NO_CREATE;
            if (Build.VERSION.SDK_INT >= 23) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }
            PendingIntent pendingIntent = PendingIntent.getActivity(context, 1001, intent, flags);
            if (pendingIntent == null) {
                return;
            }
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent);
            }
            pendingIntent.cancel();
            logOperation(context, "RESTART", "cancel_stale_launcher_restart_alarm");
        } catch (Throwable ignored) {
        }
    }

    private static void startLauncherFromForeground(Context context) {
        startLauncherFromForeground(context, false);
    }

    private static void startLauncherFromForeground(Context context, boolean themeTransition) {
        try {
            Context launchContext = context;
            if (context instanceof Activity) {
                Activity activity = (Activity) context;
                Intent intent = launcherActivityIntent(activity);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                markThemeSettingsExitRequested(activity);
                if (LauncherSettingsOverlayHost.finishForSettingsOperation(activity)) {
                    activity.startActivity(intent);
                    return;
                }
                activity.finish();
                int exitAnimation = themeTransition ? activity.getResources().getIdentifier(
                        "slide_down_out", "anim", activity.getPackageName()) : 0;
                try {
                    activity.overridePendingTransition(0, exitAnimation);
                } catch (Throwable ignored) {
                }
                if (themeTransition && exitAnimation != 0 && Build.VERSION.SDK_INT >= 16) {
                    try {
                        activity.startActivity(intent, android.app.ActivityOptions
                                .makeCustomAnimation(activity, 0, exitAnimation).toBundle());
                    } catch (RuntimeException animationError) {
                        Log.w(LOG_TAG, "THEME_HOME_ANIMATED_START_FAILED", animationError);
                        activity.startActivity(intent);
                    }
                } else {
                    activity.startActivity(intent);
                }
                try {
                    activity.overridePendingTransition(0, exitAnimation);
                } catch (Throwable ignored) {
                }
                return;
            }
            launchContext.startActivity(launcherHomeIntent(launchContext));
        } catch (Throwable error) {
            Log.w(LOG_TAG, "LAUNCHER_FOREGROUND_START_FAILED theme=" + themeTransition, error);
        }
    }

    private static boolean refreshLauncherWallpaperNow(final Context context) {
        applyWallpaperChange(context);
        return refreshLauncherWallpaperSurface();
    }

    private static void markWallpaperRefreshPending(Context context, boolean pending) {
        try {
            context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(PREF_WALLPAPER_REFRESH_PENDING, pending)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(PREF_WALLPAPER_REFRESH_PENDING, pending)
                    .commit();
        } catch (Throwable ignored) {
        }
    }

    public static void maybeRefreshLauncherWallpaper(Context context) {
        if (context == null) {
            return;
        }
        boolean pending = false;
        try {
            pending = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .getBoolean(PREF_WALLPAPER_REFRESH_PENDING, false);
        } catch (Throwable ignored) {
        }
        if (!pending) {
            try {
                pending = context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                        .getBoolean(PREF_WALLPAPER_REFRESH_PENDING, false);
            } catch (Throwable ignored) {
            }
        }
        if (!pending) {
            return;
        }
        String uri = selectedWallpaperUri(context);
        if (uri != null && uri.length() > 0) {
            syncLauncherWallpaperUri(context, uri);
            setLauncherWallpaperConstant(uri);
        }
        if (refreshLauncherWallpaperSurface()) {
            markWallpaperRefreshPending(context, false);
        }
    }

    /** Original Eb.lh() is TransWallpaper.changeWallpaper, not a PageView reload. */
    private static boolean refreshLauncherWallpaperSurface() {
        boolean refreshed = false;
        try {
            Object mainView = Class.forName("com.smartisanos.launcher.view.Eb")
                    .getMethod("getInstance").invoke(null);
            if (mainView != null) {
                mainView.getClass().getMethod("lh").invoke(mainView);
                refreshed = true;
            }
        } catch (Throwable ignored) {
        }
        try {
            Object renderer = Class.forName("com.smartisanos.smengine.Ra")
                    .getMethod("getInstance").invoke(null);
            if (renderer != null) {
                renderer.getClass().getMethod("wt").invoke(renderer);
            }
        } catch (Throwable ignored) {
        }
        return refreshed;
    }

    private static void setLauncherWallpaperConstant(String uri) {
        if (uri == null || uri.length() == 0) {
            return;
        }
        try {
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            constants.getField("sWallpaperUri").set(null, uri);
        } catch (Throwable ignored) {
        }
    }

    private static Intent launcherHomeIntent(Context context) {
        Intent intent = com.smartisanos.launcher.gesture.LauncherHomeCompat
                .createLauncherHomeIntent(context);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return intent;
    }

    private static Intent launcherActivityIntent(Context context) {
        Intent intent = new Intent();
        intent.setClassName(context.getPackageName(), "com.smartisanos.launcher.Launcher");
        return intent;
    }

    private static void finishSettingsTask(Activity activity) {
        if (LauncherSettingsOverlayHost.finishForSettingsOperation(activity)) return;
        try {
            activity.overridePendingTransition(0, 0);
        } catch (Throwable ignored) {
        }
        try {
            activity.finish();
        } catch (Throwable ignored) {
            try {
                activity.finish();
            } catch (Throwable ignoredAgain) {
            }
        }
    }

    static ThemeEntry[] allThemeEntries() {
        ThemeEntry[] entries = Arrays.copyOf(LOCAL_THEMES, LOCAL_THEMES.length + ONLINE_THEMES.length);
        System.arraycopy(ONLINE_THEMES, 0, entries, LOCAL_THEMES.length, ONLINE_THEMES.length);
        return entries;
    }

    static final class ThemeListState {
        final java.util.HashSet<String> installed = new java.util.HashSet<String>();
        final java.util.HashMap<String, int[]> downloads = new java.util.HashMap<String, int[]>();
        String currentThemeId;
        boolean fillThemeGrid;
        boolean hasActiveDownload;
    }

    private static ThemeListState loadThemeListState(Context context) {
        ThemeListState state = new ThemeListState();
        state.currentThemeId = currentTheme(context);
        state.fillThemeGrid = LauncherSettingBridge.readBool(
                context, LauncherSettingBridge.KEY_FILL_THEME_GRID, true);
        SharedPreferences downloads = context.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE);
        for (ThemeEntry entry : LOCAL_THEMES) state.installed.add(entry.pkg);
        for (ThemeEntry entry : ONLINE_THEMES) {
            if (packageInstalled(context, entry.pkg)) {
                state.installed.add(entry.pkg);
                continue;
            }
            long downloadId = downloads.getLong(entry.pkg, -1);
            if (downloadId == -1) continue;
            int[] progress = getDownloadProgress(context, downloadId);
            if (progress == null) continue;
            state.downloads.put(entry.pkg, progress);
            if (progress[0] == DownloadManager.STATUS_RUNNING
                    || progress[0] == DownloadManager.STATUS_PENDING) state.hasActiveDownload = true;
        }
        return state;
    }

    static List<ThemeEntry> themeEntriesFor(ThemeListState state, boolean local) {
        ArrayList<ThemeEntry> result = new ArrayList<ThemeEntry>();
        for (int i = 0; i < LOCAL_THEMES.length; i++) {
            if (local) {
                result.add(LOCAL_THEMES[i]);
            }
        }
        for (int i = 0; i < ONLINE_THEMES.length; i++) {
            ThemeEntry entry = ONLINE_THEMES[i];
            boolean installed = state.installed.contains(entry.pkg);
            if (local == installed) {
                result.add(entry);
            }
        }
        return result;
    }

    static int indexOf(ThemeEntry[] entries, ThemeEntry entry) {
        if (entry == null) {
            return 0;
        }
        for (int i = 0; i < entries.length; i++) {
            if (entries[i].id.equals(entry.id)) {
                return i;
            }
        }
        return 0;
    }

    static void bindThemeDots(final Activity activity, final SettingsResourceContext context,
                                      final Resources resources, final LinearLayout dots,
                                      final ThemeEntry[] entries, final int[] selected,
                                      final ImageView previewImg, final TextView btnOk,
                                      final View btnDownload, final View statusIcon) {
        dots.removeAllViews();
        final List<View> dotViews = new ArrayList<View>();
        final int layoutId = resources.getIdentifier("theme_color_dot_item", "layout", SETTINGS_PKG);
        LayoutInflater inflater = LayoutInflater.from(activity).cloneInContext(context);
        for (int i = 0; i < entries.length; i++) {
            final int index = i;
            View item = layoutId == 0 ? themeDotFallback(activity) : inflater.inflate(layoutId, dots, false);
            ImageView dot = (ImageView) byId(item, resources, "theme_color_dot");
            TextView name = (TextView) byId(item, resources, "theme_item_dot_name");
            if (dot != null) {
                Bitmap bitmap = assetBitmap(activity, "theme_preview/" + entries[i].id + "/dot.png");
                if (bitmap != null) {
                    dot.setImageBitmap(bitmap);
                }
            }
            if (name != null) {
                name.setText(i == 0
                        ? getString(resources, "current_theme_tag", "当前")
                        : themeDisplayName(resources, entries[i]));
            }
            item.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    selected[0] = index;
                    updateThemeDots(resources, dotViews, selected[0]);
                    updateThemeDetail(activity, resources, entries[selected[0]], previewImg, btnOk, btnDownload, statusIcon);
                }
            });
            dots.addView(item);
            dotViews.add(item);
        }
        updateThemeDots(resources, dotViews, selected[0]);
    }

    private static View themeDotFallback(Context context) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setLayoutParams(new LinearLayout.LayoutParams(dp(context, 58), dp(context, 80)));
        ImageView dot = new ImageView(context);
        dot.setLayoutParams(new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48)));
        TextView name = text(context, "", 10, 0xff777777, false);
        box.addView(dot);
        box.addView(name);
        return box;
    }

    private static void updateThemeDots(Resources resources, List<View> dotViews, int selected) {
        for (int i = 0; i < dotViews.size(); i++) {
            View selectedView = byId(dotViews.get(i), resources, "theme_color_dot_selected");
            if (selectedView != null) {
                selectedView.setVisibility(i == selected ? View.VISIBLE : View.INVISIBLE);
            }
        }
    }

    static void updateThemeDetail(final Activity activity, final Resources resources,
                                          final ThemeEntry entry, ImageView previewImg,
                                          final TextView btnOk, final View btnDownload, final View statusIcon) {
        if (entry == null) {
            return;
        }
        tagThemeDetailControl(btnOk, entry);
        tagThemeDetailControl(btnDownload, entry);
        tagThemeDetailControl(statusIcon, entry);
        if (previewImg != null) {
            requestThemeLargePreview(activity, resources, entry.id, previewImg);
        }
        final boolean installed = entry.local || packageInstalled(activity, entry.pkg);
        final boolean current = entry.id.equals(currentTheme(activity));
        
        long downloadId = activity.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE)
                .getLong(entry.pkg, -1);
        int downloadStatus = downloadId != -1 ? getDownloadStatus(activity, downloadId) : -1;
        final boolean downloaded = downloadStatus == DownloadManager.STATUS_SUCCESSFUL;
        final boolean downloading = downloadStatus == DownloadManager.STATUS_RUNNING || downloadStatus == DownloadManager.STATUS_PENDING;

        if (installed) {
            if (btnOk != null) {
                btnOk.setVisibility(View.VISIBLE);
                btnOk.setEnabled(!current);
                btnOk.setText(getString(resources, "theme_title_bar_btn_setup", "设定"));
                btnOk.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        applyTheme(activity, entry.id, entry.pkg, entry.name);
                    }
                });
            }
            if (btnDownload != null) {
                btnDownload.setVisibility(View.GONE);
            }
            if (statusIcon != null) {
                statusIcon.setVisibility(View.GONE);
                statusIcon.setOnClickListener(null);
            }
        } else if (downloaded) {
            if (btnOk != null) {
                btnOk.setVisibility(View.VISIBLE);
                btnOk.setEnabled(true);
                btnOk.setText("安装");
                final long finalDownloadId = downloadId;
                btnOk.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        installApk(activity, finalDownloadId, entry, btnOk, btnDownload, statusIcon);
                    }
                });
            }
            if (btnDownload != null) {
                btnDownload.setVisibility(View.GONE);
            }
            if (statusIcon != null) {
                statusIcon.setVisibility(View.GONE);
                statusIcon.setOnClickListener(null);
            }
        } else {
            if (btnOk != null) {
                btnOk.setVisibility(View.GONE);
            }
            if (downloading) {
                if (btnDownload != null) {
                    btnDownload.setVisibility(View.GONE);
                    btnDownload.setOnClickListener(null);
                }
                showMaintainedStatusIcon(resources, statusIcon, "btn_downloading", downloadProgressPercent(activity, downloadId), null);
            } else if (btnDownload != null) {
                btnDownload.setVisibility(View.VISIBLE);
                btnDownload.setEnabled(true);
                setText(btnDownload, "下载");
                if (statusIcon != null) {
                    statusIcon.setVisibility(View.GONE);
                    statusIcon.setOnClickListener(null);
                }
                btnDownload.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        long id = downloadTheme(activity, entry);
                        if (id >= 0) {
                            tagThemeDetailControl(btnDownload, entry);
                            tagThemeDetailControl(statusIcon, entry);
                            btnDownload.setVisibility(View.GONE);
                            showMaintainedStatusIcon(resources, statusIcon, "btn_loading", -1, null);
                            monitorThemeDownload(activity, id, entry, btnOk, btnDownload, statusIcon);
                        }
                    }
                });
            }
        }
    }

    private static void showRestartLoading(Activity activity) {
        showRestartLoading(activity, "正在重启桌面...", false);
    }

    private static void showRestartLoading(Activity activity, String message, boolean keepReference) {
        try {
            Class<?> dialogClass = Class.forName("smartisanos.app.SmartisanProgressDialog");
            Object dialog = dialogClass.getConstructor(Context.class).newInstance(activity);
            
            int drawableId = activity.getResources().getIdentifier("loading_progress", "drawable", activity.getPackageName());
            if (drawableId != 0) {
                dialogClass.getMethod("setIndeterminateDrawableResource", int.class).invoke(dialog, drawableId);
            }
            dialogClass.getMethod("setCancelable", boolean.class).invoke(dialog, false);
            dialogClass.getMethod("setCanceledOnTouchOutside", boolean.class).invoke(dialog, false);
            dialogClass.getMethod("setMessage", String.class).invoke(dialog, "");
            if (dialog instanceof Dialog) {
                com.smartisanos.launcher.reload.LoadingUiWindowCompat.apply((Dialog) dialog);
            }
            dialogClass.getMethod("show").invoke(dialog);
            if (dialog instanceof Dialog) {
                com.smartisanos.launcher.reload.LoadingUiWindowCompat.apply((Dialog) dialog);
            }
            if (keepReference && dialog instanceof Dialog) {
                sLauncherReloadDialog = (Dialog) dialog;
            }
        } catch (Throwable t) {
            try {
                tuneWindowForLoading(activity);
                RestartLoadingView loadingView = new RestartLoadingView(activity);
                activity.setContentView(loadingView);
                loadingView.start();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void tuneWindowForLoading(Activity activity) {
        com.smartisanos.launcher.reload.LoadingUiWindowCompat.apply(activity.getWindow());
    }

    private static final class RestartLoadingView extends View implements Runnable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Handler handler = new Handler(Looper.getMainLooper());
        private int frame;

        RestartLoadingView(Context context) {
            super(context);
            setBackgroundColor(Color.BLACK);
        }

        void start() {
            handler.removeCallbacks(this);
            handler.post(this);
        }

        public void run() {
            frame = (frame + 1) % 8;
            invalidate();
            handler.postDelayed(this, 120);
        }

        protected void onDetachedFromWindow() {
            handler.removeCallbacks(this);
            super.onDetachedFromWindow();
        }

        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float density = getResources().getDisplayMetrics().density;
            float panelW = Math.min(w * 0.78f, 430f * density);
            float panelH = Math.max(74f * density, h * 0.092f);
            float left = (w - panelW) * 0.5f;
            float top = Math.max(0f, (h - panelH) * 0.5f);
            rect.set(left, top, left + panelW, top + panelH);
            paint.setColor(0xff151b1d);
            canvas.drawRoundRect(rect, panelH * 0.5f, panelH * 0.5f, paint);

            float block = Math.max(8f * density, panelH * 0.13f);
            float gap = block * 0.33f;
            float startX = left + panelW * 0.1f;
            float startY = top + (panelH - (block * 3f + gap * 2f)) * 0.5f;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    int index = row * 3 + col;
                    int alpha = 170 + ((index + frame) % 4) * 20;
                    paint.setColor((alpha << 24) | 0x00eeeeee);
                    float x = startX + col * (block + gap);
                    float y = startY + row * (block + gap);
                    canvas.drawRoundRect(x, y, x + block, y + block, block * 0.12f, block * 0.12f, paint);
                }
            }
            canvas.save();
            paint.setColor(0xffeeeeee);
            float cx = startX + block * 1.15f;
            float cy = startY + block * 3.08f;
            canvas.rotate(22f + frame * 5f, cx, cy);
            canvas.drawRoundRect(cx - block * 0.45f, cy - block * 0.45f, cx + block * 0.45f, cy + block * 0.45f, block * 0.14f, block * 0.14f, paint);
            canvas.restore();
        }

    }

    private static boolean writeLauncherModePref(Context context, int mode) {
        try {
            return context.getSharedPreferences("com.smartisanos.launcher_prefs", 0)
                    .edit()
                    .putInt("prefs_key_launcher_mode", mode)
                    .commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void showConfirmDialog(final Activity activity, String title, String message, String negative, String positive, final View.OnClickListener positiveClick) {
        showConfirmDialog(activity, title, message, negative, positive, null, positiveClick, null);
    }

    static void showSharedConfirmDialog(final Activity activity, String title, String message,
            String negative, String positive, final View.OnClickListener positiveClick) {
        showConfirmDialog(activity, title, message, negative, positive, positiveClick);
    }

    static void showDialogWithNavigation(Dialog dialog) {
        applyNavigationBarToWindow(dialog.getContext(), dialog.getWindow());
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            View content = window.findViewById(android.R.id.content);
            trackSettingsAppearance(null, content, null, AppearanceSurface.DIALOG);
        }
        applyNavigationBarToWindow(dialog.getContext(), window);
    }

    static void showConfirmDialog(final Activity activity, String title, String message,
            String negative, String positive, final View.OnClickListener positiveClick,
            final Runnable dismissed) {
        showConfirmDialog(activity, title, message, negative, positive, null, positiveClick, dismissed);
    }

    static void showChoiceDialog(final Activity activity, String title, String message,
            String negative, String positive, final View.OnClickListener negativeClick,
            final View.OnClickListener positiveClick) {
        showConfirmDialog(activity, title, message, negative, positive,
                negativeClick, positiveClick, null);
    }

    static void showConfirmDialog(final Activity activity, String title, String message,
            String negative, String positive, final View.OnClickListener negativeClick,
            final View.OnClickListener positiveClick, final Runnable dismissed) {
        final Dialog dialog = new Dialog(activity);
        if (dismissed != null) {
            dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                public void onDismiss(DialogInterface dialogInterface) {
                    dismissed.run();
                }
            });
        }
        LinearLayout root = new LinearLayout(activity);
        prepareSmartisanDialogRoot(activity, root);

        TextView titleView = smartisanDialogTitle(activity, title);
        titleView.setGravity(Gravity.CENTER);
        root.addView(titleView, new LinearLayout.LayoutParams(-1, dp(activity, 53)));

        root.addView(smartisanDivider(activity), new LinearLayout.LayoutParams(-1, 1));

        TextView messageView = text(activity, message, 14, 0xff777777, false);
        messageView.setGravity(Gravity.LEFT | Gravity.TOP);
        messageView.setLineSpacing(dp(activity, 4), 1.08f);
        messageView.setPadding(dp(activity, 26), dp(activity, 20), dp(activity, 26), dp(activity, 20));
        boolean scrollMessage = message != null
                && (message.length() > 420 || message.split("\\n", -1).length > 12);
        if (scrollMessage) {
            ScrollView messageScroll = new ScrollView(activity);
            messageScroll.setFillViewport(false);
            messageScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            messageScroll.setVerticalScrollBarEnabled(true);
            messageScroll.addView(messageView, new ScrollView.LayoutParams(-1, -2));
            int maxHeight = Math.max(dp(activity, 260),
                    activity.getResources().getDisplayMetrics().heightPixels - dp(activity, 360));
            root.addView(messageScroll, new LinearLayout.LayoutParams(-1, maxHeight));
        } else {
            root.addView(messageView, new LinearLayout.LayoutParams(-1, -2));
        }

        root.addView(smartisanDivider(activity), new LinearLayout.LayoutParams(-1, 1));

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancel = smartisanDialogActionButton(activity, negative, false, -1);
        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dialog.dismiss();
                if (negativeClick != null) {
                    negativeClick.onClick(v);
                }
            }
        });
        TextView ok = smartisanDialogActionButton(activity, positive, true, 1);
        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dialog.dismiss();
                positiveClick.onClick(v);
            }
        });
        buttons.addView(cancel, new LinearLayout.LayoutParams(0, dp(activity, 47), 1.0f));
        buttons.addView(smartisanDivider(activity), new LinearLayout.LayoutParams(1, dp(activity, 47)));
        buttons.addView(ok, new LinearLayout.LayoutParams(0, dp(activity, 47), 1.0f));
        root.addView(buttons, new LinearLayout.LayoutParams(-1, dp(activity, 47)));

        setSmartisanDialogContent(dialog, root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
        }
        showDialogWithNavigation(dialog);
        Window shown = dialog.getWindow();
        if (shown != null) {
            int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
            int width = Math.min(dp(activity, 380), screenWidth - dp(activity, 32));
            shown.setLayout(width, -2);
        }
    }

    private static void cycleAnimation(Context context) {
        int current = readPageAnimation(context);
        int next = current == 0 ? 3 : (current == 3 ? 4 : (current == 4 ? 6 : 0));
        if (isTransparentThemeEnabled(context)) {
            next = 0;
        }
        writePageAnimation(context, next);
        SmartisanToast.show(context, "桌面翻页动画：" + animName(next), Toast.LENGTH_SHORT);
    }

    static void savePageAnimation(Activity activity, int value) {
        int target = isTransparentThemeEnabled(activity) ? 0 : value;
        writePageAnimation(activity, target);
        refreshPageAnimation(target);
        SmartisanToast.show(activity, "桌面翻页动画：" + animName(target), Toast.LENGTH_SHORT);
    }

    static void forceDefaultPageAnimation(Context context) {
        writePageAnimation(context, 0);
        refreshPageAnimation(0);
    }

    static int readPageAnimation(Context context) {
        if (isTransparentThemeEnabled(context)) {
            return 0;
        }
        try {
            return context.getSharedPreferences("com.smartisanos.launcher_prefs", 0)
                    .getInt("launcher_page_animation", readGlobal(context, "launcher_page_animation", 0));
        } catch (Throwable ignored) {
            return readGlobal(context, "launcher_page_animation", 0);
        }
    }

    private static void writePageAnimation(Context context, int value) {
        if (isTransparentThemeEnabled(context)) {
            value = 0;
        }
        try {
            context.getSharedPreferences("com.smartisanos.launcher_prefs", 0)
                    .edit()
                    .putInt("launcher_page_animation", value)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            if (Build.VERSION.SDK_INT < 23 || Settings.System.canWrite(context)) {
                Settings.System.putInt(context.getContentResolver(), "launcher_page_animation", value);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void refreshPageAnimation(int value) {
        try {
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            constants.getField("SCROLL_ANIMATION_TYPE").setInt(null, value);
        } catch (Throwable ignored) {
        }
        try {
            Class<?> cls = Class.forName("com.smartisanos.launcher.ja");
            Object instance = cls.getMethod("getInstance").invoke(null);
            cls.getMethod("r", String.class).invoke(instance, "launcher_page_animation");
        } catch (Throwable ignored) {
        }
        try {
            Class.forName("com.smartisanos.launcher.animations.a.n")
                    .getMethod("xe")
                    .invoke(null);
        } catch (Throwable ignored) {
        }
    }

    private static void handleThemeClick(Activity activity, ThemeEntry entry) {
        if (entry == null) {
            return;
        }
        if (entry.local || packageInstalled(activity, entry.pkg)) {
            applyTheme(activity, entry.id, entry.pkg, entry.name);
            return;
        }
        downloadTheme(activity, entry);
    }

    private static boolean packageInstalled(Context context, String pkg) {
        if (pkg == null || pkg.length() == 0 || context.getPackageName().equals(pkg)) {
            return true;
        }
        try {
            context.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void applyTheme(Activity activity, String id, String name) {
        applyTheme(activity, id, idToPackage(id), name);
    }

    private static void applyTheme(Activity activity, String id, String pkg, String name) {
        // The original renderer owns one pending or running theme transition.
        // Reject a second submission before changing the active theme or wallpaper.
        try {
            Class<?> handler = Class.forName("com.smartisanos.launcher.theme.t");
            Object transition = handler.getMethod("getInstance").invoke(null);
            if (Boolean.TRUE.equals(handler.getMethod("Xf").invoke(transition))
                    || Boolean.TRUE.equals(handler.getMethod("Wf").invoke(transition))) {
                Log.i(LOG_TAG, "THEME_SUBMISSION_BUSY theme=" + id);
                SmartisanToast.show(activity, "正在切换桌面主题，请稍后再试", Toast.LENGTH_SHORT);
                return;
            }
        } catch (ReflectiveOperationException error) {
            Log.w(LOG_TAG, "THEME_SUBMISSION_STATE_UNAVAILABLE", error);
            SmartisanToast.show(activity, "暂时无法切换桌面主题", Toast.LENGTH_SHORT);
            return;
        }
        invalidateThemeWallpaperSync();
        logOperation(activity, "ACTION", "apply_theme id=" + id + ", pkg=" + pkg + ", name=" + name
                + ", before=" + themeDiagnosticState(activity)
                + ", package_installed=" + packageInstalled(activity, pkg));
        sThemeChangeGuardUntilUptime = android.os.SystemClock.uptimeMillis() + 4000L;
        sPendingThemeLoadingThemeId = id;
        pkg = normalizeThemePackage(activity, id, pkg);
        if ("smartisan_theme_trans".equals(id)) {
            applyTransparentThemeSetting(activity, true, true);
            return;
        } else {
            // A regular theme selection must always remain on the original
            // ChangeThemeHandler path.  launcher_grid_theme is an overlay
            // state, not the requested theme identity; routing this branch
            // through the transparent-theme reload made a normal selection
            // show ReloadTransitionActivity whenever stale overlay state was
            // present.
            boolean transparentOverlayWasEnabled = isTransparentThemeEnabled(activity);
            writeTransparentModeSetting(activity, false);
            writeOriginalBoolIntSetting(activity, KEY_TRANSPARENT_WALLPAPER_BLUR, false);
            applyTransparentThemeRuntimeFlags(activity, false);
            if (transparentOverlayWasEnabled) {
                logOperation(activity, "THEME",
                        "normal_theme_cleared_transparent_overlay_without_cold_reload id=" + id);
            }
        }
        // The original ThemeManager/ChangeThemeHandler owns the normal path.
        // Only synthesize its pending message after that stack explicitly fails
        // to persist the selected theme.
        boolean originalApplied = applyThemeViaOriginalStack(activity, id, pkg);
        boolean fallbackQueued = false;
        if (!originalApplied) {
            storeThemeSelection(activity, id);
            fallbackQueued = queueThemeChangeForLauncher(activity, id);
        }
        logOperation(activity, "THEME", "dispatch id=" + id
                + ", original=" + originalApplied + ", fallback=" + fallbackQueued
                + ", after=" + themeDiagnosticState(activity));
        returnToLauncherForOriginalThemeTransition(activity);
    }

    private static void returnToLauncherForOriginalThemeTransition(final Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        View root = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (root == null) {
            submitThemeSnapshot(activity);
            startLauncherFromForeground(activity, true);
            return;
        }
        // ThemeItemActivity waits 100 ms after the original theme state is committed.
        // Its handler captures the transition image, finishes the settings page and returns HOME.
        new Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
            public void run() {
                if (activity.isFinishing()
                        || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
                    return;
                }
                submitThemeSnapshot(activity);
                startLauncherFromForeground(activity, true);
            }
        }, 100L);
    }

    public static Bitmap normalizeNotificationBadgeBitmap(Bitmap source) {
        // The original renderer already sizes the badge from the rendered text:
        // one digit is a circle and only multi-digit values become capsules.
        // Scaling the finished bitmap makes the one-digit badge oval.
        return source;
    }

    private static void restartLauncherForColdSceneChange(Activity activity, String reason) {
        clearPendingThemeMessages();
        markThemeReloadLoadingPending(activity, "正在加载桌面...");
        showRestartLoading(activity);
        scheduleLauncherRestart(activity);
        logOperation(activity, "RESTART", reason);
        finishSettingsTask(activity);
        try {
            Process.killProcess(Process.myPid());
        } catch (Throwable ignored) {
            startLauncherFromForeground(activity);
        }
    }

    private static void clearPendingThemeMessages() {
        try {
            Class<?> flow = Class.forName("com.smartisanos.launcher.a.r");
            flow.getField("sj").set(null, null);
        } catch (Throwable ignored) {
        }
        try {
            Object handler = Class.forName("com.smartisanos.launcher.Sa")
                    .getMethod("getHandler").invoke(null);
            if (handler instanceof Handler) {
                ((Handler) handler).removeMessages(0x12);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void refreshThemeRuntime(final Context context, final String id) {
        if (context == null) {
            return;
        }
        try {
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            constants.getMethod("initByTheme", Context.class).invoke(null, context);
            if ("smartisan_theme_aero".equals(id)) {
                constants.getField("isTransparentTheme").setBoolean(null, false);
                constants.getField("isTransWallpaperBlur").setBoolean(null, false);
            }
        } catch (Throwable ignored) {
        }
        reloadOriginalSettings(context);
        notifyOriginalConfigChanged("launcher_theme");
        notifyOriginalConfigChanged("launcher_theme_preview_res");
        notifyOriginalConfigChanged(KEY_TRANSPARENT_THEME_ENABLED);
        notifyOriginalConfigChanged(KEY_TRANSPARENT_WALLPAPER_BLUR);
        refreshLauncherThemeSurface(context);
    }

    private static void refreshLauncherThemeSurface(Context context) {
        try {
            Object mainView = Class.forName("com.smartisanos.launcher.view.Eb")
                    .getMethod("getInstance").invoke(null);
            if (mainView != null) {
                try {
                    mainView.getClass().getMethod("lh").invoke(mainView);
                } catch (Throwable ignored) {
                }
                try {
                    mainView.getClass().getMethod("Vh").invoke(mainView);
                } catch (Throwable ignored) {
                }
                try {
                    mainView.getClass().getMethod("oh").invoke(mainView);
                } catch (Throwable ignored) {
                }
                try {
                    mainView.getClass().getMethod("Z", Boolean.TYPE).invoke(mainView, Boolean.TRUE);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Object renderer = Class.forName("com.smartisanos.smengine.Ra")
                    .getMethod("getInstance").invoke(null);
            if (renderer != null) {
                renderer.getClass().getMethod("wt").invoke(renderer);
            }
        } catch (Throwable ignored) {
        }
        refreshLauncherWallpaperSurface();
    }

    private static boolean queueThemeChangeForLauncher(Context context, String id) {
        try {
            android.os.Message message = android.os.Message.obtain();
            message.what = 0x12;
            message.obj = id;
            message.arg1 = -5;
            Class<?> flow = Class.forName("com.smartisanos.launcher.a.r");
            flow.getField("sj").set(null, message);
            logOperation(context, "THEME_DISPATCH", "pending_message_set id=" + id);
            return true;
        } catch (Throwable ignored) {
            logOperation(context, "THEME_DISPATCH", "pending_message_failed id=" + id
                    + ", error=" + shortError(ignored));
            return false;
        }
    }

    private static void clearStalePendingThemeBeforeUnlock() {
        if (android.os.SystemClock.uptimeMillis() < sThemeChangeGuardUntilUptime) return;
        try {
            Class<?> flow = Class.forName("com.smartisanos.launcher.a.r");
            Object pending = flow.getField("sj").get(null);
            if (pending instanceof android.os.Message) {
                Object id = ((android.os.Message) pending).obj;
                flow.getField("sj").set(null, null);
                android.util.Log.w(LOG_TAG, "cleared stale theme message before unlock id=" + id);
            }
        } catch (Throwable error) {
            android.util.Log.w(LOG_TAG, "unable to clear stale theme message before unlock", error);
        }
    }

    private static boolean applyThemeViaOriginalStack(Activity activity, String id, String pkg) {
        boolean stored = false;
        Object theme = null;
        try {
            Class<?> manager = Class.forName("com.smartisanos.launcher.theme.X");
            if ("smartisan_theme_black".equals(id)) {
                theme = manager.getMethod("X", Context.class).invoke(null, activity);
                pkg = themePackage(theme, pkg);
            } else {
                theme = manager.getMethod("k", Context.class, String.class).invoke(null, activity, pkg);
            }
            if (theme == null) {
                theme = manager.getMethod("fa", String.class).invoke(null, id);
                pkg = themePackage(theme, pkg);
            }
            Object result = manager.getMethod("ja", String.class).invoke(null, pkg + ":" + id);
            stored = Boolean.TRUE.equals(result);
        } catch (Throwable ignored) {
        }
        if (!stored) {
            return false;
        }
        boolean registered = false;
        try {
            Class<?> require = Class.forName("com.smartisanos.launcher.theme.ChangeThemeHandler$RequireChangeFrom");
            Object setting = Enum.valueOf((Class<Enum>) require.asSubclass(Enum.class), "SETTING");
            Class<?> handler = Class.forName("com.smartisanos.launcher.theme.t");
            Object transition = handler.getMethod("getInstance").invoke(null);
            handler.getMethod("a", require).invoke(transition, setting);
            registered = true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(LOG_TAG, "THEME_SETTING_REGISTRATION_FAILED id=" + id, error);
        }
        try {
            Class<?> settings = Class.forName("com.smartisanos.launcher.data.O");
            settings.getMethod("a", android.content.ContentResolver.class, String.class)
                    .invoke(null, activity.getContentResolver(), id);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(LOG_TAG, "THEME_SETTING_WRITE_FAILED id=" + id, error);
            if (registered) storeThemeSelection(activity, id);
        }
        try {
            Class<?> proxy = Class.forName("com.smartisanos.launcher.ja");
            Object instance = proxy.getMethod("getInstance").invoke(null);
            proxy.getMethod("l", Boolean.TYPE).invoke(instance, false);
        } catch (Throwable ignored) {
        }
        if (registered) {
            scheduleThemeTransitionWatchdog(activity.getApplicationContext(), id);
        }
        return registered;
    }

    private static volatile int sThemeWatchdogGeneration;

    private static void scheduleThemeTransitionWatchdog(final Context appContext, final String targetId) {
        if (appContext == null) return;
        final int generation = ++sThemeWatchdogGeneration;
        final Handler mainHandler = new Handler(Looper.getMainLooper());
        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (generation != sThemeWatchdogGeneration) return;
                int state = queryThemeTransitionState();
                if (state == 0) return;
                if ((state & 1) != 0 && (state & 2) == 0) {
                    Log.w(LOG_TAG, "THEME_WATCHDOG_RETRY_PENDING id=" + targetId);
                    try {
                        Class<?> proxy = Class.forName("com.smartisanos.launcher.J");
                        Object instance = proxy.getMethod("getInstance").invoke(null);
                        if (instance != null) {
                            proxy.getMethod("resumePendingSettingsTheme").invoke(instance);
                        }
                    } catch (Throwable error) {
                        Log.w(LOG_TAG, "THEME_WATCHDOG_RETRY_FAILED id=" + targetId, error);
                    }
                }
                mainHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (generation != sThemeWatchdogGeneration) return;
                        int finalState = queryThemeTransitionState();
                        if (finalState == 0) return;
                        Log.w(LOG_TAG, "THEME_WATCHDOG_RECOVERY id=" + targetId
                                + " state=" + finalState);
                        com.smartisanos.launcher.reload.LauncherColdReloadCoordinator
                                .beginThemeReload(appContext, false);
                    }
                }, 4500L);
            }
        }, 1800L);
    }

    /** Bit 1: pending SETTING request; Bit 2: transition animation running. */
    private static int queryThemeTransitionState() {
        try {
            Class<?> handler = Class.forName("com.smartisanos.launcher.theme.t");
            Object transition = handler.getMethod("getInstance").invoke(null);
            if (transition == null) return 0;
            boolean pending = Boolean.TRUE.equals(handler.getMethod("bg").invoke(transition));
            boolean running = Boolean.TRUE.equals(handler.getMethod("Wf").invoke(transition));
            return (pending ? 1 : 0) | (running ? 2 : 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void storeThemeSelection(Context context, String id) {
        try {
            SharedPreferences.Editor editor = context.getSharedPreferences("com.smartisanos.launcher_prefs", 0).edit();
            editor.putString("launcher_theme", id);
            editor.remove("launcher_theme_preview_res");
            editor.commit();
        } catch (Throwable ignored) {
        }
        try {
            context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putString("launcher_theme", id)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            if (Build.VERSION.SDK_INT < 23 || Settings.System.canWrite(context)) {
                Settings.System.putString(context.getContentResolver(), "launcher_theme", id);
                Settings.System.putString(context.getContentResolver(), "launcher_theme_preview_res", null);
            }
        } catch (Throwable ignored) {
        }
        try {
            Settings.Global.putString(context.getContentResolver(), "launcher_theme", id);
            Settings.Global.putString(context.getContentResolver(), "launcher_theme_preview_res", null);
        } catch (Throwable ignored) {
        }
    }

    private static String normalizeThemePackage(Context context, String id, String pkg) {
        if ("smartisan_theme_black".equals(id)) {
            return context.getPackageName();
        }
        return pkg;
    }

    private static String themePackage(Object theme, String fallback) {
        if (theme == null) {
            return fallback;
        }
        try {
            Object value = theme.getClass().getField("mPackage").get(theme);
            if (value instanceof String && ((String) value).length() > 0) {
                return (String) value;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static void submitThemeSnapshot(Activity activity) {
        try {
            Class<?> handler = Class.forName("com.smartisanos.launcher.theme.t");
            Object handlerInstance = handler.getMethod("getInstance").invoke(null);
            Bitmap shot = captureForThemeAnimation(activity);
            if (handlerInstance != null && shot != null) {
                handler.getMethod("f", Bitmap.class).invoke(handlerInstance, shot);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isLauncherReadyForThemeAnimation() {
        try {
            Class<?> mainViewClass = Class.forName("com.smartisanos.launcher.view.Eb");
            Object mainView = mainViewClass.getMethod("getInstance").invoke(null);
            if (mainView == null) {
                return false;
            }
            Object currentPages = mainViewClass.getMethod("Gh").invoke(mainView);
            if (currentPages == null) {
                return false;
            }
            Object pagesReady = currentPages.getClass().getMethod("Am").invoke(currentPages);
            if (!Boolean.TRUE.equals(pagesReady)) {
                return false;
            }
            Object windowPages = mainViewClass.getMethod("Ih").invoke(mainView);
            if (windowPages == null) {
                return false;
            }
            Object currentPage = windowPages.getClass().getMethod("Wq").invoke(windowPages);
            return currentPage != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Bitmap captureForThemeAnimation(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            decor.setDrawingCacheEnabled(true);
            decor.buildDrawingCache();
            Bitmap cache = decor.getDrawingCache();
            Bitmap result = cache == null ? null : Bitmap.createBitmap(cache);
            decor.setDrawingCacheEnabled(false);
            return result;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void showThemeChanging(Activity activity) {
        try {
            Class<?> dialogClass = Class.forName("smartisanos.app.SmartisanProgressDialog");
            Object dialog = dialogClass.getConstructor(Context.class).newInstance(activity);
            dialogClass.getMethod("setCancelable", boolean.class).invoke(dialog, false);
            dialogClass.getMethod("setCanceledOnTouchOutside", boolean.class).invoke(dialog, false);
            dialogClass.getMethod("setMessage", String.class).invoke(dialog, "正在加载主题");
            dialogClass.getMethod("show").invoke(dialog);
        } catch (Throwable t) {
            SmartisanToast.show(activity, "正在加载主题", Toast.LENGTH_SHORT);
        }
    }

    private static String idToPackage(String id) {
        for (int i = 0; i < LOCAL_THEMES.length; i++) {
            if (LOCAL_THEMES[i].id.equals(id)) return LOCAL_THEMES[i].pkg;
        }
        for (int i = 0; i < ONLINE_THEMES.length; i++) {
            if (ONLINE_THEMES[i].id.equals(id)) return ONLINE_THEMES[i].pkg;
        }
        return idToPackageName(id);
    }

    private static String idToPackageName(String id) {
        if (id == null || id.length() == 0) {
            return "";
        }
        if (id.startsWith("Literary")) {
            return "com.smartisanos.launcher.theme." + id;
        }
        String prefix = "smartisan_theme_";
        if (id.startsWith(prefix)) {
            return "com.smartisanos.launcher.theme." + id.substring(prefix.length()).replace("_", "");
        }
        return id;
    }

    private static int getDownloadStatus(Context context, long downloadId) {
        DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager == null) return -1;
        Cursor cursor = null;
        try {
            cursor = manager.query(new DownloadManager.Query().setFilterById(downloadId));
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
            }
        } catch (Throwable ignored) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return -1;
    }

    private static int[] getDownloadProgress(Context context, long downloadId) {
        DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager == null) return null;
        Cursor cursor = null;
        try {
            cursor = manager.query(new DownloadManager.Query().setFilterById(downloadId));
            if (cursor != null && cursor.moveToFirst()) {
                int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                int downloaded = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                int total = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                return new int[]{status, downloaded, total};
            }
        } catch (Throwable ignored) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    private static CachedUpdateDownload cachedUpdateDownload(
            Context context, String tag, String apkName, String expectedSha256) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE);
            long id = prefs.getLong(PREF_UPDATE_DOWNLOAD_ID, -1);
            if (id == -1) {
                return null;
            }
            String savedTag = prefs.getString(PREF_UPDATE_DOWNLOAD_ID + ".tag", "");
            String savedName = prefs.getString(PREF_UPDATE_DOWNLOAD_ID + ".name", "");
            String savedSha256 = prefs.getString(PREF_UPDATE_DOWNLOAD_ID + ".sha256", "");
            if (expectedSha256 == null || !expectedSha256.equalsIgnoreCase(savedSha256)) return null;
            if (tag != null && tag.length() > 0 && savedTag != null && savedTag.length() > 0
                    && !tag.equals(savedTag)) {
                return null;
            }
            if (apkName != null && apkName.length() > 0 && savedName != null && savedName.length() > 0
                    && !apkName.equals(savedName)) {
                return null;
            }
            int status = getDownloadStatus(context, id);
            if (status == DownloadManager.STATUS_SUCCESSFUL
                    || status == DownloadManager.STATUS_RUNNING
                    || status == DownloadManager.STATUS_PENDING) {
                return new CachedUpdateDownload(id, status);
            }
            if (status == DownloadManager.STATUS_FAILED || status == -1) {
                clearCachedUpdateDownload(context, id);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void clearCachedUpdateDownload(Context context, long downloadId) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE);
            prefs.edit()
                    .remove(PREF_UPDATE_DOWNLOAD_ID)
                    .remove(PREF_UPDATE_DOWNLOAD_ID + ".path")
                    .remove(PREF_UPDATE_DOWNLOAD_ID + ".url")
                    .remove(PREF_UPDATE_DOWNLOAD_ID + ".tag")
                    .remove(PREF_UPDATE_DOWNLOAD_ID + ".name")
                    .remove(PREF_UPDATE_DOWNLOAD_ID + ".sha256")
                    .remove(String.valueOf(downloadId))
                    .remove(String.valueOf(downloadId) + ".path")
                    .commit();
        } catch (Throwable ignored) {
        }
    }

    private static void installApk(Activity activity, long downloadId) {
        installApk(activity, downloadId, null, null, null, null);
    }

    private static void installApk(final Activity activity, long downloadId, final ThemeEntry entry,
                                   final TextView btnOk, final View btnDownload, final View statusIcon) {
        DownloadManager manager = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager == null) return;
        Uri uri = manager.getUriForDownloadedFile(downloadId);
        if (uri == null) {
            String path = findDownloadedThemePath(activity, downloadId);
            if (path != null) {
                disableFileUriDeath();
                uri = Uri.fromFile(new File(path));
            }
        }
        if (uri == null) {
            SmartisanToast.show(activity, "未找到下载的安装包，请重新下载", Toast.LENGTH_SHORT);
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            activity.startActivity(intent);
            if (entry != null) {
                monitorThemeInstall(activity, entry, btnOk, btnDownload, statusIcon, 0);
            }
        } catch (Throwable t) {
            SmartisanToast.show(activity, "无法拉起安装程序: " + t.getMessage(), Toast.LENGTH_LONG);
        }
    }

    private static long downloadTheme(Activity activity, ThemeEntry entry) {
        if (!requireLauncherNetwork(activity)) return -1;
        String url = THEME_DOWNLOAD_BASE + entry.pkg + ".apk";
        try {
            if (!ensureDownloadPermission(activity)) {
                return -1;
            }
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setTitle(entry.name);
            request.setDescription("锤子桌面主题");
            request.setMimeType("application/vnd.android.package-archive");
            File out = themeDownloadFile(entry);
            try {
                File parent = out.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                if (out.exists()) {
                    out.delete();
                }
                request.setDestinationUri(Uri.fromFile(out));
            } catch (Throwable ignored) {
            }
            try {
                request.allowScanningByMediaScanner();
            } catch (Throwable ignored) {
            }
            if (Build.VERSION.SDK_INT >= 11) {
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            }
            DownloadManager manager = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
            if (manager == null) {
                throw new IllegalStateException("DownloadManager unavailable");
            }
            long id = LauncherNetworkPolicy.enqueue(manager, request);
            activity.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(entry.pkg, id)
                    .putString(entry.pkg + ".path", out.getAbsolutePath())
                    .putLong(String.valueOf(id), id)
                    .putString(String.valueOf(id) + ".path", out.getAbsolutePath())
                    .commit();
            SmartisanToast.show(activity, "已开始下载：" + entry.name, Toast.LENGTH_SHORT);
            return id;
        } catch (Throwable t) {
            if (!LauncherNetworkPolicy.isEnabled()) return -1;
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Throwable ignored) {
                SmartisanToast.show(activity, "无法打开主题下载地址", Toast.LENGTH_SHORT);
            }
            return -1;
        }
    }

    private static void monitorThemeDownload(final Activity activity, final long downloadId,
                                             final ThemeEntry entry, final TextView btnOk,
                                             final View btnDownload, final View statusIcon) {
        final Handler handler = new Handler(Looper.getMainLooper());
        handler.post(new Runnable() {
            public void run() {
                if (!isThemeDetailControlCurrent(statusIcon, entry)
                        || !isThemeDetailControlCurrent(btnDownload, entry)
                        || !isThemeDetailControlCurrent(btnOk, entry)) {
                    return;
                }
                DownloadManager manager = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
                if (manager == null) {
                    if (btnDownload != null) btnDownload.setEnabled(true);
                    SmartisanToast.show(activity, "系统下载服务不可用", Toast.LENGTH_SHORT);
                    return;
                }
                Cursor cursor = null;
                try {
                    cursor = manager.query(new DownloadManager.Query().setFilterById(downloadId));
                    if (cursor == null || !cursor.moveToFirst()) {
                        clearThemeDownloadRecord(activity, entry);
                        if (btnDownload != null) btnDownload.setEnabled(true);
                        SmartisanToast.show(activity, "下载任务已失效，请重新下载", Toast.LENGTH_SHORT);
                        updateThemeDetail(activity, getMaintainedResources(activity), entry, null,
                                btnOk, btnDownload, statusIcon);
                        return;
                    }
                    int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                    int downloaded = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                    int total = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        SmartisanToast.showCrossApp(activity, entry.name + " 下载完成，正在启动安装...", Toast.LENGTH_LONG);
                        installApk(activity, downloadId, entry, btnOk, btnDownload, statusIcon);
                        if (btnDownload != null) {
                            btnDownload.setEnabled(true);
                        }
                        if (isThemeDetailControlCurrent(statusIcon, entry)) {
                            updateThemeDetail(activity, getMaintainedResources(activity), entry, null, btnOk, btnDownload, statusIcon);
                        }
                        return;
                    }
                    if (status == DownloadManager.STATUS_FAILED) {
                        SmartisanToast.show(activity, entry.name + " 下载失败", Toast.LENGTH_SHORT);
                        if (btnDownload != null) {
                            btnDownload.setEnabled(true);
                        }
                        return;
                    }
                    if (total > 0) {
                        int percent = Math.max(1, Math.min(99, downloaded * 100 / total));
                        showMaintainedStatusIcon(getMaintainedResources(activity), statusIcon, "btn_downloading", percent, null);
                    } else {
                        showMaintainedStatusIcon(getMaintainedResources(activity), statusIcon, "btn_loading", -1, null);
                    }
                } catch (Throwable error) {
                    Log.w(LOG_TAG, "THEME_DOWNLOAD_QUERY_FAILED", error);
                    if (btnDownload != null) btnDownload.setEnabled(true);
                    SmartisanToast.show(activity, "无法读取下载状态，请重试", Toast.LENGTH_SHORT);
                    return;
                } finally {
                    if (cursor != null) {
                        cursor.close();
                    }
                }
                handler.postDelayed(this, 1500);
            }
        });
    }

    private static File themeDownloadFile(ThemeEntry entry) {
        return new File(android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS), entry.pkg + ".apk");
    }

    private static void monitorThemeInstall(final Activity activity, final ThemeEntry entry,
                                            final TextView btnOk, final View btnDownload, final View statusIcon,
                                            final int count) {
        if (entry == null || count > 30) {
            return;
        }
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            public void run() {
                if (!isThemeDetailControlCurrent(statusIcon, entry)
                        || !isThemeDetailControlCurrent(btnDownload, entry)
                        || !isThemeDetailControlCurrent(btnOk, entry)) {
                    return;
                }
                if (packageInstalled(activity, entry.pkg)) {
                    SmartisanToast.show(activity, "已安装：" + entry.name, Toast.LENGTH_SHORT);
                    clearThemeDownloadRecord(activity, entry);
                    updateThemeDetail(activity, getMaintainedResources(activity), entry, null, btnOk, btnDownload, statusIcon);
                } else {
                    monitorThemeInstall(activity, entry, btnOk, btnDownload, statusIcon, count + 1);
                }
            }
        }, 1000);
    }

    private static void clearThemeDownloadRecord(Context context, ThemeEntry entry) {
        if (entry == null) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE);
        long downloadId = prefs.getLong(entry.pkg, -1);
        SharedPreferences.Editor editor = prefs.edit()
                .remove(entry.pkg)
                .remove(entry.pkg + ".path");
        if (downloadId != -1) {
            editor.remove(String.valueOf(downloadId))
                    .remove(String.valueOf(downloadId) + ".path");
        }
        editor.commit();
    }

    private static boolean ensureDownloadPermission(Activity activity) {
        if (Build.VERSION.SDK_INT < 23 || Build.VERSION.SDK_INT >= 30) {
            return true;
        }
        try {
            if (activity.checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE")
                    == PackageManager.PERMISSION_GRANTED) {
                return true;
            }
            onSettingsExternalLaunch(activity);
            activity.requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 2301);
            SmartisanToast.showCrossApp(activity, "请允许存储权限后再次下载主题", Toast.LENGTH_SHORT);
            return false;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static String findDownloadedThemePath(Context context, long downloadId) {
        SharedPreferences prefs = context.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE);
        String path = prefs.getString(String.valueOf(downloadId) + ".path", null);
        if (path != null && new File(path).exists()) {
            return path;
        }
        for (ThemeEntry entry : allThemeEntries()) {
            long id = prefs.getLong(entry.pkg, -1);
            if (id == downloadId) {
                path = prefs.getString(entry.pkg + ".path", null);
                if (path != null && new File(path).exists()) {
                    return path;
                }
                File file = themeDownloadFile(entry);
                if (file.exists()) {
                    return file.getAbsolutePath();
                }
            }
        }
        return null;
    }

    private static int downloadProgressPercent(Context context, long downloadId) {
        int[] progress = getDownloadProgress(context, downloadId);
        if (progress != null && progress[2] > 0) {
            return Math.max(1, Math.min(99, progress[1] * 100 / progress[2]));
        }
        return -1;
    }

    private static void showMaintainedStatusIcon(Resources resources, View statusIcon, String drawableName,
                                                 int progress, View.OnClickListener listener) {
        if (statusIcon == null) {
            return;
        }
        statusIcon.setVisibility(View.VISIBLE);
        statusIcon.setOnClickListener(listener);
        int drawableId = drawable(resources, drawableName);
        if (drawableId != 0) {
            try {
                statusIcon.getClass().getMethod("setStatusImageAndProgress", Integer.TYPE, Integer.TYPE)
                        .invoke(statusIcon, drawableId, progress);
            } catch (Throwable ignored) {
            }
        }
        statusIcon.setContentDescription(progress >= 0 ? "下载中 " + progress + "%" : "下载中");
    }

    private static void setDownloadButtonText(Context context, View button, long downloadId, boolean downloading) {
        if (downloadId == -1 || !downloading) {
            setText(button, "下载");
            return;
        }
        int[] progress = getDownloadProgress(context, downloadId);
        if (progress != null && progress[2] > 0) {
            int percent = Math.max(1, Math.min(99, progress[1] * 100 / progress[2]));
            setText(button, "下载中 " + percent + "%");
        } else {
            setText(button, "下载中");
        }
    }

    static void setText(View view, String text) {
        if (view instanceof TextView) {
            ((TextView) view).setText(text);
        } else if (view instanceof LinearLayout) {
            LinearLayout layout = (LinearLayout) view;
            for (int i = 0; i < layout.getChildCount(); i++) {
                View child = layout.getChildAt(i);
                if (child instanceof ImageView) {
                    child.setVisibility(View.VISIBLE);
                } else if (child instanceof TextView) {
                    ((TextView) child).setText(text);
                }
            }
            view.setContentDescription(text);
        }
    }

    private static void disableFileUriDeath() {
        try {
            Class<?> cls = Class.forName("android.os.StrictMode");
            cls.getMethod("disableDeathOnFileUriExposure").invoke(null);
        } catch (Throwable ignored) {
        }
    }

    static Resources getMaintainedResources(Activity activity) {
        try {
            return createSettingsContext(activity).getResources();
        } catch (Throwable ignored) {
            return activity.getResources();
        }
    }

    private static String animName(int value) {
        if (value == 3) return "立体翻转";
        if (value == 4) return "百叶窗";
        if (value == 6) return "切牌";
        return "默认动画";
    }

    static void showDefaultHomeOptions(final Activity activity) {
        showDefaultHomePage(activity, true);
    }

    static Dialog showSmartisanProgressDialog(Activity activity, String message) {
        try {
            Class<?> dialogClass = Class.forName("smartisanos.app.SmartisanProgressDialog");
            Object value = dialogClass.getConstructor(Context.class).newInstance(activity);
            int drawableId = activity.getResources().getIdentifier(
                    "loading_progress", "drawable", activity.getPackageName());
            if (drawableId != 0) {
                dialogClass.getMethod("setIndeterminateDrawableResource", int.class)
                        .invoke(value, drawableId);
            }
            dialogClass.getMethod("setCancelable", boolean.class).invoke(value, false);
            dialogClass.getMethod("setCanceledOnTouchOutside", boolean.class).invoke(value, false);
            dialogClass.getMethod("setMessage", String.class).invoke(value, message);
            if (value instanceof Dialog) {
                applyNavigationBarToWindow(activity, ((Dialog) value).getWindow());
            }
            dialogClass.getMethod("show").invoke(value);
            if (value instanceof Dialog) {
                applyNavigationBarToWindow(activity, ((Dialog) value).getWindow());
            }
            return value instanceof Dialog ? (Dialog) value : null;
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to show Smartisan progress dialog", error);
            return null;
        }
    }

    /** Reads Android's aggregate foreground time when the ROM grants launcher usage access. */
    private static HashMap<String, Long> readUsageForegroundTimes(Context context) {
        HashMap<String, Long> result = new HashMap<String, Long>();
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            return result;
        }
        try {
            Object service = context.getSystemService(Context.USAGE_STATS_SERVICE);
            if (!(service instanceof UsageStatsManager)) {
                return result;
            }
            long end = System.currentTimeMillis();
            long begin = end - 30L * 24L * 60L * 60L * 1000L;
            java.util.Map<String, UsageStats> stats = ((UsageStatsManager) service)
                    .queryAndAggregateUsageStats(begin, end);
            if (stats == null) {
                return result;
            }
            for (java.util.Map.Entry<String, UsageStats> item : stats.entrySet()) {
                UsageStats stat = item.getValue();
                if (item.getKey() != null && stat != null) {
                    result.put(item.getKey(), Long.valueOf(stat.getTotalTimeInForeground()));
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    private static long usageForegroundTime(HashMap<String, Long> usageForegroundTimes,
                                            String packageName) {
        Long value = usageForegroundTimes.get(packageName);
        return value == null ? 0L : value.longValue();
    }

    static void dismissDialog(Dialog dialog) {
        if (dialog == null) return;
        try {
            if (dialog.isShowing()) dialog.dismiss();
        } catch (Throwable ignored) {
        }
    }

    static boolean canShowDialog(Activity activity) {
        return activity != null && !activity.isFinishing()
                && (Build.VERSION.SDK_INT < 17 || !activity.isDestroyed());
    }


    private static boolean startAction(Activity activity, String action) {
        try {
            activity.startActivity(new Intent(action));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static int readLauncherMode(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences("com.smartisanos.launcher_prefs", 0);
            int mode = prefs.getInt("prefs_key_launcher_mode", -1);
            if (mode == 20 || mode == 12) {
                return mode;
            }
        } catch (Throwable ignored) {
        }
        int global = readGlobal(context, "launcher_mode", 12);
        return global == 20 ? 20 : 12;
    }

    private static int readGlobal(Context context, String key, int def) {
        if ("launcher_page_animation".equals(key)) {
            int globalValue = def;
            try {
                globalValue = Settings.Global.getInt(context.getContentResolver(), key, def);
            } catch (Throwable ignored) {
            }
            try {
                return context.getSharedPreferences("com.smartisanos.launcher_prefs", 0)
                        .getInt(key, globalValue);
            } catch (Throwable ignored) {
                return globalValue;
            }
        }
        try {
            return Settings.Global.getInt(context.getContentResolver(), key, def);
        } catch (Throwable e) {
            return def;
        }
    }

    static boolean readSystemBool(Context context, String key, boolean def) {
        return LauncherSettingBridge.readBool(context, key, def);
    }

    static void clickToast(Context context, Resources resources, View root, String idName, String message) {
        click(context, resources, root, idName, toastClick(context, message));
    }

    private static final String UPDATE_BADGE_PREFS = "launcher_update_badge";
    private static final String UPDATE_BADGE_VERSION = "latest_installable_version";
    private static final long UPDATE_BADGE_INTERVAL_MS = 24 * 60 * 60 * 1000L;
    private static final long UPDATE_BADGE_RETRY_MS = 15 * 60 * 1000L;
    private static final String UPDATE_BADGE_LAST_CHECK = "last_check_at_ms";
    private static final String UPDATE_BADGE_LAST_CHECK_SUCCEEDED = "last_check_succeeded";
    private static final long UPDATE_BADGE_START_DELAY_MS = 15_000L;
    private static WeakReference<View> sUpdateBadgeView = new WeakReference<>(null);
    private static final Handler UPDATE_BADGE_HANDLER = new Handler(Looper.getMainLooper());
    private static Runnable sUpdateBadgePoll;
    private static long sUpdateCheckId;

    static void bindUpdateBadge(Activity activity, View versionView) {
        if (!(versionView instanceof TextView)) return;
        sUpdateBadgeView = new WeakReference<>(versionView);
        renderUpdateBadge(activity);
        scheduleUpdateBadgeCheck(activity, 0L);
    }

    private static void scheduleUpdateBadgeCheck(Context context, long minimumDelay) {
        if (sUpdateBadgePoll != null) UPDATE_BADGE_HANDLER.removeCallbacks(sUpdateBadgePoll);
        if (!LauncherNetworkPolicy.isEnabled()) {
            sUpdateBadgePoll = null;
            return;
        }
        final Context app = context.getApplicationContext();
        long delay = Math.max(minimumDelay, millisUntilUpdateBadgeCheck(app));
        sUpdateBadgePoll = new Runnable() {
            @Override public void run() {
                if (!LauncherNetworkPolicy.isEnabled()) {
                    sUpdateBadgePoll = null;
                    return;
                }
                if (millisUntilUpdateBadgeCheck(app) == 0L) {
                    checkForUpdates(app, null);
                } else {
                    scheduleUpdateBadgeCheck(app, 0L);
                }
            }
        };
        UPDATE_BADGE_HANDLER.postDelayed(sUpdateBadgePoll, delay);
    }

    private static long millisUntilUpdateBadgeCheck(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(UPDATE_BADGE_PREFS, Context.MODE_PRIVATE);
        long last = prefs.getLong(UPDATE_BADGE_LAST_CHECK, 0L);
        long now = System.currentTimeMillis();
        if (last <= 0L || last > now) return 0L;
        long interval = prefs.getBoolean(UPDATE_BADGE_LAST_CHECK_SUCCEEDED, false)
                ? UPDATE_BADGE_INTERVAL_MS : UPDATE_BADGE_RETRY_MS;
        return Math.max(0L, interval - (now - last));
    }

    private static void renderUpdateBadge(Context context) {
        View view = sUpdateBadgeView.get();
        if (!(view instanceof TextView)) return;
        TextView version = (TextView) view;
        int latest = context.getSharedPreferences(UPDATE_BADGE_PREFS, Context.MODE_PRIVATE)
                .getInt(UPDATE_BADGE_VERSION, 0);
        Drawable dot = null;
        int installed = appVersionCode(context);
        if (installed > 0 && latest > installed) {
            android.graphics.drawable.GradientDrawable badge = new android.graphics.drawable.GradientDrawable();
            badge.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            badge.setColor(0xffb4442e);
            int size = dp(version.getContext(), 7);
            badge.setBounds(0, 0, size, size);
            dot = badge;
        }
        version.setCompoundDrawablePadding(dp(version.getContext(), 6));
        version.setCompoundDrawables(null, null, dot, null);
    }

    private static void rememberUpdateBadge(Context context, int versionCode) {
        context.getSharedPreferences(UPDATE_BADGE_PREFS, Context.MODE_PRIVATE)
                .edit().putInt(UPDATE_BADGE_VERSION, versionCode)
                .putBoolean(UPDATE_BADGE_LAST_CHECK_SUCCEEDED, true).apply();
        renderUpdateBadge(context);
        scheduleUpdateBadgeCheck(context, 0L);
    }

    static void checkForUpdates(final Activity activity) {
        UpdateSettingsPage.show(activity);
    }

    static void requestInteractiveUpdateCheck(final Activity activity,
            final Resources resources, final UpdateSettingsPage.CheckCallback callback) {
        if (activity == null || callback == null) return;
        final Context app = activity.getApplicationContext();
        final long networkGeneration = LauncherNetworkPolicy.currentGeneration();
        if (networkGeneration < 0L) {
            callback.onOutcome(new UpdateSettingsPage.CheckOutcome(
                    "桌面联网已关闭",
                    getString(resources, "launcher_network_required",
                            "请在「强迫症选项」中开启桌面联网后再检查更新。"),
                    null, false, null, null, null, null, null));
            return;
        }
        final long checkId = ++sUpdateCheckId;
        app.getSharedPreferences(UPDATE_BADGE_PREFS, Context.MODE_PRIVATE).edit()
                .putLong(UPDATE_BADGE_LAST_CHECK, System.currentTimeMillis())
                .putBoolean(UPDATE_BADGE_LAST_CHECK_SUCCEEDED, false).apply();
        scheduleUpdateBadgeCheck(app, 0L);
        logOperation(activity, "ACTION", "check_for_updates");
        final Handler handler = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            public void run() {
                HttpURLConnection conn = null;
                try {
                    URL url = new URL(UPDATE_RELEASE_API);
                    conn = LauncherNetworkPolicy.open(url, networkGeneration);
                    conn.setConnectTimeout(8000);
                    conn.setReadTimeout(10000);
                    conn.setRequestProperty("Accept", "application/json");
                    int code = conn.getResponseCode();
                    if (code == 404) {
                        postUpdateCheckResult(handler, checkId, networkGeneration, new Runnable() {
                            public void run() {
                                rememberUpdateBadge(app, 0);
                                callback.onOutcome(new UpdateSettingsPage.CheckOutcome(
                                        "暂无可用更新",
                                        getFormattedString(resources, "update_no_published_release",
                                                "当前仓库还没有发布 Release\n当前版本：%1$s\n\n后续发布桌面 APK 后，这里会提示下载更新。",
                                                appVersion(activity)),
                                        null, false, null, null, null, null, null));
                            }
                        });
                        return;
                    }
                    if (code < 200 || code >= 300) throw new IllegalStateException("HTTP " + code);
                    String json = readText(conn.getInputStream());
                    JSONObject release = softwareReleaseFromResponse(json);
                    final JSONObject latest = release == null ? null : release.optJSONObject("latest");
                    if (latest == null) {
                        postUpdateCheckResult(handler, checkId, networkGeneration, new Runnable() {
                            public void run() {
                                rememberUpdateBadge(app, 0);
                                callback.onOutcome(new UpdateSettingsPage.CheckOutcome(
                                        "暂无可用更新",
                                        getFormattedString(resources, "update_no_release",
                                                "当前没有找到桌面软件 Release\n当前版本：%1$s", appVersion(activity)),
                                        null, false, null, null, null, null, null));
                            }
                        });
                        return;
                    }
                    final int latestVersionCode = latest.optInt("version_code", 0);
                    final String tag = "vc" + latestVersionCode;
                    final String name = latest.optString("version_name", "");
                    final String body = latest.optString("changelog", "");
                    final String apkUrl = latest.optString("apk_url", "");
                    final String sha256 = latest.optString("sha256", "");
                    final String apkName = latest.optString("file_name", "smartisan-launcher-update.apk");
                    final String finalApkUrl = apkUrl.startsWith("/")
                            ? "https://icon.fangbianmian.fun" + apkUrl : apkUrl;
                    final String finalName = name.isEmpty() ? tag : name + " (" + latestVersionCode + ")";
                    final boolean allowedReleaseUrl = isAllowedOtaReleaseUrl(finalApkUrl);
                    postUpdateCheckResult(handler, checkId, networkGeneration, new Runnable() {
                        public void run() {
                            boolean installable = latestVersionCode > 0
                                    && "com.smartisanos.launcher".equals(latest.optString("package_name", ""))
                                    && allowedReleaseUrl
                                    && sha256.length() == 64 && isHexString(sha256);
                            if (installable) rememberUpdateBadge(app, latestVersionCode);
                            int versionComparison = latestVersionCode > appVersionCode(activity) ? 1
                                    : (latestVersionCode < appVersionCode(activity) ? -1 : 0);
                            if (latestVersionCode <= 0 || !"com.smartisanos.launcher".equals(
                                    latest.optString("package_name", ""))) {
                                callback.onOutcome(new UpdateSettingsPage.CheckOutcome(
                                        "更新信息校验失败", "OTA 信息与锤子桌面不匹配，已停止更新。",
                                        null, false, null, null, null, null, null));
                                return;
                            }
                            if (!allowedReleaseUrl) {
                                callback.onOutcome(new UpdateSettingsPage.CheckOutcome(
                                        "暂无可下载安装包",
                                        getFormattedString(resources, "update_release_without_apk",
                                                "已找到线上版本：%1$s\n但该 Release 没有桌面主 APK 安装包\n当前版本：%2$s",
                                                finalName, appVersion(activity)),
                                        null, false, null, null, null, null, null));
                                return;
                            }
                            if (versionComparison <= 0) {
                                callback.onOutcome(new UpdateSettingsPage.CheckOutcome(
                                        "当前已是最新版本",
                                        "线上版本与当前版本一致，无需更新。",
                                        null, false, null, null, null, null, null));
                                return;
                            }
                            if (sha256.length() != 64 || !isHexString(sha256)) {
                                callback.onOutcome(new UpdateSettingsPage.CheckOutcome(
                                        "安装包摘要无效", "服务器返回的安装包摘要无效，已停止更新。",
                                        null, false, null, null, null, null, null));
                                return;
                            }
                            CachedUpdateDownload cached = cachedUpdateDownload(
                                    activity, tag, apkName, sha256);
                            callback.onOutcome(new UpdateSettingsPage.CheckOutcome(
                                    getString(resources, "update_available_title", "发现新版本"),
                                    getFormattedString(resources, "update_found_message",
                                            "发现线上版本：%1$s\n当前版本：%2$s",
                                            finalName, appVersion(activity)),
                                    body, true, finalApkUrl, apkName, tag, sha256, cached));
                        }
                    });
                } catch (Throwable t) {
                    final String error = shortError(t);
                    postUpdateCheckResult(handler, checkId, networkGeneration, new Runnable() {
                        public void run() {
                            callback.onOutcome(new UpdateSettingsPage.CheckOutcome(
                                    "检查更新失败",
                                    getFormattedString(resources, "update_info_failed",
                                            "无法获取线上版本信息\n当前版本：%1$s\n\n%2$s",
                                            appVersion(activity), error),
                                    null, false, null, null, null, null, null));
                        }
                    });
                } finally {
                    if (conn != null) LauncherNetworkPolicy.close(conn);
                }
            }
        }, "launcher-update-check").start();
    }

    static void checkForUpdates(final Context app, final Activity activity) {
        final boolean interactive = activity != null;
        if (interactive && !requireLauncherNetwork(activity)) return;
        final long networkGeneration = LauncherNetworkPolicy.currentGeneration();
        if (networkGeneration < 0L) return;
        final long checkId = ++sUpdateCheckId;
        app.getSharedPreferences(UPDATE_BADGE_PREFS, Context.MODE_PRIVATE).edit()
                .putLong(UPDATE_BADGE_LAST_CHECK, System.currentTimeMillis())
                .putBoolean(UPDATE_BADGE_LAST_CHECK_SUCCEEDED, false).apply();
        scheduleUpdateBadgeCheck(app, 0L);
        if (interactive) logOperation(activity, "ACTION", "check_for_updates");
        final Resources resources = interactive ? getMaintainedResources(activity) : null;
        final String checkTitle = interactive ? getString(resources, "check_update_title", "检查更新") : null;
        if (interactive) {
            SmartisanToast.show(activity, getString(resources, "update_checking", "正在检查更新…"),
                    Toast.LENGTH_SHORT);
        }
        final Handler handler = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            public void run() {
                HttpURLConnection conn = null;
                try {
                    URL url = new URL(UPDATE_RELEASE_API);
                    conn = LauncherNetworkPolicy.open(url, networkGeneration);
                    conn.setConnectTimeout(8000);
                    conn.setReadTimeout(10000);
                    conn.setRequestProperty("Accept", "application/json");
                    int code = conn.getResponseCode();
                    if (code == 404) {
                        postUpdateCheckResult(handler, checkId, networkGeneration, new Runnable() {
                            public void run() {
                                rememberUpdateBadge(app, 0);
                                if (!interactive || activity.isFinishing() || activity.isDestroyed()) return;
                                showInfoDialog(activity, checkTitle,
                                        getFormattedString(resources, "update_no_published_release",
                                                "当前仓库还没有发布 Release\n当前版本：%1$s"
                                                        + "\n\n后续发布桌面 APK 后，这里会提示下载更新。",
                                                appVersion(activity)));
                            }
                        });
                        return;
                    }
                    if (code < 200 || code >= 300) {
                        throw new IllegalStateException("HTTP " + code);
                    }
                    String json = readText(conn.getInputStream());
                    JSONObject release = softwareReleaseFromResponse(json);
                    final JSONObject latest = release == null ? null : release.optJSONObject("latest");
                    if (latest == null) {
                        postUpdateCheckResult(handler, checkId, networkGeneration, new Runnable() {
                            public void run() {
                                rememberUpdateBadge(app, 0);
                                if (!interactive || activity.isFinishing() || activity.isDestroyed()) return;
                                showInfoDialog(activity, checkTitle,
                                        getFormattedString(resources, "update_no_release",
                                                "当前没有找到桌面软件 Release\n当前版本：%1$s", appVersion(activity)));
                            }
                        });
                        return;
                    }
                    final int latestVersionCode = latest.optInt("version_code", 0);
                    final String tag = "vc" + latestVersionCode;
                    final String name = latest.optString("version_name", "");
                    final String body = latest.optString("changelog", "");
                    final String apkUrl = latest.optString("apk_url", "");
                    final String sha256 = latest.optString("sha256", "");
                    final String apkName = latest.optString("file_name", "smartisan-launcher-update.apk");
                    final String finalApkUrl = apkUrl.startsWith("/")
                            ? "https://icon.fangbianmian.fun" + apkUrl : apkUrl;
                    final String finalApkName = apkName;
                    final String finalName = name.isEmpty() ? tag : name + " (" + latestVersionCode + ")";
                    final String finalBody = body;
                    final boolean allowedReleaseUrl = isAllowedOtaReleaseUrl(finalApkUrl);
                    postUpdateCheckResult(handler, checkId, networkGeneration, new Runnable() {
                        public void run() {
                            boolean installable = latestVersionCode > 0
                                    && "com.smartisanos.launcher".equals(latest.optString("package_name", ""))
                                    && allowedReleaseUrl
                                    && sha256.length() == 64 && isHexString(sha256);
                            if (installable) rememberUpdateBadge(app, latestVersionCode);
                            if (!interactive || activity.isFinishing() || activity.isDestroyed()) return;
                            int versionComparison = latestVersionCode > appVersionCode(activity) ? 1
                                    : (latestVersionCode < appVersionCode(activity) ? -1 : 0);
                            if (latestVersionCode <= 0 || !"com.smartisanos.launcher".equals(
                                    latest.optString("package_name", ""))) {
                                showInfoDialog(activity, checkTitle, "OTA 信息与锤子桌面不匹配，已停止更新。");
                                return;
                            }
                            if (!allowedReleaseUrl) {
                                showInfoDialog(activity, checkTitle,
                                        getFormattedString(resources, "update_release_without_apk",
                                                "已找到线上版本：%1$s\n但该 Release 没有桌面主 APK 安装包"
                                                        + "\n当前版本：%2$s",
                                                finalName, appVersion(activity)));
                                return;
                            }
                            if (versionComparison <= 0) {
                                showInfoDialog(activity, checkTitle,
                                        getFormattedString(resources, "update_current_latest",
                                                "当前已是最新版本\n版本：%1$s",
                                                appVersion(activity)));
                                return;
                            }
                            String message = getFormattedString(resources, "update_found_message",
                                    "发现线上版本：%1$s\n当前版本：%2$s",
                                    finalName, appVersion(activity));
                            if (finalBody != null && finalBody.length() > 0) {
                                message += "\n\n" + finalBody;
                            }
                            if (sha256.length() != 64 || !isHexString(sha256)) {
                                showInfoDialog(activity, checkTitle, "服务器返回的安装包摘要无效，已停止更新。");
                                return;
                            }
                            final CachedUpdateDownload cached = cachedUpdateDownload(
                                    activity, tag, finalApkName, sha256);
                            String positive = getString(resources,
                                    "launcher_update_download_action", "下载");
                            if (cached != null && cached.status == DownloadManager.STATUS_SUCCESSFUL) {
                                positive = getString(resources,
                                        "launcher_update_install_action", "安装");
                            } else if (cached != null && (cached.status == DownloadManager.STATUS_RUNNING
                                    || cached.status == DownloadManager.STATUS_PENDING)) {
                                positive = getString(resources, "update_downloading", "下载中");
                            }
                            showConfirmDialog(activity,
                                    getString(resources, "update_available_title", "发现新版本"),
                                    message, getString(resources, "cancel", "取消"), positive,
                                    new View.OnClickListener() {
                                public void onClick(View v) {
                                    if (cached != null && cached.status == DownloadManager.STATUS_SUCCESSFUL) {
                                        installVerifiedUpdateApk(activity, cached.downloadId);
                                        return;
                                    }
                                    if (cached != null && (cached.status == DownloadManager.STATUS_RUNNING
                                            || cached.status == DownloadManager.STATUS_PENDING)) {
                                        SmartisanToast.show(activity, getString(resources,
                                                "update_download_in_background",
                                                "更新包正在后台下载，请稍后安装"),
                                                Toast.LENGTH_SHORT);
                                        return;
                                    }
                                    downloadUpdateApk(activity, finalApkUrl, finalApkName, tag, sha256);
                                }
                            });
                        }
                    });
                } catch (Throwable t) {
                    if (!interactive) return;
                    final String error = shortError(t);
                    postUpdateCheckResult(handler, checkId, networkGeneration, new Runnable() {
                        public void run() {
                            if (activity.isFinishing() || activity.isDestroyed()) return;
                            showInfoDialog(activity, checkTitle,
                                    getFormattedString(resources, "update_info_failed",
                                            "无法获取线上版本信息\n当前版本：%1$s\n\n%2$s",
                                            appVersion(activity), error));
                        }
                    });
                } finally {
                    if (conn != null) {
                        LauncherNetworkPolicy.close(conn);
                    }
                }
            }
        }, "launcher-update-check").start();
    }

    private static void postUpdateCheckResult(Handler handler, final long checkId,
                                              final long networkGeneration, final Runnable result) {
        handler.post(new Runnable() {
            public void run() {
                if (checkId == sUpdateCheckId && LauncherNetworkPolicy.isCurrent(networkGeneration)) {
                    result.run();
                }
            }
        });
    }

    private static String readText(InputStream input) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, "UTF-8"));
        StringBuilder out = new StringBuilder();
        char[] buf = new char[2048];
        try {
            int read;
            while ((read = reader.read(buf)) != -1) {
                out.append(buf, 0, read);
            }
        } finally {
            try {
                reader.close();
            } catch (Throwable ignored) {
            }
        }
        return out.toString();
    }

    private static JSONObject softwareReleaseFromResponse(String json) throws Exception {
        String text = json == null ? "" : json.trim();
        if (text.startsWith("[")) {
            JSONArray releases = new JSONArray(text);
            JSONObject best = null;
            for (int i = 0; i < releases.length(); i++) {
                JSONObject item = releases.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                String tag = item.optString("tag_name", "");
                if (tag.startsWith("launcher-") || tag.startsWith("Launcher-")) {
                    if (best == null || compareVersionTag(tag, best.optString("tag_name", "")) > 0) {
                        best = item;
                    }
                }
            }
            return best;
        }
        return new JSONObject(text);
    }

    private static boolean isApkAssetName(String name) {
        return name != null && name.toLowerCase().endsWith(".apk");
    }

    private static boolean isLauncherUpdateApkName(String name) {
        if (!isApkAssetName(name) || isNonLauncherUpdateApkName(name)) {
            return false;
        }
        String lower = name.toLowerCase();
        return lower.contains("launcher") || lower.contains("smartisan");
    }

    private static boolean isNonLauncherUpdateApkName(String name) {
        if (name == null) {
            return true;
        }
        String lower = name.toLowerCase();
        return lower.contains("quicksearch")
                || lower.contains("quick_search")
                || lower.contains("theme")
                || lower.contains("trans");
    }

    private static int compareVersionTag(String left, String right) {
        String[] a = normalizeVersionTag(left).split("[^0-9]+");
        String[] b = normalizeVersionTag(right).split("[^0-9]+");
        int count = Math.max(a.length, b.length);
        for (int i = 0; i < count; i++) {
            int ai = i < a.length ? parseVersionPart(a[i]) : 0;
            int bi = i < b.length ? parseVersionPart(b[i]) : 0;
            if (ai != bi) {
                return ai > bi ? 1 : -1;
            }
        }
        return normalizeVersionTag(left).compareToIgnoreCase(normalizeVersionTag(right));
    }

    private static int parseVersionPart(String part) {
        if (part == null || part.length() == 0) {
            return 0;
        }
        try {
            return Integer.parseInt(part);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static boolean sameVersionTag(String online, String current) {
        String a = normalizeVersionTag(online);
        String b = normalizeVersionTag(current);
        return a.length() > 0 && a.equalsIgnoreCase(b);
    }

    private static String normalizeVersionTag(String value) {
        if (value == null) {
            return "";
        }
        String out = value.trim();
        if (out.startsWith("launcher-") || out.startsWith("Launcher-")) {
            out = out.substring("launcher-".length());
        }
        while (out.length() > 1 && (out.charAt(0) == 'v' || out.charAt(0) == 'V')) {
            out = out.substring(1);
        }
        return out;
    }

    static void installVerifiedUpdateApk(Activity activity, long downloadId) {
        final Activity owner = activity;
        new Thread(new Runnable() {
            public void run() {
                final boolean verified = verifyUpdateDownload(owner, downloadId);
                owner.runOnUiThread(new Runnable() {
                    public void run() {
                        SharedPreferences prefs = owner.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE);
                        if (prefs.getLong(PREF_UPDATE_DOWNLOAD_ID, -1) != downloadId) return;
                        if (verified) {
                            installApk(owner, downloadId);
                        } else {
                            cancelPreviousUpdateDownload(owner);
                            cancelUpdateNotification(owner);
                        }
                    }
                });
            }
        }, "launcher-update-verify").start();
    }

    private static void installVerifiedUpdateApkFile(Activity activity, final File apk) {
        final Activity owner = activity;
        new Thread(new Runnable() {
            public void run() {
                if (!verifyUpdateApkFile(owner, apk)) return;
                owner.runOnUiThread(new Runnable() {
                    public void run() { installApkFile(owner, apk); }
                });
            }
        }, "launcher-update-verify").start();
    }

    private static boolean verifyUpdateDownload(Context context, long downloadId) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE);
            if (prefs.getLong(PREF_UPDATE_DOWNLOAD_ID, -1) != downloadId) return false;
            String path = prefs.getString(PREF_UPDATE_DOWNLOAD_ID + ".path", "");
            return verifyUpdateApkFile(context, new File(path), false);
        } catch (Throwable error) {
            SmartisanToast.show(context, "无法校验更新包，请重新下载", Toast.LENGTH_LONG);
            return false;
        }
    }

    private static boolean verifyUpdateApkFile(Context context, File apk) {
        return verifyUpdateApkFile(context, apk, true);
    }

    private static boolean verifyUpdateApkFile(Context context, File apk, boolean deleteOnMismatch) {
        try {
            String expected = context.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE)
                    .getString(PREF_UPDATE_DOWNLOAD_ID + ".sha256", "");
            if (apk == null || !apk.isFile() || expected == null || expected.length() != 64
                    || !isHexString(expected)) {
                SmartisanToast.show(context, "缺少有效的更新包校验信息，请重新检查更新", Toast.LENGTH_LONG);
                return false;
            }
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            InputStream input = new java.io.FileInputStream(apk);
            try {
                byte[] buffer = new byte[32768];
                int count;
                while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
            } finally {
                input.close();
            }
            StringBuilder actual = new StringBuilder(64);
            for (byte value : digest.digest()) {
                actual.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
            }
            if (!expected.equalsIgnoreCase(actual.toString())) {
                if (deleteOnMismatch) apk.delete();
                SmartisanToast.show(context, "更新包校验失败，请重新下载", Toast.LENGTH_LONG);
                return false;
            }
            return true;
        } catch (Throwable error) {
            SmartisanToast.show(context, "更新包校验失败，请重新下载", Toast.LENGTH_LONG);
            return false;
        }
    }

    private static boolean isHexString(String value) {
        if (value == null || value.length() == 0) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))) {
                return false;
            }
        }
        return true;
    }

    private static void downloadUpdateApk(Activity activity, String url, String name, String tag, String sha256) {
        downloadUpdateApk(activity, url, name, tag, sha256, showUpdateDownloadProgress(activity));
    }

    static void downloadUpdateApk(Activity activity, String url, String name, String tag,
            String sha256, UpdateSettingsPage.UpdateDownloadProgress progressUi) {
        try {
            // App-specific update storage needs no shared-storage permission.
            File dir = activity.getExternalFilesDir(null);
            if (dir == null) {
                dir = activity.getFilesDir();
            }
            File out = new File(dir, name);
            try {
                File parent = out.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                if (out.exists()) {
                    out.delete();
                }
            } catch (Throwable ignored) {
            }
            cancelUpdateNotification(activity);
            cancelPreviousUpdateDownload(activity);
            SmartisanToast.show(activity, "已开始下载更新包", Toast.LENGTH_SHORT);
            activity.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE)
                    .edit().putString(PREF_UPDATE_DOWNLOAD_ID + ".sha256", sha256).commit();
            downloadUpdateApkWithDownloadManager(activity, updateDownloadCandidates(tag, name, url), out, tag,
                    progressUi);
        } catch (Throwable t) {
            dismissUpdateDownloadProgress(progressUi);
            if (!LauncherNetworkPolicy.isEnabled()) return;
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Throwable ignored) {
                SmartisanToast.show(activity, "无法下载更新包", Toast.LENGTH_SHORT);
            }
        }
    }

    private static boolean isAllowedOtaReleaseUrl(String url) {
        return url != null
                && (url.startsWith("https://icon.fangbianmian.fun/v1/app/releases/")
                || url.startsWith("https://dl.fangbianmian.fun/v1/app/releases/"));
    }

    private static String[] updateDownloadCandidates(String tag, String name, String releaseUrl) {
        ArrayList<String> urls = new ArrayList<String>();
        if (isAllowedOtaReleaseUrl(releaseUrl)) {
            urls.add(releaseUrl);
        }
        return urls.toArray(new String[urls.size()]);
    }

    private static void downloadUpdateApkWithDownloadManager(final Activity activity, final String[] urls,
                                                             final File out, final String tag,
                                                             final UpdateSettingsPage.UpdateDownloadProgress ui) {
        if (!requireLauncherNetwork(activity)) {
            dismissUpdateDownloadProgress(ui);
            return;
        }
        downloadUpdateApkWithDownloadManager(activity, urls, out, tag, ui, 0);
    }

    private static void downloadUpdateApkWithDownloadManager(final Activity activity, final String[] urls,
                                                             final File out, final String tag,
                                                             final UpdateSettingsPage.UpdateDownloadProgress ui,
                                                             final int index) {
        if (!LauncherNetworkPolicy.isEnabled()) {
            dismissUpdateDownloadProgress(ui);
            return;
        }
        boolean enqueued = false;
        try {
            DownloadManager manager = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
            if (manager == null || urls == null || urls.length == 0 || index >= urls.length) {
                throw new IllegalStateException("DownloadManager unavailable");
            }
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(urls[index]));
            request.setTitle("锤子桌面更新");
            request.setDescription("正在下载更新包");
            request.setMimeType("application/vnd.android.package-archive");
            try {
                request.setDestinationUri(Uri.fromFile(out));
            } catch (Throwable ignored) {
            }
            try {
                request.allowScanningByMediaScanner();
            } catch (Throwable ignored) {
            }
            if (Build.VERSION.SDK_INT >= 11) {
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            }
            final long downloadId = LauncherNetworkPolicy.enqueue(manager, request);
            enqueued = true;
            activity.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(PREF_UPDATE_DOWNLOAD_ID, downloadId)
                    .putString(PREF_UPDATE_DOWNLOAD_ID + ".path", out.getAbsolutePath())
                    .putString(PREF_UPDATE_DOWNLOAD_ID + ".url", urls[index])
                    .putString(PREF_UPDATE_DOWNLOAD_ID + ".tag", tag == null ? "" : tag)
                    .putString(PREF_UPDATE_DOWNLOAD_ID + ".name", out.getName())
                    .putLong(String.valueOf(downloadId), downloadId)
                    .putString(String.valueOf(downloadId) + ".path", out.getAbsolutePath())
                    .commit();
            updateUpdateProgressUi(activity, ui, index == 0 ? "正在连接国内镜像..." : "正在连接下载...", -1);
            notifyUpdateDownload(activity, index == 0 ? "正在连接国内镜像..." : "正在连接下载...", -1, false, downloadId);
            monitorUpdateDownload(activity, downloadId, ui, urls, out, tag, index);
        } catch (Throwable t) {
            Log.w(LOG_TAG, "UPDATE_DOWNLOAD_MANAGER_START_FAILED", t);
            if (!enqueued && urls != null && urls.length > 0 && out != null) {
                // Reuse the existing background downloader only when system enqueue fails.
                downloadUpdateApkDirect(activity, urls, out, ui);
                return;
            }
            dismissUpdateDownloadProgress(ui);
            notifyUpdateDownload(activity, "更新包下载失败", 0, true);
            SmartisanToast.show(activity, "更新包下载失败", Toast.LENGTH_SHORT);
        }
    }

    private static void downloadUpdateApkDirect(final Activity activity, final String[] urls,
                                                final File out, final UpdateSettingsPage.UpdateDownloadProgress ui) {
        final long networkGeneration = LauncherNetworkPolicy.currentGeneration();
        if (networkGeneration < 0) {
            dismissUpdateDownloadProgress(ui);
            return;
        }
        final Handler handler = new Handler(Looper.getMainLooper());
        updateUpdateProgressUi(activity, ui, "正在连接下载...", -1);
        notifyUpdateDownload(activity, "正在连接下载...", -1, false);
        new Thread(new Runnable() {
            public void run() {
                HttpURLConnection conn = null;
                InputStream input = null;
                FileOutputStream output = null;
                boolean verified = false;
                try {
                    Throwable lastError = null;
                    for (int i = 0; i < urls.length; i++) {
                            final boolean mirror = false;
                        try {
                            handler.post(new Runnable() {
                                public void run() {
                                    updateUpdateProgressUi(activity, ui,
                                            mirror ? "正在连接国内镜像..." : "正在连接下载...", -1);
                                    notifyUpdateDownload(activity,
                                            mirror ? "正在连接国内镜像..." : "正在连接下载...", -1, false);
                                }
                            });
                            conn = openDownloadConnection(urls[i], networkGeneration);
                            int code = conn.getResponseCode();
                            if (code >= 200 && code < 300) {
                                break;
                            }
                            lastError = new IllegalStateException("HTTP " + code);
                            LauncherNetworkPolicy.close(conn);
                            conn = null;
                        } catch (Throwable t) {
                            lastError = t;
                            if (conn != null) {
                                try {
                                    LauncherNetworkPolicy.close(conn);
                                } catch (Throwable ignored) {
                                }
                                conn = null;
                            }
                        }
                    }
                    if (conn == null) {
                        throw lastError == null ? new IllegalStateException("No download url") : lastError;
                    }
                    long total = conn.getContentLength();
                    input = conn.getInputStream();
                    output = new FileOutputStream(out);
                    byte[] buffer = new byte[32768];
                    long downloaded = 0;
                    long lastUpdate = 0;
                    int read;
                    while ((read = input.read(buffer)) != -1) {
                        if (!LauncherNetworkPolicy.isCurrent(networkGeneration)) {
                            throw new java.io.IOException("Launcher network request cancelled");
                        }
                        output.write(buffer, 0, read);
                        downloaded += read;
                        long now = System.currentTimeMillis();
                        if (now - lastUpdate > 300) {
                            lastUpdate = now;
                            final int percent = total > 0
                                    ? (int) Math.min(100, Math.max(0, (downloaded * 100L) / total))
                                    : -1;
                            handler.post(new Runnable() {
                                public void run() {
                                    updateUpdateProgressUi(activity, ui, percent >= 0
                                            ? "正在下载更新包... " + percent + "%"
                                            : "正在下载更新包...", percent);
                                    notifyUpdateDownload(activity, percent >= 0
                                            ? "正在下载更新包... " + percent + "%"
                                            : "正在下载更新包...", percent, false);
                                }
                            });
                        }
                    }
                    if (!LauncherNetworkPolicy.isCurrent(networkGeneration)) {
                        throw new java.io.IOException("Launcher network request cancelled");
                    }
                    if (downloaded == 0 || (total > 0 && downloaded != total)) {
                        throw new java.io.IOException("Incomplete update download");
                    }
                    output.flush();
                    output.close();
                    output = null;
                    if (!verifyUpdateApkFile(activity, out)) {
                        throw new java.io.IOException("Update APK SHA-256 mismatch");
                    }
                    verified = true;
                    handler.post(new Runnable() {
                        public void run() {
                            dismissUpdateDownloadProgress(ui);
                            notifyUpdateDownload(activity, "下载完成，点击可手动安装", 100, true, out);
                            if (!LauncherNetworkPolicy.isCurrent(networkGeneration)) return;
                            SmartisanToast.showCrossApp(activity, "更新包下载完成，正在启动安装...", Toast.LENGTH_LONG);
                            installApkFile(activity, out);
                        }
                    });
                } catch (final Throwable t) {
                    handler.post(new Runnable() {
                        public void run() {
                            dismissUpdateDownloadProgress(ui);
                            String error = "下载失败: " + shortError(t);
                            notifyUpdateDownload(activity, error, 0, true);
                            SmartisanToast.show(activity, "更新包" + error, Toast.LENGTH_LONG);
                        }
                    });
                } finally {
                    try {
                        if (output != null) output.close();
                    } catch (Throwable ignored) {
                    }
                    try {
                        if (input != null) input.close();
                    } catch (Throwable ignored) {
                    }
                    if (!verified && out.exists() && !out.delete()) {
                        Log.w(LOG_TAG, "Could not remove incomplete update download");
                    }
                    if (conn != null) {
                        LauncherNetworkPolicy.close(conn);
                    }
                }
            }
        }, "launcher-update-direct-download").start();
    }

    private static HttpURLConnection openDownloadConnection(String url) throws Exception {
        return openDownloadConnection(url, LauncherNetworkPolicy.currentGeneration());
    }

    private static HttpURLConnection openDownloadConnection(String url, long networkGeneration) throws Exception {
        String current = url;
        for (int i = 0; i < 5; i++) {
            HttpURLConnection conn = LauncherNetworkPolicy.open(new URL(current), networkGeneration);
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(20000);
            conn.setRequestProperty("User-Agent", "SmartisanLauncherUpdate/1.0");
            conn.setRequestProperty("Accept", "application/octet-stream");
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == HttpURLConnection.HTTP_SEE_OTHER
                    || code == 307
                    || code == 308) {
                String next = conn.getHeaderField("Location");
                LauncherNetworkPolicy.close(conn);
                if (next == null || next.length() == 0) {
                    throw new IllegalStateException("Redirect without Location");
                }
                current = next;
                continue;
            }
            return conn;
        }
        throw new IllegalStateException("Too many redirects");
    }

    private static UpdateSettingsPage.UpdateDownloadProgress showUpdateDownloadProgress(Activity activity) {
        return UpdateSettingsPage.showApkDownloadProgress(activity, "检查更新", "正在下载更新包...");
    }

    private static UpdateSettingsPage.UpdateDownloadProgress showApkDownloadProgress(
            Activity activity, String title, String initialMessage) {
        return UpdateSettingsPage.showApkDownloadProgress(activity, title, initialMessage);
    }

    private static void monitorUpdateDownload(final Activity activity, final long downloadId,
                                              final UpdateSettingsPage.UpdateDownloadProgress ui) {
        monitorUpdateDownload(activity, downloadId, ui, null, null, null, 0);
    }

    private static void monitorUpdateDownload(final Activity activity, final long downloadId,
                                              final UpdateSettingsPage.UpdateDownloadProgress ui, final String[] urls,
                                              final File out, final String tag, final int index) {
        final Handler handler = new Handler(Looper.getMainLooper());
        handler.post(new Runnable() {
            public void run() {
                DownloadManager manager = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
                if (manager == null) {
                    return;
                }
                Cursor cursor = null;
                try {
                    cursor = manager.query(new DownloadManager.Query().setFilterById(downloadId));
                    if (cursor == null || !cursor.moveToFirst()) {
                        dismissUpdateDownloadProgress(ui);
                        notifyUpdateDownload(activity, "下载任务已失效，请重新下载", 0, true);
                        SmartisanToast.show(activity, "下载任务已失效，请重新下载", Toast.LENGTH_SHORT);
                        return;
                    }
                    int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                    updateDownloadProgressUi(activity, ui, status,
                            cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)));
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        dismissUpdateDownloadProgress(ui);
                        notifyUpdateDownload(activity, "下载完成，点击可手动安装", 100, true, downloadId);
                        SmartisanToast.showCrossApp(activity, "更新包下载完成，正在启动安装...", Toast.LENGTH_LONG);
                        installVerifiedUpdateApk(activity, downloadId);
                        return;
                    }
                    if (status == DownloadManager.STATUS_FAILED) {
                        if (urls != null && out != null && index + 1 < urls.length) {
                            try {
                                manager.remove(downloadId);
                            } catch (Throwable ignored) {
                            }
                            updateUpdateProgressUi(activity, ui, "国内镜像下载失败，切换备用地址...", -1);
                            notifyUpdateDownload(activity, "国内镜像下载失败，切换备用地址...", -1, false);
                            downloadUpdateApkWithDownloadManager(activity, urls, out, tag, ui, index + 1);
                        } else {
                            dismissUpdateDownloadProgress(ui);
                            notifyUpdateDownload(activity, "更新包下载失败", 0, true);
                            SmartisanToast.show(activity, "更新包下载失败", Toast.LENGTH_SHORT);
                        }
                        return;
                    }
                } catch (Throwable error) {
                    Log.w(LOG_TAG, "UPDATE_DOWNLOAD_QUERY_FAILED", error);
                    dismissUpdateDownloadProgress(ui);
                    notifyUpdateDownload(activity, "无法读取下载状态，请重新下载", 0, true);
                    return;
                } finally {
                    if (cursor != null) {
                        cursor.close();
                    }
                }
                handler.postDelayed(this, 1200);
            }
        });
    }

    private static void updateUpdateProgressUi(Activity activity,
            UpdateSettingsPage.UpdateDownloadProgress ui, String message, int percent) {
        UpdateSettingsPage.updateProgressUi(ui, message, percent);
    }

    public static synchronized void prepareLauncherDeferredTasks(Activity activity) {
        sDeferredLauncherActivity = new WeakReference<Activity>(activity);
        sLauncherResumeReportPending = false;
        sLauncherFirstFrameReady = false;
        sDeferredLauncherTasksPosted = false;
        sLauncherPageTasksPosted = false;
        sLauncherFrameReportPending = true;
        sLastBadgeHidden = null;
    }

    public static void applyProcessCompatOnce() {
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (sProcessCompatApplied) {
                return;
            }
            sProcessCompatApplied = true;
        }
        disableLegacyTouchSizeSweepOnModernAndroid();
    }

    public static void scheduleLauncherPostFirstFrameTasks(Activity activity) {
        if (activity == null) {
            return;
        }
        synchronized (MaintainedLauncherSettingsHost.class) {
            sDeferredLauncherActivity = new WeakReference<Activity>(activity);
            // Cold/reload preparation owns the startup gate. A normal APP return
            // consumes only the existing dirty/TTL refreshes after a GL update.
            if (sDeferredLauncherTasksPosted) {
                sLauncherResumeReportPending = true;
            }
        }
        postDeferredLauncherTasksIfReady();
    }

    public static void onLauncherResumeFrame() {
        if (!sLauncherResumeReportPending) return;
        final Activity activity;
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (!sLauncherResumeReportPending) return;
            sLauncherResumeReportPending = false;
            activity = sDeferredLauncherActivity == null ? null : sDeferredLauncherActivity.get();
        }
        if (activity == null) return;
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() {
                Activity current = sDeferredLauncherActivity == null ? null : sDeferredLauncherActivity.get();
                if (current != activity || activity.isFinishing() || activity.isDestroyed()
                        || activity.getWindow().getDecorView().getWindowVisibility() != View.VISIBLE) return;
                com.smartisanos.launcher.gesture.LauncherHomeCompat.mark("RESUME_DIRTY_TASKS");
                syncIconHub(activity);
                scheduleUpdateBadgeCheck(activity, UPDATE_BADGE_START_DELAY_MS);
                maybeRefreshLauncherWallpaper(activity);
                applyBadgeIfDirty(activity);
                if (LauncherSettingBridge.dynamicWeatherCalendarEnabled(activity)) {
                    WeatherBridge.onLauncherResume(activity);
                }
            }
        });
    }

    public static void onLauncherFirstFrame() {
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (sLauncherFirstFrameReady) {
                return;
            }
            sLauncherFirstFrameReady = true;
        }
        postDeferredLauncherTasksIfReady();
    }

    private static void postDeferredLauncherTasksIfReady() {
        final Activity activity;
        synchronized (MaintainedLauncherSettingsHost.class) {
            activity = sDeferredLauncherActivity == null
                    ? null : sDeferredLauncherActivity.get();
            if (!sLauncherFirstFrameReady || activity == null
                    || activity.isFinishing() || sDeferredLauncherTasksPosted) {
                return;
            }
            sDeferredLauncherTasksPosted = true;
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                com.smartisanos.launcher.diagnostics.LauncherStartupDiagnostics
                        .mark("LAUNCH_DEFERRED_TASKS_BEGIN");
                com.smartisanos.launcher.gesture.LauncherHomeCompat.mark("COLD_DEFERRED_TASKS");
                applyProcessCompatOnce();
                applyNavigationBarIfChanged(activity);
                applyBadgeIfDirty(activity);
                if (LauncherSettingBridge.dynamicWeatherCalendarEnabled(activity)) {
                    WeatherBridge.onLauncherResume(activity);
                }
                if (com.smartisanos.home.settings.icons.IconPackManager
                        .isIconPackSelectionEnabled(activity)) {
                    com.smartisanos.home.settings.icons.IconPackManager
                            .preloadSelectedIconPackAsync(activity);
                }
                consumeDeferredRestoreStatusToast(activity);
                completePendingReloadAfterFirstFrame();
                com.smartisanos.launcher.diagnostics.LauncherStartupDiagnostics
                        .mark("LAUNCH_DEFERRED_TASKS_END");
            }
        });
    }

    public static void onLauncherPageReady() {
        com.smartisanos.launcher.theme.IconRasterDiagnostics.onDesktopPageReady();
        final Activity activity = sDeferredLauncherActivity == null
                ? null : sDeferredLauncherActivity.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (sLauncherPageTasksPosted) return;
            sLauncherPageTasksPosted = true;
        }
        activity.getWindow().getDecorView().postOnAnimation(new Runnable() {
            @Override public void run() {
                if (activity.isFinishing() || activity.isDestroyed()
                        || sDeferredLauncherActivity == null
                        || sDeferredLauncherActivity.get() != activity) return;
                com.smartisanos.launcher.diagnostics.LauncherStartupDiagnostics
                        .mark("LAUNCH_OPTIONAL_PAGE_TASKS_BEGIN");
                scheduleUpdateBadgeCheck(activity, UPDATE_BADGE_START_DELAY_MS);
                com.smartisanos.launcher.quicksearch.SearchIndexRepository.get(activity)
                        .scheduleWarmup("page_ready");
                ensureThemeSystemWallpaper(activity);
                syncIconHub(activity);
                maybeRefreshLauncherWallpaper(activity);
                ensureIconRasterRevision(activity);
                final Context app = activity.getApplicationContext();
                if (app != null && !OriginalQuickSearchResources.isPrepared(app)) {
                    com.smartisanos.home.settings.icons.IconPreviewRepository.get(app).schedule(
                            com.smartisanos.home.settings.icons.IconPreviewRepository.Priority.P1_ADJACENT,
                            new Runnable() { public void run() {
                                try { OriginalQuickSearchResources.create(app); }
                                catch (IllegalStateException error) {
                                    Log.w(LOG_TAG, "SEARCH_RESOURCES_WARM_FAILED", error);
                                }
                            }});
                }
                com.smartisanos.launcher.diagnostics.LauncherStartupDiagnostics
                        .mark("LAUNCH_OPTIONAL_PAGE_TASKS_END");
            }
        });
    }

    public static boolean areSearchContactsEnabled(Context context) {
        boolean enabled = readSystemBool(context, KEY_SEARCH_CONTACTS_ENABLED, false);
        boolean granted = context.checkSelfPermission(Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED;
        if (enabled && !granted) {
            writeBoolSetting(context, KEY_SEARCH_CONTACTS_ENABLED, false);
            com.smartisanos.launcher.quicksearch.ContactSearchRepository.get(context).disable();
        }
        return enabled && granted;
    }

    static void bindSearchContactsSwitch(final Activity activity, final Resources resources, View root) {
        View view = find(resources, root, "item_id_search_contacts_enabled");
        if (!(view instanceof SettingItemSwitch)) return;
        final SettingItemSwitch item = (SettingItemSwitch) view;
        item.setChecked(areSearchContactsEnabled(activity));
        bindSwitchControlOnly(item, new View.OnClickListener() { public void onClick(View v) {
            if (item.isChecked()) { item.setCheckedAnimated(false); writeBoolSetting(activity, KEY_SEARCH_CONTACTS_ENABLED, false); com.smartisanos.launcher.quicksearch.ContactSearchRepository.get(activity).disable(); return; }
            if (activity.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) { item.setCheckedAnimated(true); writeBoolSetting(activity, KEY_SEARCH_CONTACTS_ENABLED, true); com.smartisanos.launcher.quicksearch.ContactSearchRepository.get(activity).enable(); return; }
            sSearchContactsSwitch = new WeakReference<SettingItemSwitch>(item);
            SharedPreferences permissionPrefs = activity.getSharedPreferences(
                    "launcher_settings", Context.MODE_PRIVATE);
            boolean requested = permissionPrefs.getBoolean(PREF_SEARCH_CONTACTS_REQUESTED, false);
            if (requested && !activity.shouldShowRequestPermissionRationale(
                    Manifest.permission.READ_CONTACTS)) {
                sSearchContactsSwitch = null;
                openApplicationDetailsSettings(activity);
                return;
            }
            permissionPrefs.edit().putBoolean(PREF_SEARCH_CONTACTS_REQUESTED, true).commit();
            try { onSettingsExternalLaunch(activity); activity.requestPermissions(new String[]{Manifest.permission.READ_CONTACTS}, REQUEST_SEARCH_CONTACTS_PERMISSION); }
            catch (Throwable error) { sSearchContactsSwitch = null; writeBoolSetting(activity, KEY_SEARCH_CONTACTS_ENABLED, false); item.setChecked(false); }
        }});
    }

    static void qsPerf(long session, String event) {
        qsPerf(session, event, null);
    }

    static void qsPerf(long session, String event, String detail) {
        StringBuilder message = new StringBuilder(96)
                .append("session=").append(session)
                .append(" event=").append(event)
                .append(" t=").append(android.os.SystemClock.elapsedRealtime());
        if (!TextUtils.isEmpty(detail)) {
            message.append(' ').append(detail);
        }
        Log.e(QS_PERF_TAG, message.toString());
    }

    static void qsShow(long session, String event, String detail) {
        StringBuilder message = new StringBuilder(128)
                .append(event)
                .append(" session=").append(session)
                .append(" t=").append(android.os.SystemClock.elapsedRealtime());
        if (!TextUtils.isEmpty(detail)) message.append(' ').append(detail);
        Log.i(QS_INDEX_TAG, message.toString());
    }

    /** Rebuilds persisted iconData once when the composer contract changes. */
    private static void ensureIconRasterRevision(Context context) {
        if (context == null) return;
        try {
            SharedPreferences prefs = context.getSharedPreferences(
                    "com.smartisanos.launcher_prefs", Context.MODE_PRIVATE);
            String applied = prefs.getString(ICON_RASTER_REVISION_PREF, "");
            if (ICON_RASTER_REVISION.equals(applied)) return;
            // Commit before dispatch so process recreation during the original
            // reload path cannot create an update loop.
            if (!prefs.edit().putString(ICON_RASTER_REVISION_PREF,
                    ICON_RASTER_REVISION).commit()) return;
            Log.i("LauncherIconRaster", "ICON_RASTER_REVISION_REFRESH old="
                    + applied + " new=" + ICON_RASTER_REVISION);
            applyIconChange(context);
        } catch (Throwable error) {
            Log.w("LauncherIconRaster", "ICON_RASTER_REVISION_REFRESH_FAILED", error);
        }
    }

    public static void applyBadgeIfDirty(Activity activity) {
        if (activity == null) {
            return;
        }
        boolean hidden = readSystemBool(activity, "launcher_hide_badge", true);
        if (sLastBadgeHidden == null || sLastBadgeHidden.booleanValue() != hidden) {
            applyBadgeVisibility(activity, hidden, false);
            sLastBadgeHidden = Boolean.valueOf(hidden);
        }
        if (!hidden) {
            com.smartisanos.launcher.badge.BadgeBridge.replayIfDirty(activity);
        }
    }

    public static void completePendingReloadAfterFirstFrame() {
        final Activity settingsActivity;
        synchronized (MaintainedLauncherSettingsHost.class) {
            settingsActivity = sPendingReloadSettingsActivity == null
                    ? null : sPendingReloadSettingsActivity.get();
            if (sLauncherReloadDialog == null && settingsActivity == null) {
                return;
            }
            sPendingReloadSettingsActivity = null;
        }
        if (sLauncherReloadDialog == null && settingsActivity == null) {
            return;
        }
        try {
            Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback() {
                @Override
                public void doFrame(long frameTimeNanos) {
                    dismissPendingLauncherReloadLoading();
                    if (settingsActivity != null && !settingsActivity.isFinishing()) {
                        finishSettingsTask(settingsActivity);
                    }
                }
            });
        } catch (Throwable ignored) {
            dismissPendingLauncherReloadLoading();
            if (settingsActivity != null && !settingsActivity.isFinishing()) {
                finishSettingsTask(settingsActivity);
            }
        }
    }

    private static void disableLegacyTouchSizeSweepOnModernAndroid() {
        if (Build.VERSION.SDK_INT < 35) {
            return;
        }
        try {
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            constants.getField("sweep_threshold").setInt(null, 100);
        } catch (Throwable ignored) {
        }
    }

    public static void showPendingLauncherReloadLoading(final Activity activity) {
        if (activity == null || !consumeThemeReloadLoadingPending(activity)) {
            return;
        }
        String message = themeReloadLoadingMessage(activity);
        clearThemeReloadLoadingPending(activity);
        showRestartLoading(activity, message, true);
    }

    private static void dismissPendingLauncherReloadLoading() {
        Dialog dialog = sLauncherReloadDialog;
        sLauncherReloadDialog = null;
        if (dialog == null) {
            return;
        }
        try {
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void requestLauncherFrame(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window != null) {
                View decor = window.getDecorView();
                if (decor != null) {
                    decor.setVisibility(View.VISIBLE);
                    decor.requestLayout();
                    decor.invalidate();
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Class<?> launcherClass = Class.forName("com.smartisanos.launcher.J");
            Object launcher = launcherClass.getMethod("getInstance").invoke(null);
            if (launcher == null) {
                return;
            }
            Object surface = launcherClass.getMethod("Oa").invoke(launcher);
            if (surface instanceof View) {
                View view = (View) surface;
                view.setVisibility(View.VISIBLE);
                view.requestLayout();
                view.invalidate();
                try {
                    surface.getClass().getMethod("requestRender").invoke(surface);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void updateDownloadProgressUi(Activity activity,
            UpdateSettingsPage.UpdateDownloadProgress ui, int status, int downloaded, int total) {
        UpdateSettingsPage.updateDownloadManagerProgressUi(ui, status, downloaded, total);
    }

    private static void dismissUpdateDownloadProgress(UpdateSettingsPage.UpdateDownloadProgress ui) {
        UpdateSettingsPage.dismissProgress(ui);
    }

    static final class CachedUpdateDownload {
        final long downloadId;
        final int status;

        CachedUpdateDownload(long downloadId, int status) {
            this.downloadId = downloadId;
            this.status = status;
        }
    }

    private static void installApkFile(Context activity, File file) {
        if (file == null || !file.exists()) {
            SmartisanToast.show(activity, "未找到下载的安装包，请重新下载", Toast.LENGTH_SHORT);
            return;
        }
        if (Build.VERSION.SDK_INT >= 21 && installApkWithPackageInstaller(activity, file)) {
            return;
        }
        Uri uri = apkInstallUri(activity, file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            grantInstallUri(activity, intent, uri);
            activity.startActivity(intent);
        } catch (Throwable t) {
            Intent fallback = new Intent(Intent.ACTION_INSTALL_PACKAGE);
            fallback.setData(uri);
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            fallback.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            fallback.putExtra(Intent.EXTRA_RETURN_RESULT, false);
            try {
                grantInstallUri(activity, fallback, uri);
                activity.startActivity(fallback);
            } catch (Throwable ignored) {
                if (Build.VERSION.SDK_INT >= 21 && installApkWithPackageInstaller(activity, file)) {
                    return;
                }
                SmartisanToast.show(activity, "无法拉起安装程序，请确认系统有应用安装器", Toast.LENGTH_LONG);
            }
        }
    }

    private static Uri apkInstallUri(Context context, File file) {
        disableFileUriDeath();
        return Uri.fromFile(file);
    }

    private static void grantInstallUri(Context context, Intent intent, Uri uri) {
        if (context == null || intent == null || uri == null || !"content".equalsIgnoreCase(uri.getScheme())) {
            return;
        }
        try {
            List<ResolveInfo> targets = context.getPackageManager()
                    .queryIntentActivities(intent, Build.VERSION.SDK_INT >= 23 ? 0x00020000 : 0);
            if (targets == null) {
                return;
            }
            for (int i = 0; i < targets.size(); i++) {
                ResolveInfo info = targets.get(i);
                ActivityInfo activityInfo = info == null ? null : info.activityInfo;
                if (activityInfo != null && activityInfo.packageName != null) {
                    context.grantUriPermission(activityInfo.packageName, uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean installApkWithPackageInstaller(Context context, File file) {
        PackageInstaller.Session session = null;
        InputStream input = null;
        OutputStream output = null;
        try {
            PackageInstaller installer = context.getPackageManager().getPackageInstaller();
            PackageInstaller.SessionParams params =
                    new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            String packageName = packageNameFromArchive(context, file);
            if (packageName != null && packageName.length() > 0) {
                params.setAppPackageName(packageName);
            }
            int sessionId = installer.createSession(params);
            session = installer.openSession(sessionId);
            input = new java.io.FileInputStream(file);
            output = session.openWrite(file.getName(), 0, file.length());
            byte[] buffer = new byte[65536];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            session.fsync(output);
            output.close();
            output = null;
            Intent callback = new Intent(QUICK_SEARCH_INSTALL_ACTION);
            callback.setPackage(context.getPackageName());
            callback.setClassName(context, MaintainedLauncherSettingsHost.QuickSearchInstallReceiver.class.getName());
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, sessionId, callback,
                    Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                            : PendingIntent.FLAG_UPDATE_CURRENT);
            session.commit(pendingIntent.getIntentSender());
            SmartisanToast.showCrossApp(context, "正在准备安装", Toast.LENGTH_SHORT);
            return true;
        } catch (Throwable ignored) {
            try {
                if (session != null) {
                    session.abandon();
                }
            } catch (Throwable ignored2) {
            }
            return false;
        } finally {
            try {
                if (output != null) output.close();
            } catch (Throwable ignored) {
            }
            try {
                if (input != null) input.close();
            } catch (Throwable ignored) {
            }
            try {
                if (session != null) session.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String packageNameFromArchive(Context context, File file) {
        try {
            PackageManager pm = context.getPackageManager();
            android.content.pm.PackageInfo info = pm.getPackageArchiveInfo(file.getAbsolutePath(), 0);
            return info == null ? null : info.packageName;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static final class QuickSearchInstallReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (context == null || intent == null) {
                return;
            }
            if (UPDATE_INSTALL_ACTION.equals(intent.getAction())) {
                String path = intent.getStringExtra(EXTRA_UPDATE_APK_PATH);
                if (!TextUtils.isEmpty(path)) {
                    installApkFile(context, new File(path));
                } else {
                    SmartisanToast.show(context, "未找到下载的安装包，请重新下载", Toast.LENGTH_SHORT);
                }
                return;
            }
            int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
            if (status == PackageInstaller.STATUS_SUCCESS) {
                SmartisanToast.show(context, "安装完成", Toast.LENGTH_SHORT);
                cancelUpdateNotification(context);
                return;
            }
            if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                Intent confirm = intent.getParcelableExtra(Intent.EXTRA_INTENT);
                if (confirm != null) {
                    confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    try {
                        context.startActivity(confirm);
                        return;
                    } catch (Throwable ignored) {
                    }
                    notifyInstallConfirmation(context, confirm);
                    return;
                }
            }
            String message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
            if (TextUtils.isEmpty(message)) {
                message = "无法拉起安装程序，请确认系统有应用安装器";
            }
            notifyUpdateDownload(context, "安装未完成，点击可重试安装", 100, true, newestDownloadedUpdateApk(context));
            SmartisanToast.show(context, message, Toast.LENGTH_LONG);
        }
    }

    private static void notifyUpdateDownload(Context context, String message, int percent, boolean complete) {
        notifyUpdateDownload(context, message, percent, complete, null);
    }

    private static void notifyUpdateDownload(Context context, String message, int percent,
                                             boolean complete, File installFile) {
        notifyUpdateDownload(context, message, percent, complete, installFile, -1);
    }

    private static void notifyUpdateDownload(Context context, String message, int percent,
                                             boolean complete, long downloadId) {
        notifyUpdateDownload(context, message, percent, complete, null, downloadId);
    }

    private static void notifyUpdateDownload(Context context, String message, int percent,
                                             boolean complete, File installFile, long downloadId) {
        try {
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel channel = new NotificationChannel(UPDATE_NOTIFICATION_CHANNEL,
                        "桌面更新下载", NotificationManager.IMPORTANCE_LOW);
                manager.createNotificationChannel(channel);
            }
            Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(context, UPDATE_NOTIFICATION_CHANNEL)
                    : new Notification.Builder(context);
            int icon = context.getApplicationInfo().icon;
            if (icon == 0) {
                icon = android.R.drawable.stat_sys_download;
            }
            builder.setSmallIcon(icon)
                    .setContentTitle("锤子桌面更新")
                    .setContentText(message)
                    .setOngoing(!complete)
                    .setAutoCancel(complete)
                    .setWhen(System.currentTimeMillis())
                    .setShowWhen(true);
            if (complete) {
                PendingIntent installIntent = updateInstallPendingIntent(context, installFile, downloadId);
                if (installIntent != null) {
                    builder.setContentIntent(installIntent);
                    builder.addAction(icon, "安装", installIntent);
                }
            }
            if (!complete) {
                builder.setProgress(100, Math.max(0, percent), percent < 0);
            } else {
                builder.setProgress(0, 0, false);
            }
            manager.notify(UPDATE_NOTIFICATION_ID, builder.build());
        } catch (Throwable ignored) {
        }
    }

    private static void cancelUpdateNotification(Context context) {
        try {
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.cancel(UPDATE_NOTIFICATION_ID);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void cancelPreviousUpdateDownload(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(THEME_DOWNLOAD_PREFS, Context.MODE_PRIVATE);
            long id = prefs.getLong(PREF_UPDATE_DOWNLOAD_ID, -1);
            clearCachedUpdateDownload(context, id);
            if (id != -1) {
                DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
                if (manager != null) {
                    manager.remove(id);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void openApplicationDetailsSettings(Activity activity) {
        if (activity == null) return;
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + activity.getPackageName()));
        if (intent.resolveActivity(activity.getPackageManager()) == null) return;
        try {
            activity.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    static void markSettingsPage(View root, String page) {
        if (root != null && !TextUtils.isEmpty(page)) {
            root.setTag(page);
        }
    }

    private static void saveSettingsPageScrollState(View root) {
        String page = settingsPageId(root);
        if (TextUtils.isEmpty(page)) return;
        ScrollView scrollView = firstScrollView(root);
        if (scrollView == null) return;
        synchronized (sSettingsPageScrollStates) {
            sSettingsPageScrollStates.put(page, scrollView.getScrollY());
        }
        Log.i("SettingsNavigation", "SETTINGS_NAV_SAVE page=" + page + " scrollY="
                + scrollView.getScrollY());
    }

    static int settingsPageScroll(String page) {
        synchronized (sSettingsPageScrollStates) {
            Integer saved = sSettingsPageScrollStates.get(page);
            return saved == null ? -1 : saved;
        }
    }

    private static void restoreSettingsPageScrollState(final View root) {
        final String page = settingsPageId(root);
        if (TextUtils.isEmpty(page)) return;
        final Integer saved;
        synchronized (sSettingsPageScrollStates) {
            saved = sSettingsPageScrollStates.get(page);
        }
        if (saved == null || saved.intValue() <= 0) return;
        Log.i("SettingsNavigation", "SETTINGS_NAV_RESTORE_REQUEST page=" + page
                + " savedY=" + saved.intValue());
        root.post(new Runnable() {
            public void run() {
                final ScrollView scrollView = firstScrollView(root);
                if (scrollView == null) return;
                scrollView.post(new Runnable() {
                    public void run() {
                        int before = scrollView.getScrollY();
                        scrollView.scrollTo(0, saved.intValue());
                        Log.i("SettingsNavigation", "SETTINGS_NAV_RESTORE_APPLIED page="
                                + page + " beforeY=" + before + " afterY="
                                + scrollView.getScrollY() + " range=" + scrollView.getChildCount());
                    }
                });
            }
        });
    }

    static String settingsPageId(View root) {
        if (root == null) return null;
        Object tag = root.getTag();
        if (tag instanceof String && !TextUtils.isEmpty((String) tag)) {
            return (String) tag;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                String childPage = settingsPageId(group.getChildAt(i));
                if (!TextUtils.isEmpty(childPage)) return childPage;
            }
        }
        return null;
    }

    public static void applyDockSlideDirectionPreference(Context context) {
        if (context == null) return;
        try {
            int originalType = Settings.Global.getInt(context.getContentResolver(),
                    "launcher_switching_orientation", 0);
            if (originalType != 0 && originalType != 1) {
                return;
            }
            SharedPreferences prefs = context.getSharedPreferences(
                    "launcher_settings", Context.MODE_PRIVATE);
            int effectiveType = originalType;
            int explicit = prefs.contains(KEY_ONE_HAND_DOCK_FLIP_DIRECTION)
                    ? prefs.getInt(KEY_ONE_HAND_DOCK_FLIP_DIRECTION, -1) : -1;
            if (explicit == 0 || explicit == 1) {
                effectiveType = explicit;
            } else if (prefs.contains(KEY_DOCK_SLIDE_REVERSE_ENABLED)
                    && prefs.getBoolean(KEY_DOCK_SLIDE_REVERSE_ENABLED, false)) {
                effectiveType = originalType == 0 ? 1 : 0;
            }
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            constants.getField("SLIDE_DOCK_ACTION_TYPE").setInt(null, effectiveType);
            applyOneHandHabitPreference(context, prefs, constants);
            Log.i(LOG_TAG, "DOCK_SLIDE_DIRECTION originalType=" + originalType
                    + " explicit=" + explicit
                    + " reverse=" + prefs.getBoolean(KEY_DOCK_SLIDE_REVERSE_ENABLED, false)
                    + " effectiveType=" + effectiveType);
        } catch (Throwable error) {
            Log.w(LOG_TAG, "DOCK_SLIDE_DIRECTION_APPLY_FAILED", error);
        }
    }

    private static void applyOneHandHabitPreference(Context context, SharedPreferences prefs,
                                                    Class<?> constants) {
        if (context == null || prefs == null || constants == null) return;
        try {
            boolean largeScreen = false;
            try {
                largeScreen = constants.getField("ENABLE_LARGE_SCREEN_MODE").getBoolean(null);
            } catch (Throwable ignored) {
            }
            boolean preferLeft;
            if (largeScreen) {
                preferLeft = false;
            } else if (prefs.contains(KEY_ONE_HAND_PREFER_LEFT)) {
                preferLeft = prefs.getBoolean(KEY_ONE_HAND_PREFER_LEFT, false);
            } else {
                int sysHand = 1;
                try {
                    sysHand = Settings.Global.getInt(context.getContentResolver(), "one_hand_mode", 1);
                } catch (Throwable ignored) {
                }
                preferLeft = sysHand == 0;
            }
            Class<?> habitClass = Class.forName("com.smartisanos.launcher.data.Constants$HandHabit");
            Object targetHabit = habitClass.getField(preferLeft ? "LEFT" : "RIGHT").get(null);
            java.lang.reflect.Field habitField = constants.getField("sHandHabit");
            Object previousHabit = habitField.get(null);
            habitField.set(null, targetHabit);
            if (prefs.contains(KEY_ONE_HAND_PREFER_LEFT)) {
                try {
                    Settings.Global.putInt(context.getContentResolver(), "one_hand_mode",
                            preferLeft ? 0 : 1);
                } catch (Throwable ignored) {
                }
            }
            if (previousHabit != targetHabit) {
                // Trigger the original ActivityProxy (J.Xf) -> t.1 -> V.ap() GL dock/gear reposition,
                // matching ja.1.smali:2960-2984. In overlay mode (Launcher is already resumed),
                // enqueue t(J, 100).q(0f) immediately onto the GL thread as well.
                Class<?> activityProxy = Class.forName("com.smartisanos.launcher.J");
                Object ready = activityProxy.getMethod("Ua").invoke(null);
                if (Boolean.TRUE.equals(ready)) {
                    Object instance = activityProxy.getMethod("getInstance").invoke(null);
                    if (instance != null) {
                        boolean dispatchedNow = false;
                        if (context instanceof Activity
                                && LauncherSettingsOverlayHost.isLauncherActivity((Activity) context)) {
                            try {
                                Class<?> taskClass = Class.forName("com.smartisanos.launcher.t");
                                java.lang.reflect.Constructor<?> ctor =
                                        taskClass.getDeclaredConstructor(activityProxy, Integer.TYPE);
                                ctor.setAccessible(true);
                                Object task = ctor.newInstance(instance, Integer.valueOf(100));
                                taskClass.getMethod("q", Float.TYPE).invoke(task, Float.valueOf(0f));
                                dispatchedNow = true;
                            } catch (Throwable ignored) {
                            }
                        }
                        if (!dispatchedNow) {
                            activityProxy.getField("Xf").setBoolean(instance, true);
                        }
                    }
                }
            }
            Log.i(LOG_TAG, "ONE_HAND_HABIT preferLeft=" + preferLeft
                    + " changed=" + (previousHabit != targetHabit));
        } catch (Throwable error) {
            Log.w(LOG_TAG, "ONE_HAND_HABIT_APPLY_FAILED", error);
        }
    }

    static void showBackgroundRuntimePage(final Activity activity) {
        RuntimeSettingsPage.showBackgroundRuntimePage(activity);
    }

    static void trackRuntimeSettings(View root, Resources resources) {
        sBackgroundRuntimePageRoot = new WeakReference<View>(root);
        sBackgroundRuntimePageResources = new WeakReference<Resources>(resources);
    }

    static void updateBackgroundRuntimeStatus(Activity activity, Resources resources,
            View root) {
        RuntimeSettingsPage.updateStatus(activity, resources, root);
    }

    static boolean openAutoStartSettings(Activity activity) {
        if (activity == null) return false;
        final PackageManager packageManager = activity.getPackageManager();
        Intent iqoo = new Intent();
        iqoo.setComponent(new ComponentName("com.iqoo.secure",
                "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"));
        if (startResolvedSettingsActivity(activity, packageManager, iqoo, "iqoo_add_white_list")) return true;
        Intent vivo = new Intent();
        vivo.setComponent(new ComponentName("com.vivo.permissionmanager",
                "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"));
        if (startResolvedSettingsActivity(activity, packageManager, vivo, "vivo_bg_startup")) return true;
        Intent purview = new Intent();
        purview.setComponent(new ComponentName("com.vivo.permissionmanager",
                "com.vivo.permissionmanager.activity.PurviewTabActivity"));
        if (startResolvedSettingsActivity(activity, packageManager, purview, "vivo_purview_tab")) return true;
        Log.i(LOG_TAG, "AUTO_START_OPEN candidate=application_details resolved=unknown startAttempt=true startSuccess=unknown exception=none");
        openApplicationDetailsSettings(activity);
        return false;
    }
    static boolean openSystemBatteryRestriction(Activity activity) {
        if (activity == null) return false;
        String packageName = activity.getPackageName();
        try {
            PowerManager powerManager = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
            if (powerManager != null && powerManager.isIgnoringBatteryOptimizations(packageName)) {
                Intent list = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                if (startResolvedSettingsActivity(activity, activity.getPackageManager(), list,
                        "ignore_battery_optimization_list_allowed")) return true;
                Intent saver = new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS);
                if (startResolvedSettingsActivity(activity, activity.getPackageManager(), saver,
                        "battery_saver_settings_allowed")) return true;
                Intent settings = new Intent(Settings.ACTION_SETTINGS);
                if (startResolvedSettingsActivity(activity, activity.getPackageManager(), settings,
                        "system_settings_allowed")) return true;
                openApplicationDetailsSettings(activity);
                return false;
            }
        } catch (Throwable ignored) {
        }
        Intent request = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
        request.setData(Uri.parse("package:" + packageName));
        if (startResolvedSettingsActivity(activity, activity.getPackageManager(), request,
                "request_ignore_battery_optimizations")) return true;
        Intent list = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
        if (startResolvedSettingsActivity(activity, activity.getPackageManager(), list,
                "ignore_battery_optimization_list")) return true;
        openApplicationDetailsSettings(activity);
        return false;
    }

    private static boolean startResolvedSettingsActivity(Activity activity,
            PackageManager packageManager, Intent intent, String candidate) {
        ResolveInfo resolved = null;
        String event = (candidate.startsWith("iqoo_") || candidate.startsWith("vivo_"))
                ? "AUTO_START_OPEN" : "BATTERY_SETTINGS_OPEN";
        try {
            resolved = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
            Log.i(LOG_TAG, event + " manufacturer=" + Build.MANUFACTURER
                    + " candidate=" + candidate + " resolved=" + (resolved != null)
                    + " startAttempt=false startSuccess=false exception=none");
            if (resolved == null) return false;
            activity.startActivity(intent);
            Log.i(LOG_TAG, event + " manufacturer=" + Build.MANUFACTURER
                    + " candidate=" + candidate + " resolved=true startAttempt=true startSuccess=true exception=none");
            return true;
        } catch (ActivityNotFoundException ignored) {
            Log.i(LOG_TAG, event + " candidate=" + candidate + " resolved="
                    + (resolved != null) + " startAttempt=true startSuccess=false exception=ActivityNotFoundException");
        } catch (SecurityException ignored) {
            Log.i(LOG_TAG, event + " candidate=" + candidate + " resolved="
                    + (resolved != null) + " startAttempt=true startSuccess=false exception=SecurityException");
        } catch (Throwable ignored) {
            Log.i(LOG_TAG, event + " candidate=" + candidate + " resolved="
                    + (resolved != null) + " startAttempt=true startSuccess=false exception=Throwable");
        }
        return false;
    }

    static void showAboutPage(final Activity activity) {
        showAboutPage(activity, true);
    }

    static void showAboutPage(final Activity activity, boolean forward) {
        try {
            final SettingsResourceContext context = createSettingsContext(activity);
            Resources resources = context.getResources();
            View root = AboutPage.create(activity, context);
            setSettingsContentView(activity, context, resources, root, forward);
        } catch (Throwable t) {
            showInfoDialog(activity, "关于我们",
                    "锤子桌面 original-port\n版本：" + appVersion(activity)
                            + "\n包名：" + activity.getPackageName());
        }
    }

    private static void addAboutAppRow(final Activity activity, LinearLayout parent, String title, String subtitle, int color) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 22), 0, dp(activity, 22), 0);
        TextView icon = text(activity, title.substring(0, 1), 22, 0xffffffff, true);
        icon.setGravity(Gravity.CENTER);
        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setColor(color);
        iconBg.setCornerRadius(dp(activity, 4));
        icon.setBackgroundDrawable(iconBg);
        row.addView(icon, new LinearLayout.LayoutParams(dp(activity, 54), dp(activity, 54)));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(activity, 18), 0, dp(activity, 10), 0);
        TextView tvTitle = text(activity, title, 18, 0xff666b76, false);
        TextView tvSub = text(activity, subtitle, 13, 0xffb1b4bb, false);
        tvSub.setSingleLine(true);
        labels.addView(tvTitle, new LinearLayout.LayoutParams(-1, -2));
        labels.addView(tvSub, new LinearLayout.LayoutParams(-1, -2));
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1.0f));

        TextView install = text(activity, "安装", 16, 0xff555d6d, false);
        install.setGravity(Gravity.CENTER);
        GradientDrawable buttonBg = new GradientDrawable();
        buttonBg.setColor(0xfffbfbfb);
        buttonBg.setStroke(1, 0xffd8d8d8);
        buttonBg.setCornerRadius(dp(activity, 4));
        install.setBackgroundDrawable(buttonBg);
        install.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                SmartisanToast.show(activity, "暂无内置安装源", Toast.LENGTH_SHORT);
            }
        });
        row.addView(install, new LinearLayout.LayoutParams(dp(activity, 118), dp(activity, 48)));
        parent.addView(row, new LinearLayout.LayoutParams(-1, dp(activity, 92)));
    }

    private static PendingIntent updateInstallPendingIntent(Context context, File file, long downloadId) {
        if (downloadId == -1 && (file == null || !file.exists())) {
            return null;
        }
        try {
            Intent intent = new Intent(UPDATE_INSTALL_ACTION);
            intent.setClassName(context.getPackageName(),
                    "com.smartisanos.launcher.theme.ThemeChooserActivity");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            if (downloadId != -1) {
                intent.putExtra(EXTRA_UPDATE_DOWNLOAD_ID, downloadId);
            } else {
                intent.putExtra(EXTRA_UPDATE_APK_PATH, file.getAbsolutePath());
            }
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }
            return PendingIntent.getActivity(context, UPDATE_NOTIFICATION_ID, intent, flags);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void notifyInstallConfirmation(Context context, Intent confirm) {
        try {
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null || confirm == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel channel = new NotificationChannel(UPDATE_NOTIFICATION_CHANNEL,
                        "桌面更新下载", NotificationManager.IMPORTANCE_DEFAULT);
                manager.createNotificationChannel(channel);
            }
            confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }
            PendingIntent pendingIntent = PendingIntent.getActivity(context,
                    UPDATE_INSTALL_NOTIFICATION_ID, confirm, flags);
            Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(context, UPDATE_NOTIFICATION_CHANNEL)
                    : new Notification.Builder(context);
            int icon = context.getApplicationInfo().icon;
            if (icon == 0) {
                icon = android.R.drawable.stat_sys_download_done;
            }
            builder.setSmallIcon(icon)
                    .setContentTitle("锤子桌面更新")
                    .setContentText("点击确认安装")
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setWhen(System.currentTimeMillis())
                    .setShowWhen(true)
                    .addAction(icon, "确认安装", pendingIntent);
            manager.notify(UPDATE_INSTALL_NOTIFICATION_ID, builder.build());
        } catch (Throwable ignored) {
        }
    }

    private static File newestDownloadedUpdateApk(Context context) {
        try {
            File dir = context.getExternalFilesDir(null);
            if (dir == null) {
                dir = context.getFilesDir();
            }
            File[] files = dir.listFiles();
            File newest = null;
            if (files != null) {
                for (File file : files) {
                    String name = file.getName();
                    if (file.isFile() && name != null && name.toLowerCase().endsWith(".apk")) {
                        if (newest == null || file.lastModified() > newest.lastModified()) {
                            newest = file;
                        }
                    }
                }
            }
            return newest;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void logFlingUpReset(String reason, boolean rk, boolean sk, boolean tk) {
        String detail = "reason=" + reason + " beforeRk=" + rk + " beforeSk=" + sk + " beforeTk=" + tk
                + " afterRk=false afterSk=false afterTk=false";
        logOperation(null, "FLING_UP_STATE_RESET", detail);
        android.util.Log.d("FlingUpGesture", "FLING_UP_STATE_RESET " + detail);
    }

    static void logOperation(Context ignoredContext, String event, String detail) {
        // Existing diagnostics callers stay side-effect-free here so settings
        // behavior is unchanged.
    }
    private static String formatTime(long time) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(time));
    }

    static void showDesktopBackupPage(final Activity activity, boolean forward) {
        BackupSettingsPage.showDesktopBackupPage(activity, forward);
    }

    private static SettingItemText settingText(Resources resources, View root, String name) {
        View view = find(resources, root, name);
        return view instanceof SettingItemText ? (SettingItemText) view : null;
    }

    static String backupDate(long time) {
        if (time <= 0L) return "暂无";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date(time));
    }

    static void openBackupTree(Activity activity, boolean continueToBackupPreview) {
        sBackupPreviewPendingAfterTreeSelection = continueToBackupPreview;
        if (!ensureStoragePermissionForPicker(activity, STORAGE_PICKER_BACKUP_TREE)) return;
        launchBackupTreePicker(activity);
    }

    /**
     * Old-target Android 8-12 ROMs can reject their vendor DocumentsUI before it
     * receives focus when the launcher has not been granted its declared storage
     * permission.  Android 13+ uses the SAF URI grant only and must not be blocked
     * by the obsolete broad-storage permission.
     */
    private static boolean ensureStoragePermissionForPicker(Activity activity, int picker) {
        if (activity == null || Build.VERSION.SDK_INT < 23 || Build.VERSION.SDK_INT >= 33
                || hasLegacyStoragePermission(activity)) {
            return true;
        }
        sPendingStoragePicker = picker;
        try {
            onSettingsExternalLaunch(activity);
            activity.requestPermissions(new String[] {Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQUEST_BACKUP_STORAGE_PERMISSION);
        } catch (Throwable error) {
            sPendingStoragePicker = STORAGE_PICKER_NONE;
            Log.w(LOG_TAG, "BACKUP_STORAGE_PERMISSION_REQUEST_FAILED", error);
            Resources resources = getMaintainedResources(activity);
            showInfoDialog(activity,
                    getString(resources, "desktop_backup_title", "桌面备份与恢复"),
                    getString(resources, "backup_storage_permission_required",
                            "需要存储空间权限才能打开系统文件管理器。"));
        }
        return false;
    }

    private static boolean hasLegacyStoragePermission(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 23 || Build.VERSION.SDK_INT >= 33) {
            return true;
        }
        try {
            return activity.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void launchBackupTreePicker(Activity activity) {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                    | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
            activity.startActivityForResult(intent, REQUEST_BACKUP_TREE);
        } catch (Throwable error) {
            Log.w(LOG_TAG, "BACKUP_TREE_PICKER_OPEN_FAILED", error);
            Resources resources = getMaintainedResources(activity);
            showInfoDialog(activity,
                    getString(resources, "desktop_backup_title", "桌面备份与恢复"),
                    getString(resources, "file_manager_open_failed", "无法打开系统文件管理器"));
        }
    }

    private static void openRestoreDocument(Activity activity) {
        if (!ensureStoragePermissionForPicker(activity, STORAGE_PICKER_RESTORE_DOCUMENT)) return;
        launchRestoreDocumentPicker(activity);
    }

    private static void launchRestoreDocumentPicker(Activity activity) {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/zip");
            intent.putExtra(Intent.EXTRA_MIME_TYPES,
                    new String[] {"application/zip", "application/octet-stream"});
            activity.startActivityForResult(intent, REQUEST_RESTORE_DOCUMENT);
        } catch (Throwable error) {
            Resources resources = getMaintainedResources(activity);
            showInfoDialog(activity, getString(resources, "restore_from_backup", "从备份恢复"),
                    getString(resources, "file_manager_open_failed", "无法打开系统文件管理器"));
        }
    }

    static void startRestoreFromSavedLocation(Activity activity) {
        openRestoreDocument(activity);
    }

    private static void startRestorePreview(Activity activity, Uri source) {
        Resources resources = getMaintainedResources(activity);
        showBackupProgress(activity, getString(resources, "restore_preparing", "正在准备恢复…"), true);
        DesktopRestoreController.validateSelectedFile(activity, source, restoreListener(activity));
    }

    static void startBackupFromSavedLocation(Activity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(DesktopBackupController.PREFS, 0);
        String value = prefs.getString(DesktopBackupController.KEY_TREE_URI, "");
        if (TextUtils.isEmpty(value)) {
            openBackupTree(activity, true);
            return;
        }
        startBackupPreview(activity, Uri.parse(value));
    }

    private static void startBackupPreview(final Activity activity, Uri treeUri) {
        Resources resources = getMaintainedResources(activity);
        final View pendingRoot = showBackupPreviewPage(activity, null, null, true,
                DesktopBackupController.suggestedBackupName(), null);
        if (pendingRoot == null) return;
        sPendingBackupPreviewRoot = pendingRoot;
        DesktopBackupController.prepareBackupPreview(activity, treeUri,
                backupPreviewListener(activity, resources, pendingRoot));
    }

    static void cancelPendingBackupPreview(Activity activity) {
        if (sPendingBackupPreviewRoot == null) return;
        sPendingBackupPreviewRoot = null;
        DesktopBackupController.cancelRunningBackup();
        DesktopBackupController.discardPreparedBackupPreview(activity);
    }

    interface SingleChoiceListener {
        void onSelected(int which);
    }

    private static DesktopBackupController.Listener backupListener(final Activity activity,
            final Resources resources) {
        return new DesktopBackupController.Listener() {
            public void onState(String state, boolean cancellable) {
                updateBackupProgressMessage(backupStateMessage(resources, state));
            }
            public void onComplete(BackupRestoreResult result) {
                dismissBackupProgress();
                if (!canShowDialog(activity)) return;
                if (result.success) {
                    activity.getSharedPreferences(DesktopBackupController.PREFS, 0).edit()
                            .putBoolean("last_backup_incomplete", false).commit();
                    showInfoDialog(activity,
                            getString(resources, "backup_dialog_title", "桌面备份"),
                            backupResultMessage(resources, result));
                    showDesktopBackupPage(activity, false);
                } else if ("BACKUP_CANCELLED".equals(result.errorCode)) {
                    showDesktopBackupPage(activity, false);
                } else showBackupFailureDialog(activity, resources, result);
            }
        };
    }

    private static void showBackupFailureDialog(final Activity activity, Resources resources,
            BackupRestoreResult result) {
        BackupPreviewPage.showFailureDialog(activity, resources, result);
    }

    private static boolean onBackupActivityResult(Activity activity, int requestCode,
            int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            if (requestCode == REQUEST_BACKUP_TREE) sBackupPreviewPendingAfterTreeSelection = false;
            return true;
        }
        Uri uri = data.getData();
        if (requestCode == REQUEST_BACKUP_TREE) {
            boolean continueToBackupPreview = sBackupPreviewPendingAfterTreeSelection;
            sBackupPreviewPendingAfterTreeSelection = false;
            if (!DesktopBackupController.persistTreePermission(activity, uri, data.getFlags())) {
                Resources resources = getMaintainedResources(activity);
                showInfoDialog(activity,
                        getString(resources, "backup_permission_failed_title", "目录授权失败"),
                        getString(resources, "backup_permission_failed_message", "所选目录没有可持久使用的读写权限，请重新选择。"));
            } else {
                if (continueToBackupPreview) startBackupPreview(activity, uri);
                else showDesktopBackupPage(activity, false);
            }
            return true;
        }
        if (requestCode == REQUEST_RESTORE_DOCUMENT) {
            Resources resources = getMaintainedResources(activity);
            showBackupProgress(activity,
                    getString(resources, "restore_preparing", "正在准备恢复…"), true);
            DesktopRestoreController.validateSelectedFile(activity, uri, restoreListener(activity));
            return true;
        }
        return false;
    }

    private static void savePreparedBackup(final Activity activity, String fileName,
            boolean overwrite) {
        final Resources resources = getMaintainedResources(activity);
        showBackupProgress(activity, getString(resources, "backup_progress", "正在备份桌面…"), true);
        DesktopBackupController.startPreparedBackup(activity, fileName, overwrite,
                backupListener(activity, resources));
    }

    static void confirmStartBackup(final Activity activity, String name) {
        Resources resources = getMaintainedResources(activity);
        String fileName = DesktopBackupController.normalizeBackupFileName(name);
        if (TextUtils.isEmpty(fileName)) {
            showInfoDialog(activity, getString(resources, "backup_name_title", "备份名称"),
                    getString(resources, "backup_name_empty", "请输入备份名称。"));
            return;
        }
        String treeValue = activity.getSharedPreferences(DesktopBackupController.PREFS,
                Context.MODE_PRIVATE).getString(DesktopBackupController.KEY_TREE_URI, "");
        Uri treeUri = TextUtils.isEmpty(treeValue) ? null : Uri.parse(treeValue);
        if (treeUri == null) {
            showInfoDialog(activity, getString(resources, "backup_location_unavailable", "备份位置不可用"),
                    getString(resources, "backup_error_permission_lost", "备份目录授权已失效，请重新选择。"));
            DesktopBackupController.discardPreparedBackupPreview(activity);
            return;
        }
        Uri existing = DesktopBackupController.findTreeBackup(activity, treeUri, fileName);
        if (existing != null) showInfoDialog(activity,
                getString(resources, "backup_name_title", "备份名称"),
                "已保留同名备份，请更换名称后保存。");
        else savePreparedBackup(activity, fileName, false);
    }

    private static DesktopBackupController.PreviewListener backupPreviewListener(
            final Activity activity, final Resources resources, final View pendingRoot) {
        final DesktopBackupController.Listener resultListener = backupListener(activity, resources);
        return new DesktopBackupController.PreviewListener() {
            public void onState(String state, boolean cancellable) {
                resultListener.onState(state, cancellable);
            }
            public void onComplete(BackupRestoreResult result) {
                dismissBackupProgress();
                if (sPendingBackupPreviewRoot != pendingRoot) return;
                sPendingBackupPreviewRoot = null;
                if (!canShowDialog(activity) || pendingRoot.getParent() == null) return;
                showDesktopBackupPage(activity, false);
                if (result != null && !"BACKUP_CANCELLED".equals(result.errorCode)) {
                    showBackupFailureDialog(activity, resources, result);
                }
            }
            public void onPreview(BackupArchiveReader.ValidatedBackup backup,
                    RestoreMergePlanner.Plan plan, String suggestedName) {
                dismissBackupProgress();
                if (sPendingBackupPreviewRoot != pendingRoot) {
                    DesktopBackupController.discardPreparedBackupPreview(activity);
                    return;
                }
                sPendingBackupPreviewRoot = null;
                if (canShowDialog(activity) && pendingRoot.getParent() != null) {
                    showBackupPreviewPage(activity, backup, plan, true, suggestedName, pendingRoot);
                } else DesktopBackupController.discardPreparedBackupPreview(activity);
            }
        };
    }

    private static WeakReference<Activity> sRestoreListenerOwner;
    private static DesktopRestoreController.Listener sRestoreListener;

    private static DesktopRestoreController.Listener restoreListener(Activity activity) {
        DesktopRestoreController.detachListener(sRestoreListener);
        final WeakReference<Activity> owner = new WeakReference<Activity>(activity);
        final Resources resources = getMaintainedResources(activity);
        sRestoreListenerOwner = owner;
        sRestoreListener = new DesktopRestoreController.Listener() {
            private Activity currentActivity() {
                Activity current = owner.get();
                if (sRestoreListener != this || isActivityInvalid(current)) return null;
                synchronized (SETTINGS_BACK_LOCK) {
                    SettingsBackEntry page = sSettingsBackEntry;
                    if (page == null || page.owner.get() != current
                            || (!"DESKTOP_BACKUP".equals(page.page)
                                && !"RESTORE_PREVIEW".equals(page.page))) return null;
                }
                return current;
            }
            public void onState(String state, boolean cancellable) {
                if (currentActivity() != null)
                    updateBackupProgressMessage(restoreStateMessage(resources, state));
            }
            public void onPreview(BackupArchiveReader.ValidatedBackup backup,
                    RestoreMergePlanner.Plan plan) {
                Activity current = currentActivity();
                if (current == null) return;
                dismissBackupProgress();
                showBackupPreviewPage(current, backup, plan, false, backup.sourceName);
            }
            public void onComplete(BackupRestoreResult result) {
                Activity current = currentActivity();
                if (current == null) return;
                dismissBackupProgress();
                if (result != null && !"BACKUP_CANCELLED".equals(result.errorCode)
                        && !result.success) {
                    // Success is reported by the freshly loaded desktop after its
                    // first frame; pre-transition failures report immediately here.
                    showRestoreResultToast(current, result);
                }
            }
        };
        DesktopRestoreController.attachListener(sRestoreListener);
        return sRestoreListener;
    }

    private static View showBackupPreviewPage(final Activity activity,
            final BackupArchiveReader.ValidatedBackup backup, RestoreMergePlanner.Plan plan,
            final boolean creatingBackup, String displayName) {
        return BackupPreviewPage.show(activity, backup, plan, creatingBackup, displayName, null, true);
    }

    private static View showBackupPreviewPage(final Activity activity,
            final BackupArchiveReader.ValidatedBackup backup, RestoreMergePlanner.Plan plan,
            final boolean creatingBackup, String displayName, View existingRoot) {
        return BackupPreviewPage.show(activity, backup, plan, creatingBackup, displayName, existingRoot, true);
    }

    static void confirmStartRestore(final Activity activity) {
        final Resources resources = getMaintainedResources(activity);
        showConfirmDialog(activity,
                getString(resources, "restore_preview_title", "恢复桌面备份"),
                getString(resources, "restore_confirm_message", "恢复会替换当前桌面布局和备份中已有的设置。新安装的应用和有效快捷方式会保留到桌面末尾。备份中有壁纸记录时，桌面壁纸也会恢复。恢复前会保存当前状态，成功后将替换旧的撤销记录，只能撤销本次恢复。"),
                getString(resources, "cancel", "取消"),
                getString(resources, "restore_action", "恢复"), new View.OnClickListener() {
                    public void onClick(View v) {
                        showBackupProgress(activity,
                                getString(resources, "restore_preparing", "正在准备恢复…"), true);
                        DesktopRestoreController.beginPreparedRestore(activity, restoreListener(activity));
                    }
                });
    }

    static void confirmUndoRestore(final Activity activity) {
        final Resources resources = getMaintainedResources(activity);
        showConfirmDialog(activity,
                getString(resources, "undo_last_restore", "撤销上次恢复"),
                getString(resources, "undo_restore_confirm_message", "桌面将恢复到上次恢复操作之前的状态。\n恢复完成后所做的布局和设置修改也会被替换。"),
                getString(resources, "cancel", "取消"),
                getString(resources, "undo_action", "撤销"), new View.OnClickListener() {
                    public void onClick(View v) {
                        showBackupProgress(activity,
                                getString(resources, "restore_original_progress", "正在恢复原桌面…"), false);
                        if (!DesktopRestoreController.beginUndo(activity, restoreListener(activity))) {
                            dismissBackupProgress();
                            showInfoDialog(activity,
                                    getString(resources, "undo_last_restore", "撤销上次恢复"),
                                    getString(resources, "backup_no_undo", "暂无可撤销内容"));
                        }
                    }
                });
    }

    private static String backupStateMessage(Resources resources, String state) {
        if ("WAITING_DATABASE".equals(state) || "EXPORTING_LAYOUT".equals(state)) {
            return getString(resources, "backup_progress_exporting", "正在读取桌面布局…");
        }
        if ("BUILDING_ARCHIVE".equals(state)) {
            return getString(resources, "backup_progress_archiving", "正在生成备份文件…");
        }
        if ("COPYING_TO_DESTINATION".equals(state)) {
            return getString(resources, "backup_progress_copying", "正在保存备份文件…");
        }
        return getString(resources, "backup_progress", "正在备份桌面…");
    }

    private static String restoreStateMessage(Resources resources, String state) {
        if ("CREATING_ROLLBACK".equals(state)) {
            return getString(resources, "restore_rollback_progress", "正在保存当前桌面状态…");
        }
        if ("WAITING_TRANSITION".equals(state)) {
            return getString(resources, "restore_progress", "正在恢复桌面…");
        }
        return getString(resources, "restore_preparing", "正在准备恢复…");
    }

    static String backupResultMessage(Resources resources, BackupRestoreResult result) {
        if (result != null && result.success) {
            return getString(resources, "backup_success", "桌面备份已完成");
        }
        String code = result == null ? "" : result.errorCode;
        if ("BACKUP_METADATA_PENDING".equals(code)) {
            return "备份文件已保存，但完成记录尚未更新，请稍后重试。";
        }
        if ("BACKUP_JOURNAL_CORRUPT".equals(code)) {
            return "备份记录已损坏，已停止备份并保留原记录，请联系开发者处理。";
        }
        if ("BACKUP_JOURNAL_READ_FAILED".equals(code)) {
            return "无法读取备份记录，已停止备份，请检查存储状态后重试。";
        }
        if ("BACKUP_CLEANUP_PENDING".equals(code)) {
            return "上次备份尚未清理完成，请恢复原目录访问权限后重试。";
        }
        if ("BACKUP_NAME_EXISTS".equals(code)) {
            return "已保留同名备份，请更换名称后保存。";
        }
        if ("BACKUP_TREE_LIST_FAILED".equals(code)) {
            return "无法确认目录内已有备份，请重新选择目录后重试。";
        }
        if ("BACKUP_LOCATION_PERMISSION_LOST".equals(code)) {
            return getString(resources, "backup_error_permission_lost", "备份目录授权已失效，请重新选择。");
        }
        if ("BACKUP_LOCATION_READ_ONLY".equals(code)) {
            return getString(resources, "backup_error_read_only", "所选目录不可写，请重新选择或使用每次另存。");
        }
        if ("BACKUP_NO_SPACE".equals(code)) {
            return getString(resources, "backup_error_no_space", "存储空间不足，无法完成备份。");
        }
        if ("BACKUP_VERIFY_FAILED".equals(code)) {
            return getString(resources, "backup_error_verify", "备份文件校验失败。");
        }
        return getString(resources, "backup_error_general", "桌面备份失败，请稍后重试。");
    }

    private static String restoreResultMessage(Resources resources, BackupRestoreResult result) {
        if (result != null && result.success) {
            return getString(resources, "restore_success", "桌面恢复已完成。");
        }
        String code = result == null ? "" : result.errorCode;
        if (code != null && (code.startsWith("RESTORE_JOURNAL_") || "RESTORE_INTERRUPTED".equals(code))) {
            return DesktopRestoreController.restoreMessage(code);
        }
        if ("RESTORE_OPERATION_BUSY".equals(code)) {
            return getString(resources, "restore_error_busy", "桌面正在执行其他设置，请稍后再试。");
        }
        if ("RESTORE_FORMAT_TOO_NEW".equals(code)) {
            return getString(resources, "restore_error_too_new", "该备份由更高版本创建，请升级桌面后恢复。");
        }
        if ("RESTORE_CHECKSUM_FAILED".equals(code)) {
            return getString(resources, "restore_error_checksum", "备份文件校验失败，无法恢复。");
        }
        if ("RESTORE_FILE_UNREADABLE".equals(code)) {
            return getString(resources, "restore_error_unreadable", "无法读取所选备份文件。");
        }
        if ("RESTORE_ROLLBACK_FAILED".equals(code)) {
            return getString(resources, "restore_error_undo", "无法撤销上次恢复。");
        }
        if ("RESTORE_ROLLBACK_CREATE_FAILED".equals(code)) {
            return getString(resources, "restore_error_rollback_create", "无法创建恢复前状态，桌面未作修改。");
        }
        return getString(resources, "restore_error_invalid", "备份文件无效或已损坏。");
    }

    private static String pendingRestoreMessage(Resources resources, String code) {
        if (code != null && code.startsWith("RESTORE_JOURNAL_")) {
            return DesktopRestoreController.restoreMessage(code);
        }
        if ("UNDO_COMPLETE".equals(code)) {
            return getString(resources, "undo_success", "已撤销上次桌面恢复。");
        }
        if ("RESTORE_COMPLETE".equals(code)) {
            return getString(resources, "restore_success", "桌面恢复已完成。");
        }
        if ("RESTORE_ROLLED_BACK".equals(code)) {
            return getString(resources, "restore_failed_rolled_back", "桌面恢复失败，已恢复到操作前状态。");
        }
        if ("RESTORE_RECOVERY_ROLLED_BACK".equals(code)) {
            return getString(resources, "restore_interrupted_rolled_back", "上次桌面恢复被中断，已恢复到操作前状态。");
        }
        if ("RESTORE_ROLLBACK_FAILED".equals(code)) {
            return getString(resources, "restore_error_undo", "无法撤销上次恢复。");
        }
        return code;
    }

    /** Shows restore feedback through the original launcher bottom-toast manager. */
    public static void showRestoreStatusToast(Context context, String statusCode) {
        if (context == null || TextUtils.isEmpty(statusCode)) return;
        Resources resources;
        try {
            resources = settingsResources(context);
        } catch (Throwable ignored) {
            resources = context.getResources();
        }
        showOriginalLauncherToast(context, pendingRestoreMessage(resources, statusCode));
    }

    /** Used only for errors that occur before a restore can cold-reload Home. */
    public static void showRestoreResultToast(Context context, BackupRestoreResult result) {
        if (context == null || result == null) return;
        Resources resources;
        try {
            resources = settingsResources(context);
        } catch (Throwable ignored) {
            resources = context.getResources();
        }
        showOriginalLauncherToast(context, restoreResultMessage(resources, result));
    }

    private static void consumeDeferredRestoreStatusToast(Context context) {
        if (context == null) return;
        SharedPreferences prefs = context.getSharedPreferences(
                DesktopBackupController.PREFS, Context.MODE_PRIVATE);
        String status = prefs.getString("pending_restore_toast", "");
        if (TextUtils.isEmpty(status)) return;
        // Commit before display: a process restart while the Toast is visible must
        // not replay an already delivered result on the next desktop launch.
        prefs.edit().remove("pending_restore_toast").commit();
        showRestoreStatusToast(context, status);
    }

    private static void showOriginalLauncherToast(Context context, String message) {
        if (TextUtils.isEmpty(message)) return;
        try {
            // Bb is the original ToastManager. It serializes replacement toasts and
            // preserves the Smartisan large-screen ToastSmt branch when applicable.
            Class.forName("com.smartisanos.launcher.Bb")
                    .getMethod("h", String.class, Integer.TYPE)
                    .invoke(null, message, Integer.valueOf(Toast.LENGTH_SHORT));
        } catch (Throwable ignored) {
            try {
                SmartisanToast.show(context.getApplicationContext(), message, Toast.LENGTH_SHORT);
            } catch (Throwable ignoredAgain) {
            }
        }
    }

    private static void showBackupProgress(final Activity activity, String message,
            final boolean cancellableBeforeTransition) {
        BackupPreviewPage.showProgress(activity, message, cancellableBeforeTransition);
    }

    private static void updateBackupProgressMessage(String message) {
        BackupPreviewPage.updateProgressMessage(message);
    }

    private static void dismissBackupProgress() {
        BackupPreviewPage.dismissProgress();
    }

    static void showDynamicWeatherPage(final Activity activity) {
        WeatherSettingsPage.showDynamicWeatherPage(activity);
    }

    private static void writeDiagnosticSnapshot(Context context, String reason) {
        if (context == null) {
            return;
        }
        logOperation(context, "DEVICE", "reason=" + reason
                + ", manufacturer=" + Build.MANUFACTURER + ", brand=" + Build.BRAND
                + ", model=" + Build.MODEL + ", device=" + Build.DEVICE
                + ", sdk=" + Build.VERSION.SDK_INT + ", release=" + Build.VERSION.RELEASE);
        try {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            ResolveInfo resolvedHome = context.getPackageManager().resolveActivity(home, 0);
            String component = resolvedHome == null || resolvedHome.activityInfo == null ? "null"
                    : resolvedHome.activityInfo.packageName + "/" + resolvedHome.activityInfo.name;
            logOperation(context, "HOME", "default_component=" + component);
        } catch (Throwable t) {
            logOperation(context, "HOME", "query_failed " + shortError(t));
        }
        logOperation(context, "THEME_STATE", themeDiagnosticState(context));
        try {
            Intent launcher = new Intent(Intent.ACTION_MAIN);
            launcher.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> packageManagerApps = context.getPackageManager()
                    .queryIntentActivities(launcher, PackageManager.MATCH_DISABLED_COMPONENTS);
            logOperation(context, "APP_ENUM", "package_manager_count="
                    + (packageManagerApps == null ? 0 : packageManagerApps.size()));
            if (Build.VERSION.SDK_INT >= 21) {
                LauncherApps launcherApps = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
                List<UserHandle> profiles = launcherApps == null ? null : launcherApps.getProfiles();
                logOperation(context, "APP_ENUM", "profile_count=" + (profiles == null ? 0 : profiles.size()));
                if (launcherApps != null && profiles != null) {
                    for (UserHandle profile : profiles) {
                        List<LauncherActivityInfo> activities = launcherApps.getActivityList(null, profile);
                        logOperation(context, "APP_ENUM", "profile_user=" + userIdentifier(profile)
                                + ", activity_count=" + (activities == null ? 0 : activities.size()));
                    }
                }
            }
        } catch (Throwable t) {
            logOperation(context, "APP_ENUM", "snapshot_failed " + shortError(t));
        }
    }

    private static String themeDiagnosticState(Context context) {
        if (context == null) {
            return "context=null";
        }
        String primary = null;
        String settings = null;
        String system = null;
        String global = null;
        try {
            primary = context.getSharedPreferences("com.smartisanos.launcher_prefs", 0)
                    .getString("launcher_theme", null);
        } catch (Throwable ignored) {
        }
        try {
            settings = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .getString("launcher_theme", null);
        } catch (Throwable ignored) {
        }
        try {
            system = Settings.System.getString(context.getContentResolver(), "launcher_theme");
        } catch (Throwable ignored) {
        }
        try {
            global = Settings.Global.getString(context.getContentResolver(), "launcher_theme");
        } catch (Throwable ignored) {
        }
        return "effective=" + currentTheme(context) + ", prefs=" + primary
                + ", settings=" + settings + ", system=" + system + ", global=" + global;
    }

    static boolean requireLauncherNetwork(Context context) {
        if (LauncherNetworkPolicy.isEnabled()) return true;
        SmartisanToast.show(context, getString(context, "launcher_network_required",
                "Enable Launcher network access in OCD Settings"), Toast.LENGTH_SHORT);
        return false;
    }

    static void showOcdOptionsPage(final Activity activity) {
        showOcdOptionsPage(activity, true);
    }

    static void showOcdOptionsPage(final Activity activity, final boolean forward) {
        OcdSettingsPage.showOcdOptionsPage(activity, forward);
    }

    static void applyLauncherNetworkSetting(Activity activity, SettingItemSwitch item, boolean enabled) {
        LauncherNetworkPolicy.setEnabled(activity.getApplicationContext(), enabled);
        scheduleUpdateBadgeCheck(activity, 0L);
        item.setCheckedAnimated(enabled);
    }

    static void showQuickDesktopSettingsPage(final Activity activity) {
        QuickDesktopSettingsHost.show(activity);
    }
    static void showStatusBarSettingsPage(final Activity activity) {
        StatusBarSettingsHost.show(activity);
    }
    static void showSearchVerticalGesturesPage(final Activity activity) {
        GestureSettingsPage.showSearchVerticalGesturesPage(activity);
    }

    static void showInfoDialog(final Activity activity, String title, String message) {
        final Dialog dialog = new Dialog(activity);
        LinearLayout root = new LinearLayout(activity);
        prepareSmartisanDialogRoot(activity, root);

        TextView titleView = smartisanDialogTitle(activity, title);
        titleView.setGravity(Gravity.CENTER);
        root.addView(titleView, new LinearLayout.LayoutParams(-1, dp(activity, 53)));

        root.addView(smartisanDivider(activity), new LinearLayout.LayoutParams(-1, 1));

        final boolean longMessage = message != null
                && (message.length() > 420 || message.split("\\n", -1).length > 12);
        TextView messageView = text(activity, message, longMessage ? 13 : 14, 0xff666666, false);
        messageView.setGravity(Gravity.LEFT | Gravity.TOP);
        messageView.setLineSpacing(dp(activity, 4), 1.08f);
        messageView.setPadding(dp(activity, 26), dp(activity, 20), dp(activity, 26), dp(activity, 20));
        if (longMessage) {
            ScrollView messageScroll = new ScrollView(activity);
            messageScroll.setFillViewport(false);
            messageScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            messageScroll.setVerticalScrollBarEnabled(true);
            messageScroll.addView(messageView, new ScrollView.LayoutParams(-1, -2));
            int maxHeight = Math.max(dp(activity, 260),
                    activity.getResources().getDisplayMetrics().heightPixels - dp(activity, 330));
            root.addView(messageScroll, new LinearLayout.LayoutParams(-1, maxHeight));
        } else {
            root.addView(messageView, new LinearLayout.LayoutParams(-1, -2));
        }

        root.addView(smartisanDivider(activity), new LinearLayout.LayoutParams(-1, 1));

        TextView ok = smartisanDialogActionButton(activity,
                getString(getMaintainedResources(activity), "activity_title_confirm", "确定"),
                true, 0);
        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        root.addView(ok, new LinearLayout.LayoutParams(-1, dp(activity, 47)));

        setSmartisanDialogContent(dialog, root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
        }
        showDialogWithNavigation(dialog);
        Window shown = dialog.getWindow();
        if (shown != null) {
            int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
            int width = Math.min(dp(activity, 380), screenWidth - dp(activity, 32));
            shown.setLayout(width, -2);
        }
    }

    static String appVersion(Context context) {
        try {
            android.content.pm.PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            if (info.versionName != null && info.versionName.length() > 0) {
                return info.versionName + " (" + info.versionCode + ")";
            }
            return String.valueOf(info.versionCode);
        } catch (Throwable ignored) {
            return "unknown";
        }
    }

    static String appVersionName(Context context) {
        try {
            android.content.pm.PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return info.versionName == null ? "" : info.versionName;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static int appVersionCode(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionCode;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static void click(Context context, Resources resources, View root, String idName, View.OnClickListener listener) {
        View view = find(resources, root, idName);
        if (view != null) {
            if (view instanceof SettingItemSwitch
                    && "setting_dynamic_weather".equals(idName)) {
                ((SettingItemSwitch) view).setLabelNavigationEnabled(true);
            }
            view.setOnClickListener(guardedSettingsClick(idName, listener));
            view.setClickable(true);
        }
    }

    static void armSettingsClickGuard() {
        sSettingsClickBlockedUntil = android.os.SystemClock.uptimeMillis() + SETTINGS_CLICK_GUARD_MS;
    }

    private static boolean isSettingsClickGuardActive(String source) {
        long remain = sSettingsClickBlockedUntil - android.os.SystemClock.uptimeMillis();
        if (remain > 0L) {
            Log.d(LOG_TAG, "Ignore early settings click: " + source + ", remain=" + remain + "ms");
            logOperation(null, "CLICK_BLOCKED", source + ", remain=" + remain + "ms");
            return true;
        }
        return false;
    }

    private static View.OnClickListener guardedSettingsClick(final String source, final View.OnClickListener listener) {
        return new View.OnClickListener() {
            public void onClick(View v) {
                if (listener == null || isSettingsClickGuardActive(source)) {
                    return;
                }
                logOperation(v == null ? null : v.getContext(), "CLICK", source);
                listener.onClick(v);
            }
        };
    }

    static void hide(Resources resources, View root, String idName) {
        View view = find(resources, root, idName);
        if (view != null) {
            view.setVisibility(View.GONE);
        }
    }

    static View find(Resources resources, View root, String idName) {
        int id = resources.getIdentifier(idName, "id", SETTINGS_PKG);
        return id == 0 ? null : root.findViewById(id);
    }

    private static View.OnClickListener toastClick(final Context context, final String message) {
        return new View.OnClickListener() {
            public void onClick(View v) {
                SmartisanToast.show(context, message, Toast.LENGTH_SHORT);
            }
        };
    }

    private static Bitmap assetBitmap(Context context, String name) {
        try {
            InputStream in = context.getAssets().open(name);
            try {
                return BitmapFactory.decodeStream(in);
            } finally {
                in.close();
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Bitmap sampledAssetBitmap(Context context, String name, int targetW, int targetH) {
        String key = name + "#" + targetW + "x" + targetH;
        synchronized (sThemePreviewCache) {
            Bitmap cached = sThemePreviewCache.get(key);
            if (cached != null && !cached.isRecycled()) {
                return cached;
            }
        }
        InputStream in = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            in = context.getAssets().open(name);
            BitmapFactory.decodeStream(in, null, bounds);
            try {
                in.close();
            } catch (Throwable ignored) {
            }
            in = null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, targetW, targetH);
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            in = context.getAssets().open(name);
            Bitmap bitmap = BitmapFactory.decodeStream(in, null, options);
            if (bitmap != null) {
                synchronized (sThemePreviewCache) {
                    sThemePreviewCache.put(key, bitmap);
                }
            }
            return bitmap;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static int sampleSize(int width, int height, int targetW, int targetH) {
        int sample = 1;
        if (width <= 0 || height <= 0 || targetW <= 0 || targetH <= 0) {
            return sample;
        }
        while ((width / (sample * 2)) >= targetW && (height / (sample * 2)) >= targetH) {
            sample *= 2;
        }
        return sample;
    }

    private static Bitmap themePreviewBitmap(Context context, String themeId) {
        String[] candidates = themePreviewCandidates(context, themeId);
        for (int i = 0; i < candidates.length; i++) {
            Bitmap bitmap = sampledAssetBitmap(context, candidates[i], 180, 210);
            if (bitmap != null) {
                return bitmap;
            }
        }
        return null;
    }

    private static String[] themePreviewCandidates(Context context, String themeId) {
        int mode = readLauncherMode(context);
        return new String[]{
                "theme_preview/" + themeId + "/" + mode + "/trident_S.jpg",
                "theme_preview/" + themeId + "/12/trident_S.jpg",
                "theme_preview/" + themeId + "/20/trident_S.jpg",
                "theme_preview/" + themeId + "/" + mode + "/delta_L.jpg",
        };
    }

    static Bitmap cachedThemePreviewBitmap(Context context, String themeId) {
        String[] candidates = themePreviewCandidates(context, themeId);
        for (int i = 0; i < candidates.length; i++) {
            String key = candidates[i] + "#180x210";
            synchronized (sThemePreviewCache) {
                Bitmap bitmap = sThemePreviewCache.get(key);
                if (bitmap != null && !bitmap.isRecycled()) {
                    return bitmap;
                }
            }
        }
        return null;
    }

    static void requestThemePreview(final Context context, final String themeId,
                                            final ImageView preview) {
        if (context != null) ensureThemeMemoryCallbacks(context);
        if (context == null || TextUtils.isEmpty(themeId)) {
            return;
        }
        final String key = themeId + "#" + readLauncherMode(context);
        Bitmap cached = cachedThemePreviewBitmap(context, themeId);
        if (cached != null) {
            preview.setImageBitmap(cached);
            preview.setTag("loaded:" + key);
            return;
        }
        synchronized (sThemePreviewFetchPending) {
            ArrayList<WeakReference<ImageView>> waiting = sThemePreviewFetchPending.get(key);
            if (waiting != null) {
                for (WeakReference<ImageView> reference : waiting) {
                    if (reference.get() == preview) return;
                }
                waiting.add(new WeakReference<ImageView>(preview));
                return;
            }
            waiting = new ArrayList<WeakReference<ImageView>>();
            waiting.add(new WeakReference<ImageView>(preview));
            sThemePreviewFetchPending.put(key, waiting);
        }
        final Context app = context.getApplicationContext() == null
                ? context : context.getApplicationContext();
        THEME_PREVIEW_FETCH_EXECUTOR.execute(new Runnable() {
            public void run() {
                try {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                    final Bitmap bitmap = themePreviewBitmap(app, themeId);
                    final ArrayList<WeakReference<ImageView>> waiting;
                    synchronized (sThemePreviewFetchPending) {
                        waiting = sThemePreviewFetchPending.remove(key);
                    }
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        public void run() {
                            if (waiting == null || bitmap == null) return;
                            for (WeakReference<ImageView> reference : waiting) {
                                ImageView target = reference.get();
                                if (target != null && target.isAttachedToWindow()
                                        && ("pending:" + key).equals(target.getTag())) {
                                    target.setImageBitmap(bitmap);
                                    target.setTag("loaded:" + key);
                                }
                            }
                        }
                    });
                } catch (RuntimeException error) {
                    Log.w(LOG_TAG, "THEME_PREVIEW_LOAD_FAILED theme=" + themeId, error);
                    synchronized (sThemePreviewFetchPending) {
                        sThemePreviewFetchPending.remove(key);
                    }
                }
            }
        });
    }

    static Bitmap thumbnailFramedPreviewBitmap(Resources resources, Bitmap source) {
        int width = 180;
        int height = 210;
        Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        RectF frameRect = new RectF(0, 0, width, height);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        canvas.drawRoundRect(frameRect, 9, 9, paint);
        if (source != null && source.getWidth() > 0 && source.getHeight() > 0) {
            Rect dst = new Rect(12, 12, width - 12, height - 12);
            Rect src = centerCropRect(source.getWidth(), source.getHeight(), dst.width(), dst.height());
            canvas.drawBitmap(source, src, dst, paint);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        paint.setColor(Color.argb(35, 0, 0, 0));
        canvas.drawRoundRect(new RectF(1, 1, width - 1, height - 1), 9, 9, paint);
        paint.setStyle(Paint.Style.FILL);
        return out;
    }

    static Bitmap drawableBitmap(Resources resources, int drawableId) {
        try {
            Drawable drawable = resources.getDrawable(drawableId);
            int width = Math.max(1, drawable.getIntrinsicWidth());
            int height = Math.max(1, drawable.getIntrinsicHeight());
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, width, height);
            drawable.draw(canvas);
            return bitmap;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Bitmap wallpaperTextureBitmap() {
        int size = 96;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        int inset = 0;
        canvas.save();
        canvas.clipRect(inset, inset, size - inset, size - inset);
        paint.setColor(Color.rgb(42, 46, 47));
        canvas.drawRect(inset, inset, size - inset, size - inset, paint);

        paint.setAntiAlias(false);
        for (int i = inset; i < size - inset; i += 3) {
            int alpha = 18 + (i % 9);
            paint.setColor(Color.argb(alpha, 255, 255, 255));
            canvas.drawLine(i, inset, i, size - inset, paint);
            paint.setColor(Color.argb(alpha, 0, 0, 0));
            canvas.drawLine(inset, i, size - inset, i, paint);
        }
        for (int y = inset; y < size - inset; y += 2) {
            for (int x = inset + (y % 4); x < size - inset; x += 4) {
                int alpha = 10 + ((x + y) % 16);
                paint.setColor(Color.argb(alpha, 255, 255, 255));
                canvas.drawPoint(x, y, paint);
            }
        }
        canvas.restore();
        return bitmap;
    }

    private static Bitmap wallpaperSettingBitmap(Context context, Resources resources) {
        int width = 256;
        int height = 233;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);

        paint.setColor(Color.TRANSPARENT);
        canvas.drawRect(0, 0, width, height, paint);

        paint.setColor(Color.WHITE);
        RectF topTab = new RectF(70, 0, 186, 18);
        RectF bottomTab = new RectF(70, height - 18, 186, height);
        canvas.drawRoundRect(topTab, 4, 4, paint);
        canvas.drawRoundRect(bottomTab, 4, 4, paint);

        Rect texture = new Rect(22, 18, width - 22, height - 18);
        Bitmap selected = selectedWallpaperThumbnail(context);
        if (selected != null) {
            Rect src = centerCropRect(selected.getWidth(), selected.getHeight(), texture.width(), texture.height());
            canvas.drawBitmap(selected, src, texture, paint);
        } else {
            paint.setColor(Color.rgb(34, 38, 39));
            canvas.drawRect(texture, paint);
            paint.setAntiAlias(false);
            for (int x = texture.left; x < texture.right; x += 4) {
                paint.setColor(Color.argb(22 + (x % 12), 255, 255, 255));
                canvas.drawLine(x, texture.top, x, texture.bottom, paint);
            }
            for (int y = texture.top; y < texture.bottom; y += 4) {
                paint.setColor(Color.argb(26 + (y % 12), 0, 0, 0));
                canvas.drawLine(texture.left, y, texture.right, y, paint);
            }
            paint.setAntiAlias(true);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        paint.setColor(Color.argb(80, 0, 0, 0));
        canvas.drawRect(texture, paint);
        paint.setStyle(Paint.Style.FILL);
        return bitmap;
    }

    private static String selectedWallpaperUri(Context context) {
        if (context == null) {
            return "";
        }
        String uri = "";
        if (isWallpaperReady(context, WALLPAPER_PREFS)) {
            uri = ignoreDeletedWallpaperCopy(context, readWallpaperUriFromPrefs(context, WALLPAPER_PREFS));
            if (uri.length() > 0) {
                return uri;
            }
        }
        if (isWallpaperReady(context, "com.smartisanos.launcher_prefs")) {
            uri = ignoreDeletedWallpaperCopy(context,
                    readWallpaperUriFromPrefs(context, "com.smartisanos.launcher_prefs"));
            if (uri.length() > 0) {
                return uri;
            }
        }
        uri = localGaussianWallpaperUri(context);
        if (uri.length() > 0) {
            return uri;
        }
        uri = ignoreDeletedWallpaperCopy(context, readWallpaperUriFromSettings(context, false));
        if (uri.length() > 0) {
            return uri;
        }
        uri = ignoreDeletedWallpaperCopy(context, readWallpaperUriFromSettings(context, true));
        if (uri.length() > 0) {
            return uri;
        }
        return localLauncherWallpaperUri(context);
    }

    private static String ignoreDeletedWallpaperCopy(Context context, String value) {
        if (value.length() == 0) return value;
        Uri uri = Uri.parse(value);
        String path = uri.getPath();
        if (!"file".equals(uri.getScheme()) || path == null) return value;
        File file = new File(path);
        String name = file.getName();
        // A compatibility preference may still point to a private copy deleted during restore.
        if (("launcher_wallpaper.jpg".equals(name) || name.startsWith("launcher_wallpaper_"))
                && file.equals(new File(context.getFilesDir(), name)) && !file.exists()) {
            return "";
        }
        return value;
    }

    private static String readWallpaperUriFromPrefs(Context context, String prefs) {
        try {
            SharedPreferences shared = context.getSharedPreferences(prefs, Context.MODE_PRIVATE);
            String uri = shared.getString(PREF_WALLPAPER_URI, "");
            if (uri == null || uri.length() == 0) {
                uri = shared.getString(KEY_DESKTOP_WALLPAPER_URI, "");
            }
            if (uri == null || uri.length() == 0) {
                uri = shared.getString(KEY_LOCKSCREEN_BACKGROUND, "");
            }
            return uri == null ? "" : uri;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String readWallpaperUriFromSettings(Context context, boolean global) {
        try {
            String uri = global
                    ? Settings.Global.getString(context.getContentResolver(), PREF_WALLPAPER_URI)
                    : Settings.System.getString(context.getContentResolver(), PREF_WALLPAPER_URI);
            if (uri == null || uri.length() == 0) {
                uri = global
                        ? Settings.Global.getString(context.getContentResolver(), KEY_DESKTOP_WALLPAPER_URI)
                        : Settings.System.getString(context.getContentResolver(), KEY_DESKTOP_WALLPAPER_URI);
            }
            if (uri == null || uri.length() == 0) {
                uri = global
                        ? Settings.Global.getString(context.getContentResolver(), KEY_LOCKSCREEN_BACKGROUND)
                        : Settings.System.getString(context.getContentResolver(), KEY_LOCKSCREEN_BACKGROUND);
            }
            return uri == null ? "" : uri;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String localLauncherWallpaperUri(Context context) {
        try {
            File file = new File(context.getFilesDir(), "launcher_wallpaper.jpg");
            if (file.exists() && file.length() > 0) {
                return Uri.fromFile(file).toString();
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static boolean isWallpaperReady(Context context, String prefs) {
        try {
            return context.getSharedPreferences(prefs, Context.MODE_PRIVATE)
                    .getBoolean(PREF_WALLPAPER_READY, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String localGaussianWallpaperUri(Context context) {
        try {
            File file = new File(context.getFilesDir(), "gaussian_wallpaper.png");
            if (file.exists() && file.length() > 0) {
                return Uri.fromFile(file).toString();
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static String newestLocalWallpaperUri(Context context) {
        try {
            File launcher = new File(context.getFilesDir(), "launcher_wallpaper.jpg");
            File gaussian = new File(context.getFilesDir(), "gaussian_wallpaper.png");
            boolean launcherOk = launcher.exists() && launcher.length() > 0;
            boolean gaussianOk = gaussian.exists() && gaussian.length() > 0;
            if (launcherOk && (!gaussianOk || launcher.lastModified() >= gaussian.lastModified())) {
                return Uri.fromFile(launcher).toString();
            }
            if (gaussianOk) {
                return Uri.fromFile(gaussian).toString();
            }
            if (launcherOk) {
                return Uri.fromFile(launcher).toString();
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static Bitmap selectedWallpaperThumbnail(Context context) {
        if (context == null) {
            return null;
        }
        String uri = selectedWallpaperUri(context);
        try {
            if (uri != null && uri.length() > 0) {
                Bitmap bitmap = decodeUriBitmap(context, Uri.parse(uri), 256);
                if (bitmap != null) {
                    return bitmap;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            String path = context.getSharedPreferences(WALLPAPER_PREFS, Context.MODE_PRIVATE)
                    .getString(PREF_WALLPAPER_THUMB, "");
            if (path != null && path.length() > 0) {
                Bitmap bitmap = BitmapFactory.decodeFile(path);
                if (bitmap != null) {
                    return bitmap;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Rect centerCropRect(int srcW, int srcH, int dstW, int dstH) {
        if (srcW <= 0 || srcH <= 0 || dstW <= 0 || dstH <= 0) {
            return new Rect(0, 0, Math.max(1, srcW), Math.max(1, srcH));
        }
        float srcRatio = (float) srcW / srcH;
        float dstRatio = (float) dstW / dstH;
        if (srcRatio > dstRatio) {
            int cropW = Math.max(1, Math.round(srcH * dstRatio));
            int left = (srcW - cropW) / 2;
            return new Rect(left, 0, left + cropW, srcH);
        }
        int cropH = Math.max(1, Math.round(srcW / dstRatio));
        int top = (srcH - cropH) / 2;
        return new Rect(0, top, srcW, top + cropH);
    }

    private static Bitmap themeLargePreviewBitmap(Context context, String themeId) {
        int mode = readLauncherMode(context);
        String[] candidates = new String[]{
                "theme_preview/" + themeId + "/" + mode + "/delta_L.jpg",
                "theme_preview/" + themeId + "/" + mode + "/trident_L.jpg",
                "theme_preview/" + themeId + "/12/delta_L.jpg",
                "theme_preview/" + themeId + "/20/delta_L.jpg"
        };
        for (int i = 0; i < candidates.length; i++) {
            Bitmap bitmap = assetBitmap(context, candidates[i]);
            if (bitmap != null) {
                return bitmap;
            }
        }
        return null;
    }

    private static String themeLargePreviewKey(Context context, Resources resources, String themeId) {
        return themeId + ":" + readLauncherMode(context) + ":" + resources.getDisplayMetrics().densityDpi;
    }

    private static void requestThemeLargePreview(final Activity activity, final Resources resources,
            final String themeId, ImageView preview) {
        ensureThemeMemoryCallbacks(activity);
        final String key = themeLargePreviewKey(activity, resources, themeId);
        final Object requestToken = new Object();
        preview.setTag(requestToken);
        Bitmap cached = sThemeLargePreviewCache.get(key);
        if (cached != null) {
            preview.setImageBitmap(cached);
            return;
        }
        preview.setImageDrawable(null);
        final Context app = activity.getApplicationContext();
        final WeakReference<Activity> owner = new WeakReference<Activity>(activity);
        final WeakReference<ImageView> target = new WeakReference<ImageView>(preview);
        THEME_PREVIEW_FETCH_EXECUTOR.execute(new Runnable() {
            @Override public void run() {
                if (target.get() == null) return;
                final Bitmap bitmap = maskedThemeLargePreviewBitmapCached(app, resources, themeId);
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override public void run() {
                        Activity currentOwner = owner.get();
                        ImageView currentTarget = target.get();
                        if (currentOwner != null && !currentOwner.isDestroyed()
                                && !currentOwner.isFinishing() && currentTarget != null
                                && currentTarget.isAttachedToWindow()
                                && key.equals(themeLargePreviewKey(currentOwner, resources, themeId))
                                && currentTarget.getTag() == requestToken && bitmap != null) {
                            currentTarget.setImageBitmap(bitmap);
                        }
                    }
                });
            }
        });
    }

    private static Bitmap maskedThemeLargePreviewBitmapCached(Context context, Resources resources, String themeId) {
        String key = themeLargePreviewKey(context, resources, themeId);
        synchronized (sThemeLargePreviewCache) {
            Bitmap cached = sThemeLargePreviewCache.get(key);
            if (cached != null) return cached;
        }
        Bitmap source = themeLargePreviewBitmap(context, themeId);
        Bitmap masked = source == null ? null : maskedThemeLargePreviewBitmap(resources, source);
        if (source != null && masked != source) source.recycle();
        synchronized (sThemeLargePreviewCache) {
            if (masked != null) sThemeLargePreviewCache.put(key, masked);
        }
        return masked;
    }

    private static Bitmap maskedThemeLargePreviewBitmap(Resources resources, Bitmap source) {
        if (source == null) {
            return null;
        }
        Bitmap frame = null;
        try {
            int frameId = drawable(resources, "theme_preview_detail_phone_white");
            if (frameId != 0) {
                frame = drawableBitmap(resources, frameId);
            }
        } catch (Throwable ignored) {
        }
        if (frame == null || frame.getWidth() <= 0 || frame.getHeight() <= 0) {
            return source;
        }

        int width = frame.getWidth();
        int height = frame.getHeight();
        int[] framePixels = new int[width * height];
        frame.getPixels(framePixels, 0, width, 0, 0, width, height);
        boolean[] screenMask = new boolean[width * height];
        Rect screenBounds = new Rect(width, height, 0, 0);

        for (int y = 0; y < height; y++) {
            int row = y * width;
            int leftOpaque = -1;
            int rightOpaque = -1;
            for (int x = 0; x < width; x++) {
                if (Color.alpha(framePixels[row + x]) > 10) {
                    if (leftOpaque < 0) {
                        leftOpaque = x;
                    }
                    rightOpaque = x;
                }
            }
            if (leftOpaque < 0 || rightOpaque <= leftOpaque) {
                continue;
            }
            for (int x = leftOpaque + 1; x < rightOpaque; x++) {
                if (Color.alpha(framePixels[row + x]) < 245) {
                    screenMask[row + x] = true;
                    if (x < screenBounds.left) screenBounds.left = x;
                    if (x + 1 > screenBounds.right) screenBounds.right = x + 1;
                    if (y < screenBounds.top) screenBounds.top = y;
                    if (y + 1 > screenBounds.bottom) screenBounds.bottom = y + 1;
                }
            }
        }

        if (screenBounds.isEmpty()) {
            return source;
        }

        Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        canvas.drawBitmap(source, null, screenBounds, paint);
        Rect contentBounds = new Rect(screenBounds);
        contentBounds.left += Math.max(2, width / 90);
        contentBounds.right -= Math.max(2, width / 90);
        contentBounds.top += Math.max(8, height / 55);
        contentBounds.bottom -= Math.max(6, height / 80);
        if (contentBounds.width() > 0 && contentBounds.height() > 0) {
            canvas.drawBitmap(source, null, contentBounds, paint);
        }

        int[] outPixels = new int[width * height];
        out.getPixels(outPixels, 0, width, 0, 0, width, height);
        for (int i = 0; i < outPixels.length; i++) {
            if (!screenMask[i]) {
                outPixels[i] = 0;
            }
        }
        out.setPixels(outPixels, 0, width, 0, 0, width, height);
        return out;
    }

    public static boolean isTransparentThemeWithWallpaper(Context context, boolean originalTransparentVal) {
        return originalTransparentVal || isTransparentThemeEnabled(context);
    }

    private static String currentTheme(Context context) {
        // The native theme manager owns the applied selection. ROM Settings
        // mirrors can be readable but unwritable and retain an earlier value.
        try {
            Class<?> manager = Class.forName("com.smartisanos.launcher.theme.X");
            java.lang.reflect.Field selected = manager.getDeclaredField("Zt");
            selected.setAccessible(true);
            Object theme = selected.get(null);
            if (theme != null) {
                Object id = theme.getClass().getField("mId").get(theme);
                if (id instanceof String && !TextUtils.isEmpty((String) id)
                        && !"smartisan_theme_trans".equals(id)) return (String) id;
            }
        } catch (ReflectiveOperationException error) {
            Log.w(LOG_TAG, "RUNTIME_THEME_UNAVAILABLE", error);
        }
        try {
            Class<?> cls = Class.forName("com.smartisanos.launcher.data.O");
            Object value = cls.getMethod("j", android.content.ContentResolver.class)
                    .invoke(null, context.getContentResolver());
            if (value instanceof String && ((String) value).length() > 0) {
                String theme = (String) value;
                if (!"smartisan_theme_trans".equals(theme)) {
                    return theme;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            String value = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .getString("launcher_theme", "");
            if (value != null && value.length() > 0 && !"smartisan_theme_trans".equals(value)) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        try {
            String value = context.getSharedPreferences("com.smartisanos.launcher_prefs", 0)
                    .getString("launcher_theme", "smartisan_theme_black");
            if (value != null && value.length() > 0 && !"smartisan_theme_trans".equals(value)) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        return "smartisan_theme_black";
    }

    static void toggleIconIllumination(final Activity activity, SettingItemSwitch item) {
        boolean previous = IconIlluminationCompat.enabled(activity);
        boolean selected = !previous;
        if (selected && !IconIlluminationCompat.supported(activity)) {
            SmartisanToast.show(activity, "此设备不支持图标感应光影", Toast.LENGTH_LONG);
            return;
        }
        if (!IconIlluminationCompat.setEnabled(activity, selected)) {
            SmartisanToast.show(activity, "设置保存失败，请重试", Toast.LENGTH_LONG);
            return;
        }
        item.setCheckedAnimated(selected);
        if (LauncherColdReloadCoordinator.beginIconIlluminationReload(activity)) {
            activity.finish();
            activity.overridePendingTransition(0, 0);
        } else {
            IconIlluminationCompat.setEnabled(activity, previous);
            item.setCheckedAnimated(previous);
            SmartisanToast.show(activity, "桌面重载未启动，请返回桌面后重试", Toast.LENGTH_LONG);
        }
    }

    static String iconSourceSubtitle(Context context) {
        IconSourceManager.Selection selection = IconSourceManager.get(context);
        if (selection.type == IconSourceManager.Type.IMPROVED) {
            return getString(context, "improved_icon_text", "改进版图标");
        }
        if (selection.type == IconSourceManager.Type.PACK) {
            return IconPackManager.getIconPackLabel(context, selection.packageName);
        }
        return getString(context, "default_icon_text", "默认图标");
    }

    static String defaultIconShapeSubtitle(Context context) {
        return DefaultIconCircleRenderer.isCircleEnabled(context)
                ? getString(context, "default_icon_shape_circle", "圆形")
                : getString(context, "default_icon_shape_follow_app", "跟随应用");
    }

    static boolean sameIconSource(IconSourceManager.Selection one, IconSourceManager.Selection two) {
        if (one == null || two == null || one.type != two.type) return false;
        return one.type != IconSourceManager.Type.PACK
                || TextUtils.equals(one.packageName, two.packageName);
    }

    static void refreshGlobalIconPreview(final Activity activity, final Context context, final Resources resources,
                                                 final LinearLayout preview, final IconSourceManager.Selection temporary) {
        preview.removeAllViews();
        final int generation = ++sIconPreviewGeneration;
        preview.setTag(Integer.valueOf(generation));
        final IconPreviewRepository repository = IconPreviewRepository.get(activity);
        List<ResolveInfo> apps = previewSampleApps(activity, temporary);
        for (int i = 0; i < apps.size(); i++) {
            final ResolveInfo info = apps.get(i);
            LinearLayout cell = new LinearLayout(context);
            cell.setGravity(Gravity.CENTER);
            cell.setOrientation(LinearLayout.VERTICAL);
            final ImageView icon = new ImageView(context);
            icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            icon.setImageDrawable(safeDrawable(resources, drawable(resources, "ic_add_icon_plus")));
            cell.addView(icon, new LinearLayout.LayoutParams(dp(context, 52), dp(context, 52)));
            TextView name = text(context, String.valueOf(info.loadLabel(activity.getPackageManager())), 11, 0xff6d7079, false);
            name.setSingleLine(true);
            name.setGravity(Gravity.CENTER);
            cell.addView(name, new LinearLayout.LayoutParams(dp(context, 82), dp(context, 28)));
            preview.addView(cell, new LinearLayout.LayoutParams(0, -1, 1f));
            final ActivityInfo ai = info == null ? null : info.activityInfo;
            if (ai == null) continue;
            IconSourceManager.Selection selection = temporary == null
                    ? IconSourceManager.get(activity) : temporary;
            String type = selection.type == IconSourceManager.Type.PACK ? "PACK"
                    : selection.type == IconSourceManager.Type.IMPROVED ? "IMPROVED" : "DEFAULT";
            IconPreviewRepository.ImprovedCandidate candidate =
                    repository.resolveImprovedCandidate(ai.packageName, ai.name);
            String sourceId = selection.type == IconSourceManager.Type.IMPROVED
                    ? candidate.sourceId
                    : (selection.packageName == null ? "" : selection.packageName);
            IconPreviewRepository.IconRenderKey key = new IconPreviewRepository.IconRenderKey(
                    ai.packageName, ai.name, 0L, type, sourceId,
                    packageVersionStamp(activity, ai.packageName), dp(context, 52),
                    activity.getResources().getDisplayMetrics().densityDpi, 1);
            final java.lang.ref.WeakReference<ImageView> iconRef = new java.lang.ref.WeakReference<ImageView>(icon);
            final java.lang.ref.WeakReference<LinearLayout> previewRef = new java.lang.ref.WeakReference<LinearLayout>(preview);
            repository.request(key, IconPreviewRepository.Priority.P0_VISIBLE,
                    new IconPreviewRepository.DrawableLoader() {
                        public Drawable load() {
                            return effectiveIconDrawable(activity.getApplicationContext(), info, resources, temporary);
                        }
                    }, new IconPreviewRepository.Callback() {
                        public void onIconReady(String resultKey, Bitmap bitmap) {
                            LinearLayout targetPreview = previewRef.get();
                            ImageView targetIcon = iconRef.get();
                            Object tag = targetPreview == null ? null : targetPreview.getTag();
                            if (!(tag instanceof Integer) || ((Integer) tag).intValue() != generation
                                    || targetIcon == null || bitmap == null) return;
                            targetIcon.setImageBitmap(bitmap);
                        }
                    });
        }
    }

    private static List<ResolveInfo> previewSampleApps(Context context, IconSourceManager.Selection temporary) {
        ArrayList<ResolveInfo> result = new ArrayList<ResolveInfo>();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = queryLauncherActivitiesWithProfiles(context.getPackageManager(), intent, 0);

        String[][] targetCategories = new String[][]{
                new String[]{"dialtacts", "dialer", "phoneactivity", "com.android.phone", "com.android.contacts", "com.smartisanos.phone"},
                new String[]{"mms", "messaging", "message", "com.android.mms"},
                new String[]{"notes", "notepad", "memo", "note", "com.smartisanos.notes", "com.coloros.note"}
        };

        for (int cat = 0; cat < targetCategories.length && result.size() < 3; cat++) {
            String[] tokens = targetCategories[cat];
            for (int i = 0; apps != null && i < apps.size(); i++) {
                ResolveInfo info = apps.get(i);
                ActivityInfo ai = info == null ? null : info.activityInfo;
                if (ai == null || !shouldShowIconEntry(info) || hasManualIconOverride(context, ai)) continue;
                if (containsActivity(result, ai)) continue;
                String key = (ai.packageName + " " + ai.name).toLowerCase(Locale.US);
                String label = "";
                try {
                    CharSequence loaded = info.loadLabel(context.getPackageManager());
                    label = loaded == null ? "" : loaded.toString().trim().toLowerCase(Locale.US);
                } catch (Throwable ignored) {}
                boolean match = false;
                for (String token : tokens) {
                    if (key.contains(token) || label.contains(token)) {
                        match = true;
                        break;
                    }
                }
                if (match) {
                    result.add(info);
                    break;
                }
            }
        }

        if (result.size() < 3 && apps != null) {
            for (int i = 0; i < apps.size() && result.size() < 3; i++) {
                ResolveInfo info = apps.get(i);
                ActivityInfo ai = info == null ? null : info.activityInfo;
                if (ai != null && shouldShowIconEntry(info) && !hasManualIconOverride(context, ai) && !containsActivity(result, ai)) {
                    result.add(info);
                }
            }
        }
        return result;
    }

    private static boolean containsActivity(List<ResolveInfo> infos, ActivityInfo wanted) {
        for (int i = 0; i < infos.size(); i++) {
            ActivityInfo current = infos.get(i) == null ? null : infos.get(i).activityInfo;
            if (current != null && TextUtils.equals(current.packageName, wanted.packageName)
                    && TextUtils.equals(current.name, wanted.name)) return true;
        }
        return false;
    }

    public enum ApplyReason {
        USER_SELECTION,
        RESTORE,
        NETWORK_RECOVERED
    }

    static void applyGlobalIconSource(final Activity context, final IconSourceManager.Selection selection) {
        if (context == null) return;
        final Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
        final IconSourceManager.Selection previousSelection = IconSourceManager.get(app);
        final IconSourceManager.Selection targetSelection = selection == null
                ? IconSourceManager.Selection.defaultIcon() : selection;
        final boolean sourceChanged = previousSelection.type != targetSelection.type
                || !TextUtils.equals(previousSelection.packageName, targetSelection.packageName);

        persistGlobalIconSelection(context, targetSelection);
        reconcileCurrentGlobalIconSource(context, ApplyReason.USER_SELECTION, sourceChanged);
        if (targetSelection.type == IconSourceManager.Type.IMPROVED) {
            ICON_HUB_RECOVERY_REQUEST.set(new java.lang.ref.WeakReference<>(context));
            syncIconHub(app);
        }
    }

    public static void persistGlobalIconSelection(final Context context, final IconSourceManager.Selection selection) {
        if (context == null) return;
        final Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
        final IconSourceManager.Selection targetSelection = selection == null
                ? IconSourceManager.Selection.defaultIcon() : selection;
        IconSourceManager.set(app, targetSelection);
        invalidateActiveIconAdapter(true);
    }

    public static void reconcileCurrentGlobalIconSource(final Context context, final ApplyReason reason, final boolean sourceChanged) {
        if (context == null) return;
        IconRasterDiagnostics.markIconLifecycle(
                reason == ApplyReason.RESTORE ? "RESTORE" : "HOT");
        final Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
        final IconSourceManager.Selection targetSelection = IconSourceManager.get(app);

        new Thread(new Runnable() {
            public void run() {
                try {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                    if (targetSelection.type == IconSourceManager.Type.PACK) {
                        IconPackManager.preloadSelectedIconPack(app);
                    }
                    Intent intent = new Intent(Intent.ACTION_MAIN);
                    intent.addCategory(Intent.CATEGORY_LAUNCHER);
                    List<ResolveInfo> apps = queryLauncherActivitiesWithProfiles(app.getPackageManager(), intent, 0);
                    java.util.LinkedHashSet<String> changed = new java.util.LinkedHashSet<String>();
                    Resources resources = targetSelection.type == IconSourceManager.Type.IMPROVED
                            ? settingsResources(app) : null;
                    int applicationCount = 0;
                    for (int i = 0; apps != null && i < apps.size(); i++) {
                        ResolveInfo info = apps.get(i);
                        ActivityInfo ai = info == null ? null : info.activityInfo;
                        if (ai == null || !shouldShowIconEntry(info)) continue;
                        applicationCount++;
                        RedirectIconInfo redirect = RedirectIconDB.getRedirectIconInfo(app,
                                ai.packageName, ai.name);
                        String mode = RedirectIconDB.modeOf(redirect);

                        if (reason == ApplyReason.USER_SELECTION && sourceChanged
                                && targetSelection.type != IconSourceManager.Type.IMPROVED
                                && !RedirectIconDB.MODE_CUSTOM.equals(mode)
                                && !RedirectIconDB.MODE_AUTO.equals(mode)) {
                            RedirectIconDB.updateAutoIcon(app, ai.packageName, ai.name);
                            mode = RedirectIconDB.MODE_AUTO;
                            changed.add(ai.packageName);
                        }

                        if (reason == ApplyReason.RESTORE && !RedirectIconDB.MODE_AUTO.equals(mode)) {
                            continue;
                        }

                        if (targetSelection.type == IconSourceManager.Type.IMPROVED) {
                            com.smartisanos.home.settings.icons.IconPreviewRepository.ImprovedCandidate
                                    candidate = com.smartisanos.home.settings.icons.IconPreviewRepository
                                    .get(app).resolveImprovedCandidate(ai.packageName, ai.name);
                            scheduleSmartisanIconFetch(app, ai.packageName);
                            if (candidate.exists && !TextUtils.isEmpty(candidate.sourceId)
                                    && !candidate.sourceId.equals(ai.packageName)) {
                                scheduleSmartisanIconFetch(app, candidate.sourceId);
                            }
                            if (smartisanIconDrawableCachedOnly(app, info, resources) != null) {
                                changed.add(ai.packageName);
                            }
                        } else {
                            changed.add(ai.packageName);
                        }
                    }
                    Log.i(LOG_TAG, "RESTORE_ICON_SOURCE_RECONCILE source=" + targetSelection.type
                            + " reason=" + reason + " applicationCount=" + applicationCount + " changedCount=" + changed.size());
                    final java.util.ArrayList<String> finalChanged = new java.util.ArrayList<String>(changed);
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        public void run() {
                            if (context instanceof Activity) {
                                refreshIconPackSubtitle((Activity) context);
                            }
                            applyIconChanges(app, finalChanged);
                            invalidateActiveIconAdapter(true);
                        }
                    });
                } catch (Throwable error) {
                    Log.e(LOG_TAG, "Global icon background task failed", error);
                }
            }
        }).start();
    }

    static String iconSizeSubtitle(Context context) {
        int adjustment = normalizeIconSizePercent(readIconSizePercent(context)) - 100;
        return adjustment == 0 ? adjustmentDefaultLabel(context)
                : (adjustment > 0 ? "+" : "") + adjustment;
    }

    static int readIconSizePercent(Context context) {
        int percent = 100;
        try {
            SharedPreferences prefs = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE);
            if (prefs.contains(KEY_LAUNCHER_ICON_SIZE)) {
                percent = prefs.getInt(KEY_LAUNCHER_ICON_SIZE, 100);
            } else {
                SharedPreferences launcherPrefs =
                        context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE);
                if (launcherPrefs.contains(KEY_LAUNCHER_ICON_SIZE)) {
                    percent = launcherPrefs.getInt(KEY_LAUNCHER_ICON_SIZE, 100);
                } else {
                    try {
                        percent = Settings.Global.getInt(context.getContentResolver(), KEY_LAUNCHER_ICON_SIZE, 100);
                    } catch (Throwable ignored) {
                        percent = Settings.System.getInt(context.getContentResolver(), KEY_LAUNCHER_ICON_SIZE, 100);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return normalizeIconSizePercent(percent);
    }

    static int normalizeIconSizePercent(int percent) {
        if (percent == 0) {
            return 100;
        }
        if (percent == 1) {
            return 110;
        }
        if (percent == 2) {
            return 120;
        }
        if (percent < 50) {
            return 50;
        }
        if (percent > 150) {
            return 150;
        }
        return percent;
    }

    static String desktopTextSizeSubtitle(Context context) {
        int adjustment = readDesktopTextSize(context);
        return adjustment == 0 ? adjustmentDefaultLabel(context)
                : (adjustment > 0 ? "+" : "") + adjustment;
    }

    static int readDesktopTextSize(Context context) {
        try {
            int value = Math.max(0, Math.min(10, context.getSharedPreferences(
                    "launcher_settings", Context.MODE_PRIVATE)
                    .getInt(KEY_DESKTOP_TEXT_SIZE, 0)));
            return ((value + 1) / 2) * 2;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static String adjustmentDefaultLabel(Context context) {
        Resources resources;
        try {
            resources = createSettingsContext(context).getResources();
        } catch (Throwable ignored) {
            resources = context.getResources();
        }
        return getString(resources, "adjustment_default_value", "默认");
    }

    private static TextView iconSizeLabel(Context context, String text) {
        TextView label = new TextView(context);
        label.setGravity(Gravity.CENTER);
        label.setSingleLine(true);
        label.setText(text);
        label.setTextColor(0xff9d9fa6);
        label.setTextSize(12);
        return label;
    }

    private static TextView iconSizePreviewText(Context context, String text, int textSize) {
        TextView view = new TextView(context);
        view.setGravity(Gravity.CENTER);
        view.setSingleLine(true);
        view.setText(text);
        view.setTextColor(0xff4d5a73);
        view.setTextSize(textSize);
        view.setTypeface(null, android.graphics.Typeface.NORMAL);
        return view;
    }

    static View smartisanDivider(Context context) {
        View view = new View(context);
        bindSurfaceColor(view, 0xffdfdfdf, 0xff32323b);
        return view;
    }

    static void bindSurfaceColor(View view, int light, int darkColor) {
        SettingsAppearance.bind(view, new SettingsAppearance.Palette() {
            @Override
            public void apply(View target, boolean dark) {
                SettingsAppearance.background(
                    target, new android.graphics.drawable.ColorDrawable(dark ? darkColor : light));
            }
        },
                isSettingsDarkMode(view.getContext()));
    }

    private static void bindLabelColor(TextView label, int light, int darkColor) {
        SettingsAppearance.bind(label, new SettingsAppearance.Palette() {
            @Override
            public void apply(View target, boolean dark) {
                ((TextView) target).setTextColor(dark ? darkColor : light);
            }
        }, isSettingsDarkMode(label.getContext()));
    }

    static void prepareSmartisanDialogRoot(Context context, LinearLayout root) {
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, 0, 0, 0);
        SettingsAppearance.bind(root, new SettingsAppearance.Palette() {
            @Override
            public void apply(View target, boolean dark) {
                GradientDrawable background = new GradientDrawable();
                background.setColor(dark ? 0xff222228 : 0xffffffff);
                background.setCornerRadius(SettingsAppearance.cornerRadius(context));
                background.setStroke(Math.max(1, dp(context, 1) / 2), dark ? 0xff34343d : 0xffdedee1);
                SettingsAppearance.background(target, background);
            }
        }, isSettingsDarkMode(context));
        prepareFloatingPanel(context, root);
    }

    private static void prepareFloatingPanel(Context context, View panel) {
        // Draw the system shadow outside the panel while clipping child
        // highlights to its rounded outline.
        panel.setElevation(dp(context, 3));
        panel.setClipToOutline(true);
    }

    static void setSmartisanDialogContent(Dialog dialog, LinearLayout panel) {
        Context context = panel.getContext();
        FrameLayout surface = new FrameLayout(context);
        surface.setClipChildren(false);
        surface.setClipToPadding(false);
        int side = dp(context, 8);
        surface.setPadding(side, dp(context, 5), side, dp(context, 10));
        surface.addView(panel, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
        dialog.setContentView(surface);
    }

    private static int smartisanDialogContentPadding(Context context) {
        return dp(context, 24);
    }

    static TextView smartisanDialogActionButton(Context context, String text, boolean primary, int side) {
        TextView button = new TextView(context);
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(true);
        button.setText(text);
        button.setTextSize(14);
        button.setTypeface(null, android.graphics.Typeface.NORMAL);
        SettingsAppearance.bind(button, new SettingsAppearance.Palette() {
            @Override
            public void apply(View target, boolean dark) {
                ((TextView) target).setTextColor(dark
                        ? (primary ? 0xff7ca0f8 : 0xffd4d4dc)
                        : (primary ? 0xff5f8fe9 : 0xff5f6268));
                SettingsAppearance.background(target, smartisanButtonBackground(context, side, dark));
            }
        }, isSettingsDarkMode(context));
        return button;
    }

    /** Shared SmartisanDialog title bar: 53dp, #f2f2f2 (dark: #272730), centered 18sp bold. */
    static TextView smartisanDialogTitle(Context context, String title) {
        TextView view = text(context, title, 18, 0xff5c5c5c, true);
        view.setGravity(Gravity.CENTER);
        SettingsAppearance.bind(view, new SettingsAppearance.Palette() {
            @Override
            public void apply(View target, boolean dark) {
                ((TextView) target).setTextColor(dark ? 0xffeaeaf0 : 0xff5c5c5c);
                SettingsAppearance.background(target, new android.graphics.drawable.ColorDrawable(
                        dark ? 0xff272730 : 0xfff2f2f2));
            }
        }, isSettingsDarkMode(context));
        return view;
    }

    private static Drawable smartisanButtonBackground(Context context, int side, boolean dark) {
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                smartisanButtonShape(context, side, true, dark));
        states.addState(new int[]{}, smartisanButtonShape(context, side, false, dark));
        return states;
    }

    private static Drawable smartisanButtonShape(
            Context context, int side, boolean pressed, boolean dark) {
        int[] colors = dark
                ? (pressed ? new int[]{0xff323c52, 0xff2b3447} : new int[]{0xff282830, 0xff222229})
                : (pressed ? new int[]{0xffe8eefb, 0xffdfe8f8} : new int[]{0xfff2f2f2, 0xffebebeb});
        GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
        float radius = SettingsAppearance.cornerRadius(context);
        if (side < 0) {
            drawable.setCornerRadii(new float[]{0, 0, 0, 0, 0, 0, radius, radius});
        } else if (side > 0) {
            drawable.setCornerRadii(new float[]{0, 0, 0, 0, radius, radius, 0, 0});
        } else {
            drawable.setCornerRadii(new float[]{0, 0, 0, 0, radius, radius, radius, radius});
        }
        return drawable;
    }

    private static Drawable iconSizeSeekBarProgress(Context context) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xffc9c9c9);
        background.setCornerRadius(dp(context, 2));
        background.setSize(1, dp(context, 4));

        GradientDrawable progress = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xff79a7f3, 0xff5f8fe9});
        progress.setCornerRadius(dp(context, 2));
        progress.setSize(1, dp(context, 4));

        android.graphics.drawable.ClipDrawable clip =
                new android.graphics.drawable.ClipDrawable(progress, Gravity.LEFT, android.graphics.drawable.ClipDrawable.HORIZONTAL);
        android.graphics.drawable.LayerDrawable layer =
                new android.graphics.drawable.LayerDrawable(new Drawable[]{background, clip});
        layer.setId(0, android.R.id.background);
        layer.setId(1, android.R.id.progress);
        int inset = dp(context, 5);
        layer.setLayerInset(0, inset, dp(context, 15), inset, dp(context, 15));
        layer.setLayerInset(1, inset, dp(context, 15), inset, dp(context, 15));
        return layer;
    }

    private static Drawable iconSizeSeekBarThumb(Context context) {
        int size = dp(context, 24);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float cx = size / 2f;
        float cy = size / 2f;
        paint.setColor(0x26000000);
        canvas.drawCircle(cx, cy + dp(context, 1), dp(context, 10), paint);
        paint.setColor(0xffffffff);
        canvas.drawCircle(cx, cy, dp(context, 10), paint);
        paint.setColor(0xff5f8fe9);
        canvas.drawCircle(cx, cy, dp(context, 7), paint);
        paint.setColor(0x66ffffff);
        canvas.drawCircle(cx - dp(context, 3), cy - dp(context, 4), dp(context, 2), paint);
        return new android.graphics.drawable.BitmapDrawable(context.getResources(), bitmap);
    }

    private static TextView dialogButton(Context context, String text) {
        TextView button = new TextView(context);
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(true);
        button.setText(text);
        button.setTextColor(0xff9d4d45);
        button.setTextSize(17);
        return button;
    }

    private static void refreshIconSizeSubtitle(Activity activity, int percent) {
        try {
            refreshIconSizeSubtitleInTree(activity.getWindow().getDecorView(), percent);
        } catch (Throwable ignored) {
        }
    }

    private static boolean refreshIconSizeSubtitleInTree(View view, int percent) {
        if (view == null) {
            return false;
        }
        Object tag = view.getTag();
        if (TAG_ICON_SIZE_SUBTITLE.equals(tag) && view instanceof TextView) {
            ((TextView) view).setText(normalizeIconSizePercent(percent) + "%");
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (refreshIconSizeSubtitleInTree(group.getChildAt(i), percent)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void applyRuntimeIconSizePercent(int oldPercent, int newPercent) {
        oldPercent = normalizeIconSizePercent(oldPercent);
        newPercent = normalizeIconSizePercent(newPercent);
        if (oldPercent <= 0 || oldPercent == newPercent) {
            return;
        }
        float scale = ((float) newPercent) / ((float) oldPercent);
        try {
            Class.forName("com.smartisanos.launcher.data.LayoutPropertyAdapter")
                    .getMethod("setUserIconScale", Float.TYPE)
                    .invoke(null, ((float) newPercent) / 100.0f);
        } catch (Throwable ignored) {
        }
        try {
            Class<?> constants = Class.forName("com.smartisanos.launcher.data.Constants");
            java.lang.reflect.Field mapField = constants.getDeclaredField("layoutPropertyMap");
            mapField.setAccessible(true);
            Object value = mapField.get(null);
            if (!(value instanceof Map)) {
                return;
            }
            Map map = (Map) value;
            for (Object item : map.values()) {
                scaleLayoutProperty(item, scale);
            }
        } catch (Throwable ignored) {
        }
        try {
            Object mainView = Class.forName("com.smartisanos.launcher.view.Eb")
                    .getMethod("getInstance").invoke(null);
            if (mainView != null) {
                mainView.getClass().getMethod("requestLayout").invoke(mainView);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void scaleLayoutProperty(Object property, float scale) {
        if (property == null || scale <= 0f) {
            return;
        }
        // PAGE_1_3X3_MODE_FOLDER owns an independent, resolution-adapted base.
        // A cold reload must not feed the desktop 50/100/150 percent back into it.
        if (com.smartisanos.launcher.data.FolderVisualGeometry
                .isFolderLayoutProperty(property)) {
            return;
        }
        try {
            scaleFloatField(property, "icon_size_origin", scale);
            scaleFloatField(property, "icon_size_with_shadow", scale);
            scaleFloatField(property, "icon_size_origin_resize", scale);
            // The special desktop-settings node keeps its own renderer but shares
            // the one externally applied user-size setting with ordinary icons.
            scaleFloatField(property, "setting_button", scale);
            scaleIntField(property, "name_off_set_y", (1f + scale) * 0.5f);
            Class.forName("com.smartisanos.launcher.data.LayoutPropertyAdapter")
                    .getMethod("scaleFolderPreviewForIconSize", Object.class, Float.TYPE)
                    .invoke(null, property, scale);
        } catch (Throwable ignored) {
        }
    }

    private static void scaleFloatField(Object target, String name, float scale) {
        try {
            java.lang.reflect.Field field = target.getClass().getField(name);
            field.setFloat(target, field.getFloat(target) * scale);
        } catch (Throwable ignored) {
        }
    }

    private static void scaleIntField(Object target, String name, float scale) {
        try {
            java.lang.reflect.Field field = target.getClass().getField(name);
            field.setInt(target, Math.round(field.getInt(target) * scale));
        } catch (Throwable ignored) {
        }
    }

    static boolean saveIconSizePercent(Context context, int oldPercent, int percent) {
        percent = normalizeIconSizePercent(percent);
        boolean persisted = false;
        try {
            persisted = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_LAUNCHER_ICON_SIZE, percent)
                    .commit();
        } catch (Throwable ignored) {
        }
        if (!persisted) {
            logOperation(context, "ICON_SIZE_PERSIST_FAILED", "old=" + oldPercent + ",new=" + percent);
            return false;
        }
        try {
            context.getSharedPreferences("com.smartisanos.launcher_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_LAUNCHER_ICON_SIZE, percent)
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            Settings.System.putInt(context.getContentResolver(), KEY_LAUNCHER_ICON_SIZE, percent);
        } catch (Throwable ignored) {
        }
        try {
            Settings.Global.putInt(context.getContentResolver(), KEY_LAUNCHER_ICON_SIZE, percent);
        } catch (Throwable ignored) {
        }
        notifyOriginalConfigChanged(KEY_LAUNCHER_ICON_SIZE);
        if (context instanceof Activity) {
            refreshIconSizeSubtitle((Activity) context, percent);
            if (!com.smartisanos.launcher.reload.LauncherColdReloadCoordinator
                    .beginIconSizeReload(context, oldPercent, percent)) {
                logOperation(context, "ICON_SIZE_RELOAD_FAILED",
                        "old=" + oldPercent + ",new=" + percent);
                return false;
            }
        }
        return true;
    }

    private static void markPendingIconSizeRuntimeChange(Context context, int oldPercent, int percent) {
        try {
            context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(PREF_ICON_SIZE_RUNTIME_DIRTY, oldPercent != percent)
                    .putInt(PREF_ICON_SIZE_RUNTIME_OLD, normalizeIconSizePercent(oldPercent))
                    .putInt(PREF_ICON_SIZE_RUNTIME_NEW, normalizeIconSizePercent(percent))
                    .commit();
        } catch (Throwable ignored) {
        }
    }

    public static void clearPendingIconSizeRuntimeChange(Context context) {
        try {
            context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(PREF_ICON_SIZE_RUNTIME_DIRTY, false)
                    .commit();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized void maybeApplyLauncherIconSize(Context context) {
        try {
            if (sIconSizeAppliedThisProcess) {
                return;
            }
            sIconSizeAppliedThisProcess = true;
            android.content.SharedPreferences prefs =
                    context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE);
            int newPercent = normalizeIconSizePercent(readIconSizePercent(context));
            com.smartisanos.launcher.reload.LauncherColdReloadCoordinator
                    .reportIconSizeConfigRead(newPercent);
            prefs.edit().putBoolean(PREF_ICON_SIZE_RUNTIME_DIRTY, false).commit();
            if (newPercent == 100) {
                return;
            }
            // Every launcher process starts from the unscaled XML layout map.
            // Reapply the saved percentage once, regardless of the previous process.
            applyRuntimeIconSizePercent(100, newPercent);
            rebuildLauncherLayoutForIconSize();
        } catch (Throwable ignored) {
        }
    }

    private static void rebuildLauncherLayoutForIconSize() {
        try {
            Object launcher = Class.forName("com.smartisanos.launcher.J")
                    .getMethod("getInstance").invoke(null);
            if (launcher != null) {
                launcher.getClass().getMethod("onConfigurationChanged").invoke(launcher);
            }
        } catch (Throwable ignored) {
        }
        try {
            Object mainView = Class.forName("com.smartisanos.launcher.view.Eb")
                    .getMethod("getInstance").invoke(null);
            if (mainView != null) {
                try {
                    mainView.getClass().getMethod("ph").invoke(mainView);
                } catch (Throwable ignored) {
                }
                try {
                    mainView.getClass().getMethod("update").invoke(mainView);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Object renderer = Class.forName("com.smartisanos.smengine.Ra")
                    .getMethod("getInstance").invoke(null);
            if (renderer != null) {
                renderer.getClass().getMethod("wt").invoke(renderer);
            }
        } catch (Throwable ignored) {
        }
    }

    static void setBackground(View view, Resources resources, String drawableName) {
        if (view == null || resources == null || drawableName == null) {
            return;
        }
        SettingsAppearance.Card card = SettingsAppearance.Card.fromBackground(drawableName);
        if (card != null) {
            SettingsAppearance.setCard(view, resources, card, isSettingsDarkMode(view.getContext()));
            return;
        }
        try {
            int resId = drawable(resources, drawableName);
            if (resId != 0) {
                view.setBackgroundDrawable(resources.getDrawable(resId));
            }
        } catch (Throwable ignored) {
        }
    }

    static void setFirstChildText(Resources resources, View root, String idName, String value) {
        View row = find(resources, root, idName);
        if (!(row instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) row;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof TextView) {
                ((TextView) child).setText(value);
                return;
            }
        }
    }

    private static boolean isImprovedIconEnabled(Context context) {
        return IconSourceManager.get(context).type == IconSourceManager.Type.IMPROVED;
    }

    /**
     * A restored archive contains the user's icon-source selection and per-app
     * choices, but deliberately not the disposable downloaded PNG cache.  Run
     * cache repair only after the new Launcher has presented its first frame.
     * This preserves custom/resource/pack/original choices and puts all I/O on
     * the existing low-priority fetch workers.
     */
    public static void rehydrateImprovedIconsAfterRestore(Context context) {
        if (context == null) return;
        final Context app = context.getApplicationContext() == null ? context
                : context.getApplicationContext();
        if (!isImprovedIconEnabled(app)) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    android.os.Process.setThreadPriority(
                            android.os.Process.THREAD_PRIORITY_BACKGROUND);
                    if (!isImprovedIconEnabled(app)) return;
                    Intent intent = new Intent(Intent.ACTION_MAIN);
                    intent.addCategory(Intent.CATEGORY_LAUNCHER);
                    List<ResolveInfo> apps = queryLauncherActivitiesWithProfiles(
                            app.getPackageManager(), intent, 0);
                    Resources resources = settingsResources(app);
                    IconPreviewRepository repository = IconPreviewRepository.get(app);
                    java.util.LinkedHashSet<String> sources =
                            new java.util.LinkedHashSet<String>();
                    java.util.LinkedHashSet<String> readyPackages =
                            new java.util.LinkedHashSet<String>();
                    for (int i = 0; i < apps.size(); i++) {
                        ResolveInfo info = apps.get(i);
                        ActivityInfo ai = info == null ? null : info.activityInfo;
                        if (ai == null || TextUtils.isEmpty(ai.packageName)
                                || TextUtils.isEmpty(ai.name) || !shouldShowIconEntry(info)) {
                            continue;
                        }
                        RedirectIconInfo redirect = RedirectIconDB.getRedirectIconInfo(
                                app, ai.packageName, ai.name);
                        // Explicit choices are already represented in the backup and
                        // must never be overwritten or downloaded as an auto icon.
                        if (redirect != null && !RedirectIconDB.MODE_AUTO.equals(
                                RedirectIconDB.modeOf(redirect))) {
                            continue;
                        }
                        IconPreviewRepository.ImprovedCandidate candidate =
                                repository.resolveImprovedCandidate(ai.packageName, ai.name);
                        if (candidate.exists && !TextUtils.isEmpty(candidate.sourceId)) {
                            sources.add(candidate.sourceId);
                            // Re-emit the normal app-icon update for artwork that is
                            // already available locally.  Without this, a restore
                            // left the desktop using the original database cache
                            // until the user toggled improved icons manually.
                            if (libraryIconAvailable(app, resources, candidate.sourceId)) {
                                readyPackages.add(ai.packageName);
                            }
                        }
                    }
                    int queued = 0;
                    for (String source : sources) {
                        if (!libraryIconAvailable(app, resources, source)
                                && !shouldSkipSmartisanIconFetch(app, source)) {
                            scheduleSmartisanIconFetch(app, source);
                            queued++;
                        }
                    }
                    if (!readyPackages.isEmpty()) {
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override public void run() {
                                applyIconChanges(app, readyPackages);
                            }
                        });
                    }
                    Log.i(LOG_TAG, "RESTORE_IMPROVED_ICON_REHYDRATE sources=" + sources.size()
                            + " ready=" + readyPackages.size() + " queued=" + queued);
                } catch (Throwable error) {
                    Log.w(LOG_TAG, "RESTORE_IMPROVED_ICON_REHYDRATE_FAILED", error);
                }
            }
        }, "RestoreImprovedIconHydrate").start();
    }

    private static void setImprovedIconEnabled(Context context, boolean enabled) {
        IconSourceManager.set(context, enabled
                ? IconSourceManager.Selection.improved()
                : IconSourceManager.Selection.defaultIcon());
    }

    private static final java.util.concurrent.atomic.AtomicBoolean ICON_HUB_SYNC =
            new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicBoolean ICON_HUB_SYNC_PENDING =
            new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicReference<java.lang.ref.WeakReference<Activity>>
            ICON_HUB_RECOVERY_REQUEST = new java.util.concurrent.atomic.AtomicReference<>();
    private static final Object ICON_HUB_PROJECTION_LOCK = new Object();
    private static long sIconHubChoiceGeneration;
    private static volatile String sIconHubPrefetchRevision;
    private static volatile List<String> sIconHubPrefetchTargets = Collections.emptyList();
    private static final java.util.concurrent.atomic.AtomicBoolean ICON_HUB_PREFETCH_RUNNING =
            new java.util.concurrent.atomic.AtomicBoolean();
    private static volatile Map<String, String> sIconHubMatches = Collections.emptyMap();
    private static volatile Map<String, String> sIconHubDigests = Collections.emptyMap();

    private static android.database.ContentObserver sIconHubObserver;

    private static synchronized void observeIconHub(final Context app) {
        if (sIconHubObserver != null) return;
        android.database.ContentObserver observer = new android.database.ContentObserver(
                new Handler(Looper.getMainLooper())) {
            @Override public void onChange(boolean selfChange) {
                syncIconHub(app);
            }
        };
        try {
            IconHubSource.observe(app, observer);
            sIconHubObserver = observer;
        } catch (RuntimeException ignored) {
            // A package removal can race registration. Resume will retry.
        }
    }

    private static void syncSelectedLibraryIcon(Context context, String pkg, String component, String source) {
        if (!isImprovedIconEnabled(context)) return;
        final Context app = context.getApplicationContext();
        IconHubSource.setPreferredIcon(app, pkg, component, source, new Runnable() {
            @Override public void run() {
                // An idempotent Provider write does not send notifyChange.
                syncIconHub(app);
            }
        });
    }

    private static void syncLocalCustomIcon(Context context, String pkg, String component, byte[] fallbackPng) {
        final Context app = context.getApplicationContext();
        byte[] payload = fallbackPng;
        try {
            File original = customShareOriginal(app, pkg, component);
            if (original.isFile() && original.length() > 0 && original.length() <= 400 * 1024) {
                try (InputStream in = new java.io.FileInputStream(original)) {
                    byte[] origBytes = readAllBytes(in, 400 * 1024);
                    if (origBytes.length > 0) payload = origBytes;
                }
            }
        } catch (Throwable ignored) {
        }
        IconHubSource.setLocalCustomIcon(app, pkg, component, payload, null);
    }

    private static void syncIconHub(final Context context) {
        final Context app = context.getApplicationContext();
        ICON_HUB_SYNC_PENDING.set(true);
        if (!ICON_HUB_SYNC.compareAndSet(false, true)) return;
        SMARTISAN_ICON_FETCH_EXECUTOR.execute(new Runnable() {
            public void run() {
                try {
                    while (ICON_HUB_SYNC_PENDING.getAndSet(false)) {
                        updateIconHubMatches(app, ICON_HUB_RECOVERY_REQUEST.getAndSet(null));
                    }
                } finally {
                    ICON_HUB_SYNC.set(false);
                    if (ICON_HUB_SYNC_PENDING.get()) syncIconHub(app);
                }
            }
        });
    }

    private static volatile boolean sIconHubProjectionLoaded;

    private static Map<String, String> readIconHubProjection(JSONObject value) {
        Map<String, String> result = new java.util.LinkedHashMap<>();
        for (java.util.Iterator<String> keys = value.keys(); keys.hasNext();) {
            String key = keys.next();
            result.put(key, value.optString(key, ""));
        }
        return result;
    }

    private static synchronized void loadStoredIconHubProjection(Context app) {
        if (sIconHubProjectionLoaded) return;
        try {
            android.content.SharedPreferences store = app.getSharedPreferences("iconhub_catalog", 0);
            JSONObject saved = new JSONObject(store.getString("projection", "{}"));
            sIconHubDigests = readIconHubProjection(saved.getJSONObject("digests"));
            sIconHubMatches = readIconHubProjection(saved.getJSONObject("matches"));
        } catch (org.json.JSONException ignored) {
            // No previously verified projection is available.
        } finally {
            sIconHubProjectionLoaded = true;
        }
    }

    private static void updateIconHubMatches(Context app, java.lang.ref.WeakReference<Activity> recoveryRequest) {
        loadStoredIconHubProjection(app);
        android.content.SharedPreferences store = app.getSharedPreferences("iconhub_catalog", 0);
        if (!IconHubSource.isAvailable(app)) {
            if (!sIconHubDigests.isEmpty()) {
                Map<String, String> unavailable = new java.util.LinkedHashMap<>();
                for (String source : sIconHubDigests.keySet()) unavailable.put(source, "");
                sIconHubDigests = unavailable;
            }
            if (isImprovedIconEnabled(app)) {
                setImprovedIconEnabled(app, false);
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override public void run() {
                        applyGlobalImprovedSelection(app, false);
                    }
                });
            }
            return;
        }
        observeIconHub(app);
        IconHubSource.flushPendingChoices(app);
        final long choiceGeneration;
        synchronized (ICON_HUB_PROJECTION_LOCK) {
            choiceGeneration = sIconHubChoiceGeneration;
        }
        Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = queryLauncherActivitiesWithProfiles(app.getPackageManager(), query, 0);
        Map<String, String> packages = new java.util.LinkedHashMap<>();
        java.util.LinkedHashSet<String> installedTargets = new java.util.LinkedHashSet<>();
        Map<String, String> explicit = new java.util.LinkedHashMap<>();
        Map<String, String> syncedCustomTargets = new java.util.LinkedHashMap<>();
        java.util.HashSet<String> syncedOriginalTargets = new java.util.HashSet<>();
        boolean improved = isImprovedIconEnabled(app);
        for (ResolveInfo info : apps) {
            ActivityInfo ai = info.activityInfo;
            if (ai == null) continue;
            String target = ai.packageName + "/" + ai.name;
            if (improved) installedTargets.add(target);
            RedirectIconInfo stored = RedirectIconDB.getRedirectIconInfo(app, ai.packageName, ai.name);
            String mode = RedirectIconDB.modeOf(stored);
            if (RedirectIconDB.MODE_CUSTOM.equals(mode)) {
                String syncedLocal = IconHubSource.lastSyncedLocalChoice(app, target);
                if (improved && !TextUtils.isEmpty(syncedLocal)) {
                    syncedCustomTargets.put(target, syncedLocal);
                    packages.put(target, ai.packageName);
                }
                continue;
            }
            if (RedirectIconDB.MODE_ORIGINAL.equals(mode)) {
                if (improved && IconHubSource.isSyncedOriginalChoice(app, target)) {
                    syncedOriginalTargets.add(target);
                    packages.put(target, ai.packageName);
                }
                continue;
            }
            if (RedirectIconDB.MODE_PACK.equals(mode)) {
                // Keep third-party icon packs isolated from online sync.
                continue;
            }
            if (improved) {
                packages.put(target, ai.packageName);
                if (RedirectIconDB.MODE_RESOURCE.equals(mode)) {
                    explicit.put(target, RedirectIconDB.resourceNameOf(stored));
                }
            }
        }
        if (installedTargets.isEmpty()) return;
        IconHubSource.reconcileReinstalledChoices(app, packages.keySet());
        String[] revision = new String[2];
        List<String> revokedSources = new ArrayList<>();
        Map<String, String> matches = IconHubSource.resolve(app, new ArrayList<>(packages.keySet()), true, revision, revokedSources);
        if (matches == null) {
            if (recoveryRequest != null) {
                if (IconHubSource.isProviderReachable(app)) {
                    syncIconHub(app);
                } else {
                    final Activity activity = recoveryRequest.get();
                    if (activity != null) {
                        activity.runOnUiThread(new Runnable() {
                            @Override public void run() {
                                promptToOpenIconHub(activity);
                            }
                        });
                    }
                }
            }
            return;
        }
        java.util.LinkedHashSet<String> sources = new java.util.LinkedHashSet<>(matches.values());
        sources.addAll(explicit.values());
        sources.addAll(sIconHubMatches.values());
        sources.remove("");
        sources.remove(null);
        Map<String, String> digests = IconHubSource.resolve(app, new ArrayList<>(sources), false, revision, revokedSources);
        if (digests == null || improved != isImprovedIconEnabled(app)) return;
        IconHubSource.replaceRevokedList(app, revokedSources);
        Map<String, String> oldMatches = sIconHubMatches;
        Map<String, String> oldDigests = sIconHubDigests;
        Map<String, String> accepted = new java.util.LinkedHashMap<>(digests);
        java.util.HashSet<String> obsoleteDigests = new java.util.HashSet<>();
        java.util.HashSet<String> changedSources = new java.util.HashSet<>();
        IconPreviewRepository repo = IconPreviewRepository.get(app);
        File cacheDir = new File(app.getFilesDir(), SMARTISAN_ICON_CACHE_DIR);
        for (Map.Entry<String, String> entry : digests.entrySet()) {
            String source = entry.getKey();
            String digest = entry.getValue();
            String old = oldDigests.get(source);
            if (TextUtils.isEmpty(digest)) {
                obsoleteDigests.add(old);
                File diskFile = new File(cacheDir, source + ".png");
                if (diskFile.exists()) diskFile.delete();
                synchronized (sSmartisanIconCache) {
                    sSmartisanIconCache.remove(source);
                }
                changedSources.add(source);
                continue;
            }
            boolean rasterReady = repo.hasVerifiedIconHubRaster(digest);
            if (rasterReady && digest.equals(old)) continue;
            if (!rasterReady && !repo.cacheIconHubOriginal(source, digest)) {
                // A published source changing its digest is different from a revocation.
                // Continue to render the last verified artwork while the replacement is unavailable.
                if (repo.hasVerifiedIconHubRaster(old)) {
                    accepted.put(source, old);
                } else {
                    accepted.remove(source);
                    if (old != null) changedSources.add(source);
                }
                continue;
            }
            synchronized (sSmartisanIconCache) {
                sSmartisanIconCache.remove(source);
            }
            changedSources.add(source);
        }
        if (improved != isImprovedIconEnabled(app)) return;
        synchronized (ICON_HUB_PROJECTION_LOCK) {
            if (choiceGeneration != sIconHubChoiceGeneration) {
                ICON_HUB_SYNC_PENDING.set(true);
                return;
            }
            // Another published source can still use the same verified raster.
            obsoleteDigests.removeAll(accepted.values());
            for (String digest : obsoleteDigests) repo.removeVerifiedIconHubRaster(digest);
            saveIconHubProjection(store, matches, accepted);
        }
        Log.i(LOG_TAG, "ICONHUB_SYNC revision=" + revision[0] + " targets=" + matches.size()
                + " ready=" + accepted.size() + " revoked=" + revokedSources.size());
        java.util.LinkedHashSet<String> changed = new java.util.LinkedHashSet<>();
        for (String target : packages.keySet()) {
            String source = matches.get(target);
            String pkg = packages.get(target);
            String component = target.substring(target.indexOf('/') + 1);
            if (IconHubSource.isOriginalIconSourceId(source)) {
                if (!syncedOriginalTargets.contains(target)) {
                    RedirectIconDB.resetIconToDefault(app, pkg, component);
                    IconHubSource.markSyncedLocalChoice(app, target, "");
                    IconHubSource.markSyncedOriginalChoice(app, target, true);
                    changed.add(pkg);
                }
                continue;
            }
            if (syncedOriginalTargets.contains(target)) {
                IconHubSource.markSyncedOriginalChoice(app, target, false);
                if (IconHubSource.isLocalCustomSourceId(source) && !TextUtils.isEmpty(accepted.get(source))) {
                    try {
                        byte[] remotePng = IconHubSource.readOriginal(app, source);
                        if (remotePng != null && remotePng.length > 0) {
                            RedirectIconDB.updateCustomIcon(app, pkg, component, remotePng);
                            IconHubSource.markSyncedLocalChoice(app, target, source);
                            changed.add(pkg);
                            continue;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                RedirectIconDB.updateAutoIcon(app, pkg, component);
                changed.add(pkg);
                continue;
            }
            String syncedLocal = syncedCustomTargets.get(target);
            if (syncedLocal != null) {
                if (!TextUtils.equals(syncedLocal, source)) {
                    if (IconHubSource.isLocalCustomSourceId(source) && !TextUtils.isEmpty(accepted.get(source))) {
                        try {
                            byte[] remotePng = IconHubSource.readOriginal(app, source);
                            if (remotePng != null && remotePng.length > 0) {
                                RedirectIconDB.updateCustomIcon(app, pkg, component, remotePng);
                                IconHubSource.markSyncedLocalChoice(app, target, source);
                                changed.add(pkg);
                            }
                        } catch (Throwable ignored) {
                        }
                    } else {
                        RedirectIconDB.updateAutoIcon(app, pkg, component);
                        IconHubSource.markSyncedLocalChoice(app, target, "");
                        changed.add(pkg);
                    }
                }
                continue;
            }
            RedirectIconInfo current = RedirectIconDB.getRedirectIconInfo(app, pkg, component);

            if (!TextUtils.equals(oldMatches.get(target), source) || changedSources.contains(source)
                    || changedSources.contains(oldMatches.get(target))) {
                changed.add(pkg);
                if (!TextUtils.isEmpty(source) && !TextUtils.isEmpty(accepted.get(source))) {
                    if (current == null) RedirectIconDB.updateAutoIcon(app, pkg, component);
                }
            }
        }
        for (Map.Entry<String, String> entry : explicit.entrySet()) {
            if (changedSources.contains(entry.getValue())) {
                changed.add(entry.getKey().substring(0, entry.getKey().indexOf('/')));
            }
        }
        if (!changed.isEmpty()) {
            repo.invalidateCandidates();
            scheduleSmartisanIconRefresh(app, changed);
        }
        prefetchInstalledIconHubOriginals(app, new ArrayList<>(installedTargets), revision[0]);
    }

    private static void prefetchInstalledIconHubOriginals(final Context app,
            final ArrayList<String> targets, final String revision) {
        if (revision == null) return;
        sIconHubPrefetchTargets = targets;
        sIconHubPrefetchRevision = revision;
        if (!ICON_HUB_PREFETCH_RUNNING.compareAndSet(false, true)) return;
        final IconPreviewRepository repository = IconPreviewRepository.get(app);
        if (!repository.schedulePersistence(new Runnable() {
            @Override public void run() {
                try {
                    Map<String, String> originals = IconHubSource.resolveCandidateOriginals(app, targets, revision);
                    if (originals == null) return;
                    int ready = 0;
                    for (Map.Entry<String, String> original : originals.entrySet()) {
                        if (!isImprovedIconEnabled(app) || !revision.equals(sIconHubPrefetchRevision)
                                || !targets.equals(sIconHubPrefetchTargets)) return;
                        String source = original.getKey();
                        if (IconHubSource.isUnavailable(source)) continue;
                        String digest = original.getValue();
                        if (repository.hasVerifiedIconHubRaster(digest)
                                || repository.cacheIconHubOriginal(source, digest)) ready++;
                    }
                    Log.i(LOG_TAG, "ICONHUB_INSTALLED_ORIGINALS targets=" + targets.size()
                            + " ready=" + ready + "/" + originals.size() + " revision=" + revision);
                } finally {
                    ICON_HUB_PREFETCH_RUNNING.set(false);
                    // A newer publication can supersede this work while a request is in flight.
                    if (!revision.equals(sIconHubPrefetchRevision)
                            || !targets.equals(sIconHubPrefetchTargets)) syncIconHub(app);
                }
            }
        })) ICON_HUB_PREFETCH_RUNNING.set(false);
    }

    private static void saveIconHubProjection(SharedPreferences store, Map<String, String> matches,
            Map<String, String> digests) {
        sIconHubDigests = digests;
        sIconHubMatches = matches;
        try {
            JSONObject projection = new JSONObject();
            projection.put("matches", new JSONObject(matches));
            projection.put("digests", new JSONObject(digests));
            store.edit().putString("projection", projection.toString()).apply();
        } catch (org.json.JSONException error) {
            Log.w(LOG_TAG, "ICONHUB_PROJECTION_SAVE_FAILED", error);
        }
    }

    private static void saveSelectedLibraryIcon(Context context, String pkg, String component,
            String source, String verifiedDigest) {
        synchronized (ICON_HUB_PROJECTION_LOCK) {
            RedirectIconDB.updateResourceIcon(context, pkg, component, source);
            syncSelectedLibraryIcon(context, pkg, component, source);
            if (TextUtils.isEmpty(verifiedDigest) || !isImprovedIconEnabled(context)) return;
            loadStoredIconHubProjection(context);
            Map<String, String> matches = new java.util.LinkedHashMap<>(sIconHubMatches);
            Map<String, String> digests = new java.util.LinkedHashMap<>(sIconHubDigests);
            matches.put(pkg + "/" + component, source);
            digests.put(source, verifiedDigest);
            sIconHubChoiceGeneration++;
            saveIconHubProjection(context.getSharedPreferences("iconhub_catalog", 0), matches, digests);
        }
    }

    private static void promptToOpenIconHub(final Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed() || !activity.hasWindowFocus()
                || !isImprovedIconEnabled(activity)) return;
        Intent intent = IconHubSource.launchIntent(activity);
        if (intent == null) return;
        showConfirmDialog(activity, "连接 Smartisan Icon",
                "打开一次 Smartisan Icon，返回桌面后会继续同步改进版图标。",
                "稍后", "打开", new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        Intent current = IconHubSource.launchIntent(activity);
                        try {
                            if (current != null) {
                                activity.startActivity(current);
                                return;
                            }
                        } catch (ActivityNotFoundException | SecurityException error) {
                            Log.w(LOG_TAG, "ICONHUB_OPEN_FAILED", error);
                        }
                        SmartisanToast.show(activity, "暂时无法打开 Smartisan Icon", Toast.LENGTH_SHORT);
                    }
                });
    }

    static boolean requireIconHub(Context context) {
        if (IconHubSource.isAvailable(context)) return true;
        SmartisanToast.show(context, "请安装支持桌面对接的 Smartisan Icon", Toast.LENGTH_SHORT);
        return false;
    }

    private static void toggleImprovedIcon(Context context) {
        toggleImprovedIcon(context, (SettingItemSwitch) null);
    }

    private static void toggleImprovedIcon(Context context, SettingItemSwitch item) {
        boolean enabled = !isImprovedIconEnabled(context);
        if (enabled && !requireIconHub(context)) return;
        setImprovedIconEnabled(context, enabled);
        if (item != null) {
            item.setCheckedAnimated(enabled);
        }
        applyGlobalImprovedSelection(context, enabled);
        if (enabled) syncIconHub(context);
    }

    private static void toggleImprovedIcon(Context context, SwitchEx toggle) {
        boolean enabled = !isImprovedIconEnabled(context);
        if (enabled && !requireIconHub(context)) return;
        setImprovedIconEnabled(context, enabled);
        if (toggle != null) {
            toggle.setCheckedAnimated(enabled);
        }
        applyGlobalImprovedSelection(context, enabled);
        if (enabled) syncIconHub(context);
    }

    private static void applyGlobalImprovedSelection(final Context context, final boolean enabled) {
        if (context == null) {
            return;
        }
        final Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
        final long generation;
        synchronized (MaintainedLauncherSettingsHost.class) {
            generation = ++sImprovedIconGeneration;
        }
        // Turning the global switch off only moves the selected check back to the
        // original preview. Keep the existing section rows stable to avoid a full
        // reclassification and visible list hitch while the background reset runs.
        invalidateActiveIconAdapter(enabled);
        new Thread(new Runnable() {
            public void run() {
                final java.util.LinkedHashSet<String> changedPackages =
                        new java.util.LinkedHashSet<String>();
                try {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                    // Parse installed packs off the UI thread. This is local APK resource work only.
                    try {
                        com.smartisanos.home.settings.icons.IconPackManager.warmUpIconPackList(app);
                        com.smartisanos.home.settings.icons.IconPackManager.preloadSelectedIconPack(app);
                    } catch (Throwable ignored) {
                    }
                    Intent intent = new Intent(Intent.ACTION_MAIN);
                    intent.addCategory(Intent.CATEGORY_LAUNCHER);
                    int flags = Build.VERSION.SDK_INT >= 23 ? 0x00020000 : 0;
                    List<ResolveInfo> apps = queryLauncherActivitiesWithProfiles(app.getPackageManager(), intent, flags);
                    Resources resources = settingsResources(app);
                    for (int i = 0; i < apps.size(); i++) {
                        if (!isCurrentImprovedIconGeneration(app, generation, enabled)) {
                            logOperation(app, "IMPROVED_ICON_STALE_RESULT_SKIPPED",
                                    "generation=" + generation + ", enabled=" + enabled);
                            return;
                        }
                        ResolveInfo info = apps.get(i);
                        ActivityInfo ai = info == null ? null : info.activityInfo;
                        if (ai == null || ai.packageName == null || ai.name == null || !shouldShowIconEntry(info)) {
                            continue;
                        }
                        RedirectIconInfo redirect = RedirectIconDB.getRedirectIconInfo(app, ai.packageName, ai.name);
                        String mode = RedirectIconDB.modeOf(redirect);
                        if (RedirectIconDB.MODE_CUSTOM.equals(mode) || RedirectIconDB.MODE_RESOURCE.equals(mode)
                                || RedirectIconDB.MODE_PACK.equals(mode)) {
                            continue;
                        }
                        if (enabled) {
                            // Only cached/local artwork participates in the immediate refresh. Network
                            // requests are queued below and never hold up this switch or the desktop.
                            if (smartisanIconDrawableCachedOnly(app, info, resources) != null) {
                                if (!isAutoIconSelection(redirect)) {
                                    RedirectIconDB.updateAutoIcon(app, ai.packageName, ai.name);
                                    changedPackages.add(ai.packageName);
                                }
                            }
                            scheduleSmartisanIconFetch(app, ai.packageName);
                        } else if (packedIcon(app, info) != null) {
                            if (!isAutoIconSelection(redirect)) {
                                RedirectIconDB.updateAutoIcon(app, ai.packageName, ai.name);
                                changedPackages.add(ai.packageName);
                            }
                        } else if (redirect != null && !RedirectIconDB.MODE_ORIGINAL.equals(mode)) {
                            RedirectIconDB.resetIconToDefault(app, ai.packageName, ai.name);
                            changedPackages.add(ai.packageName);
                        }
                    }
                } catch (Throwable ignored) {
                }
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        if (!isCurrentImprovedIconGeneration(app, generation, enabled)) {
                            logOperation(app, "IMPROVED_ICON_STALE_RESULT_SKIPPED",
                                    "generation=" + generation + ", phase=dispatch");
                            return;
                        }
                        applyIconChanges(app, changedPackages);
                        invalidateActiveIconAdapter(enabled);
                    }
                });
            }
        }, "ImprovedIconApply").start();
    }

    private static boolean isAutoIconSelection(RedirectIconInfo info) {
        return info != null && info.useImprovedAppIcon
                && RedirectIconDB.MODE_AUTO.equals(RedirectIconDB.modeOf(info));
    }

    private static boolean isCurrentImprovedIconGeneration(Context context, long generation,
                                                            boolean enabled) {
        synchronized (MaintainedLauncherSettingsHost.class) {
            if (generation != sImprovedIconGeneration) {
                return false;
            }
        }
        return isImprovedIconEnabled(context) == enabled;
    }

    private static boolean invalidateActiveIconAdapter() {
        return invalidateActiveIconAdapter(true);
    }

    private static boolean invalidateActiveIconAdapter(final boolean rebuildSections) {
        final AppIconAdapter adapter;
        synchronized (MaintainedLauncherSettingsHost.class) {
            adapter = sActiveAppIconAdapter == null ? null : sActiveAppIconAdapter.get();
        }
        if (adapter == null || adapter.isActivityInvalid()) {
            return false;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            adapter.invalidateIconData(rebuildSections);
        } else {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                public void run() {
                    adapter.invalidateIconData(rebuildSections);
                }
            });
        }
        return true;
    }

    private static String iconPackHeaderText(Context context) {
        try {
            Class<?> cls = Class.forName("com.smartisanos.home.settings.icons.IconPackManager");
            String pkg = (String) cls.getMethod("getSelectedIconPackPackage", Context.class).invoke(null, context);
            String label = (String) cls.getMethod("getIconPackLabel", Context.class, String.class).invoke(null, context, pkg);
            return "已重绘\n未重绘    图标包：" + label + "（点此切换）";
        } catch (Throwable ignored) {
            return "已重绘\n未重绘";
        }
    }

    private static boolean isIconPackEnabled(Context context) {
        try {
            Class<?> cls = Class.forName("com.smartisanos.home.settings.icons.IconPackManager");
            String pkg = (String) cls.getMethod("getSelectedIconPackPackage", Context.class).invoke(null, context);
            return !"__disabled__".equals(pkg);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String iconPackSubtitle(Context context) {
        try {
            Class<?> cls = Class.forName("com.smartisanos.home.settings.icons.IconPackManager");
            String pkg = (String) cls.getMethod("getSelectedIconPackPackage", Context.class).invoke(null, context);
            if (pkg == null || pkg.length() == 0) {
                return "自动选择";
            }
            if ("__disabled__".equals(pkg)) {
                return "不使用图标包";
            }
            String label = (String) cls.getMethod("getIconPackLabel", Context.class, String.class).invoke(null, context, pkg);
            return label == null || label.length() == 0 ? "未使用" : label;
        } catch (Throwable ignored) {
            return "未使用";
        }
    }

    private static void applyIconChange(Context context) {
        com.smartisanos.launcher.quicksearch.SearchIconBackend.invalidateAll(
                "launcher_icon_update_all");
        try {
            Intent intent = new Intent("com.smartisanos.launcher.update_icon");
            String packages = allLauncherPackages(context);
            if (packages.length() > 0) {
                intent.putExtra("extra_packagename", packages);
            }
            dispatchIconUpdate(context, intent);
        } catch (Throwable ignored) {
        }
        refreshEnabledDoppelgangerIcons(context);
        reloadOriginalSettings(context);
    }

    private static void applyIconChange(Context context, String packageName) {
        if (context == null || TextUtils.isEmpty(packageName)) {
            applyIconChange(context);
            return;
        }
        com.smartisanos.launcher.quicksearch.SearchIconBackend.invalidatePackage(packageName);
        try {
            Intent intent = new Intent("com.smartisanos.launcher.update_icon");
            intent.putExtra("extra_packagename", packageName);
            dispatchIconUpdate(context, intent);
        } catch (Throwable ignored) {
        }
        reloadOriginalSettings(context);
    }

    /** Sends one original per-package update for a merged set of changed packages. */
    private static void applyIconChanges(Context context, java.util.Collection<String> packages) {
        if (context == null || packages == null || packages.isEmpty()) {
            return;
        }
        StringBuilder names = new StringBuilder();
        for (String packageName : packages) {
            if (TextUtils.isEmpty(packageName)) {
                continue;
            }
            com.smartisanos.launcher.quicksearch.SearchIconBackend.invalidatePackage(packageName);
            if (names.length() > 0) {
                names.append(',');
            }
            names.append(packageName);
        }
        if (names.length() == 0) {
            return;
        }
        try {
            Intent intent = new Intent("com.smartisanos.launcher.update_icon");
            intent.putExtra("extra_packagename", names.toString());
            logOperation(context, "ICON_UPDATE_DISPATCHED",
                    "changedPackageCount=" + names.toString().split(",").length
                            + ", packages=" + names.toString());
            dispatchIconUpdate(context, intent);
            // Keep the original per-package path complete. Aa.c() queues the
            // database/Cell update, while O.init() refreshes the original
            // runtime settings snapshot used by the already-attached desktop
            // views. Omitting it makes the settings row reflect RedirectIconDB
            // immediately but leaves an existing desktop Cell on its old icon.
            reloadOriginalSettings(context);
        } catch (Throwable ignored) {
        }
    }

    /** Resolves only applications whose effective desktop source is DEFAULT. */
    private static java.util.Set<String> defaultIconPackages(Context context) {
        java.util.LinkedHashSet<String> packages = new java.util.LinkedHashSet<String>();
        if (context == null) return packages;
        try {
            PackageManager pm = context.getPackageManager();
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> entries = pm.queryIntentActivities(intent, 0);
            for (ResolveInfo entry : entries == null
                    ? java.util.Collections.<ResolveInfo>emptyList() : entries) {
                ActivityInfo info = entry == null ? null : entry.activityInfo;
                if (info == null || TextUtils.isEmpty(info.packageName)
                        || LauncherSettingBridge.isDynamicIconPackage(info.packageName)) {
                    continue;
                }
                Drawable managed = null;
                try {
                    managed = iconOverrideDrawable(entry, pm);
                } catch (Throwable ignored) {
                }
                if (managed == null) packages.add(info.packageName);
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "DEFAULT_ICON_PACKAGE_RESOLVE_FAILED", error);
        }
        return packages;
    }

    private static void warmAndApplyIconPack(final Activity activity) {
        if (activity == null) return;
        final Context app = activity.getApplicationContext() == null ? activity : activity.getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                try {
                    Class.forName("com.smartisanos.home.settings.icons.IconPackManager")
                            .getMethod("preloadSelectedIconPack", Context.class).invoke(null, app);
                } catch (Throwable ignored) {
                }
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        invalidateActiveIconAdapter();
                        applyIconChange(activity);
                    }
                });
            }
        }, "IconPackWarmApply").start();
    }

    private static void refreshIconPackSubtitle(Activity activity) {
        if (activity == null) return;
        refreshTaggedText(activity.getWindow().getDecorView(), TAG_ICON_PACK_SUBTITLE,
                iconSourceSubtitle(activity));
    }

    static Drawable smartisanDialogListRowBackground(Context context) {
        return smartisanDialogListRowBackground(isSettingsDarkMode(context));
    }

    private static Drawable smartisanDialogListRowBackground(boolean dark) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                new android.graphics.drawable.ColorDrawable(dark ? 0xff2f2f38 : 0xffedf2fb));
        states.addState(new int[]{},
                new android.graphics.drawable.ColorDrawable(dark ? 0xff222228 : 0xffffffff));
        return states;
    }

    private static void refreshTaggedText(View view, String tag, String value) {
        if (view == null) return;
        if (view instanceof TextView && tag.equals(view.getTag())) {
            ((TextView) view).setText(value);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                refreshTaggedText(group.getChildAt(i), tag, value);
            }
        }
    }

    /** Refresh only the original WeatherView/CalendarView package rows. */
    private static void applyDynamicIconChange(Context context) {
        if (context == null) {
            return;
        }
        try {
            String packages = originalDynamicIconPackages();
            if (packages.length() > 0) {
                Intent update = new Intent("com.smartisanos.launcher.update_icon");
                update.putExtra("extra_packagename", packages);
                dispatchIconUpdate(context, update);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String originalDynamicIconPackages() {
        StringBuilder packages = new StringBuilder();
        appendOriginalDynamicIconPackage(packages,
                "com.smartisanos.launcher.view.activeicon.H", "com.smartisanos.weather");
        appendOriginalDynamicIconPackage(packages,
                "com.smartisanos.launcher.view.activeicon.m", "com.android.calendar");
        return packages.toString();
    }

    private static void appendOriginalDynamicIconPackage(StringBuilder packages, String className,
            String fallback) {
        String packageName = fallback;
        try {
            Object value = Class.forName(className).getField("PACKAGE_NAME").get(null);
            if (value instanceof String && ((String) value).length() > 0) {
                packageName = (String) value;
            }
        } catch (Throwable ignored) {
        }
        if (packageName == null || packageName.length() == 0
                || packages.toString().contains(packageName)) {
            return;
        }
        if (packages.length() > 0) {
            packages.append(',');
        }
        packages.append(packageName);
    }

    private static String allLauncherPackages(Context context) {
        StringBuilder out = new StringBuilder();
        java.util.HashSet<String> seen = new java.util.HashSet<String>();
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            int flags = Build.VERSION.SDK_INT >= 23 ? 0x00020000 : 0;
            List<ResolveInfo> apps = context.getPackageManager().queryIntentActivities(intent, flags);
            for (int i = 0; i < apps.size(); i++) {
                ResolveInfo info = apps.get(i);
                if (info == null || info.activityInfo == null || info.activityInfo.packageName == null) {
                    continue;
                }
                if (!seen.add(info.activityInfo.packageName)) {
                    continue;
                }
                if (out.length() > 0) {
                    out.append(',');
                }
                out.append(info.activityInfo.packageName);
            }
        } catch (Throwable ignored) {
        }
        return out.toString();
    }

    /** Avoid processing the same update once directly and once via our receiver. */
    private static void dispatchIconUpdate(Context context, Intent intent) {
        boolean handled = false;
        try {
            Class.forName("com.smartisanos.launcher.Aa")
                    .getMethod("c", Intent.class).invoke(null, intent);
            handled = true;
        } catch (Throwable ignored) {
        }
        if (!handled) {
            try {
                context.sendBroadcast(intent);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void forceUpdateIcon(Context context, RedirectIconInfo info) {
        IconRasterDiagnostics.markIconLifecycle("HOT");
        if (info != null && !TextUtils.isEmpty(info.packageName)) {
            IconPreviewRepository.get(context).invalidateAppCandidates(info.packageName);
            applyIconChanges(context, Collections.singleton(info.packageName));
        }
        refreshEnabledDoppelgangerIcons(context);
        invalidateActiveIconAdapter();
    }

    private static void beginPickCustomIcon(Activity activity) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            activity.startActivityForResult(intent, REQUEST_PICK_CUSTOM_ICON);
        } catch (Throwable first) {
            try {
                Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
                fallback.setType("image/*");
                fallback.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                activity.startActivityForResult(fallback, REQUEST_PICK_CUSTOM_ICON);
            } catch (Throwable second) {
                SmartisanToast.show(activity, "没有可用的图片选择器", Toast.LENGTH_SHORT);
            }
        }
    }

    static int currentScrollY(Activity activity) {
        try {
            ScrollView scroll = firstScrollView(activity.getWindow().getDecorView());
            return scroll == null ? 0 : scroll.getScrollY();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void reopenIconChoicePage(Activity activity, String packageName,
                                             String componentName, int returnScrollY,
                                             final int choiceScrollY) {
        try {
            SettingsResourceContext context = createSettingsContext(activity);
            RedirectIconInfo info = RedirectIconDB.getRedirectIconInfo(activity, packageName, componentName);
            if (info == null) {
                return;
            }
            new AppIconAdapter(activity, context, context.getResources())
                    .showIconChoicePage(new View(activity), info, returnScrollY);
            activity.getWindow().getDecorView().post(new Runnable() {
                public void run() {
                    ScrollView scroll = firstScrollView(activity.getWindow().getDecorView());
                    if (scroll != null) {
                        scroll.scrollTo(0, Math.max(0, choiceScrollY));
                    }
                }
            });
        } catch (Throwable ignored) {
            showIconPage(activity, returnScrollY);
        }
    }

    static void updateDesktopItemTitle(Context context, String packageName,
                                               String componentName, String displayName) {
        if (context == null || TextUtils.isEmpty(packageName)
                || TextUtils.isEmpty(componentName) || TextUtils.isEmpty(displayName)) {
            return;
        }
        try {
            final Context app = context.getApplicationContext() == null
                    ? context : context.getApplicationContext();
            final String pkg = packageName;
            final String component = componentName;
            final String title = displayName;
            Class<?> databaseHandler = Class.forName("com.smartisanos.launcher.data.A");
            java.lang.reflect.Field workerField = databaseHandler.getDeclaredField("mWorker");
            workerField.setAccessible(true);
            Handler worker = (Handler) workerField.get(null);
            if (worker == null) {
                throw new IllegalStateException("DatabaseHandler worker is null");
            }
            if (!worker.post(new Runnable() {
                public void run() {
                    try {
                        ContentValues values = new ContentValues();
                        values.put("title", title);
                        String where = "packageName='" + pkg.replace("'", "''")
                                + "' AND componentName='" + component.replace("'", "''") + "'";
                        Class.forName("com.smartisanos.launcher.data.a.l")
                                .getMethod("a", ContentValues.class, String.class)
                                .invoke(null, values, where);
                        updateDesktopItemTitleInMemory(pkg, component, title);
                    } catch (Throwable t) {
                        logOperation(app, "APP_RENAME", "database_update_failed " + shortError(t));
                    }
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        public void run() {
                            refreshDesktopItemTitleScene(pkg, component, title);
                            postDatabaseRefreshEvent();
                            applyIconChange(app, pkg);
                            requestLauncherFrameFromContext(app);
                        }
                    });
                }
            })) {
                throw new IllegalStateException("DatabaseHandler rejected title update");
            }
        } catch (Throwable ignored) {
            logOperation(context, "APP_RENAME", "database_schedule_failed " + shortError(ignored));
        }
    }

    private static void updateDesktopItemTitleInMemory(String packageName, String componentName,
                                                        String displayName) {
        try {
            Class<?> model = Class.forName("com.smartisanos.launcher.Aa");
            java.util.HashMap items = (java.util.HashMap) model.getMethod("qc").invoke(null);
            if (items == null) return;
            for (Object item : items.values()) {
                if (item == null) continue;
                Class<?> itemClass = item.getClass();
                java.lang.reflect.Field pkgField = itemClass.getField("packageName");
                java.lang.reflect.Field componentField = itemClass.getField("componentName");
                Object pkg = pkgField.get(item);
                Object component = componentField.get(item);
                if (packageName.equals(pkg) && componentName.equals(component)) {
                    itemClass.getField("title").set(item, displayName);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void refreshDesktopItemTitleScene(String packageName, String componentName,
                                                     String displayName) {
        try {
            Object mainView = Class.forName("com.smartisanos.launcher.view.Eb")
                    .getMethod("getInstance").invoke(null);
            if (mainView == null) return;
            refreshDesktopItemTitleSceneNode(mainView.getClass().getMethod("Ih").invoke(mainView),
                    packageName, componentName, displayName);
            refreshDesktopItemTitleSceneNode(mainView.getClass().getMethod("zh").invoke(mainView),
                    packageName, componentName, displayName);
        } catch (Throwable ignored) {
        }
    }

    private static void refreshDesktopItemTitleSceneNode(Object node, String packageName,
                                                         String componentName, String displayName) {
        if (node == null) return;
        try {
            if ("com.smartisanos.launcher.view.a.g".equals(node.getClass().getName())) {
                Object item = node.getClass().getMethod("Rl").invoke(node);
                if (item != null) {
                    Class<?> type = item.getClass();
                    Object pkg = type.getField("packageName").get(item);
                    Object component = type.getField("componentName").get(item);
                    if (packageName.equals(pkg) && componentName.equals(component)) {
                        type.getField("title").set(item, displayName);
                        node.getClass().getMethod("Na", String.class).invoke(node, displayName);
                        node.getClass().getMethod("setNeedDisplay").invoke(node);
                    }
                }
            }
            java.lang.reflect.Method countMethod = node.getClass().getMethod("getChildCount");
            java.lang.reflect.Method childMethod = node.getClass().getMethod("getChildAt", Integer.TYPE);
            int count = ((Integer) countMethod.invoke(node)).intValue();
            for (int i = 0; i < count; i++) {
                refreshDesktopItemTitleSceneNode(childMethod.invoke(node, i), packageName,
                        componentName, displayName);
            }
        } catch (NoSuchMethodException ignored) {
        } catch (Throwable ignored) {
        }
    }

    static int currentIconListPosition(Activity activity) {
        try {
            ListView list = firstListView(activity.getWindow().getDecorView());
            return list == null ? 0 : list.getFirstVisiblePosition();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static ListView firstListView(View view) {
        if (view instanceof ListView) {
            return (ListView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ListView found = firstListView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static ScrollView firstScrollView(View view) {
        if (view instanceof ScrollView) {
            return (ScrollView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ScrollView found = firstScrollView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }


    private static File customShareOriginal(Context context, String pkg, String component) {
        return new File(new File(context.getFilesDir(), "redirect_icons"),
                RedirectIconDB.customFileName(pkg, component) + ".original.png");
    }

    private static byte[] saveCustomIcon(Context context, String key, Uri uri) throws Exception {
        InputStream in = context.getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new IllegalArgumentException("openInputStream returned null");
        }
        Bitmap source;
        try {
            source = BitmapFactory.decodeStream(in);
        } finally {
            in.close();
        }
        if (source == null) {
            throw new IllegalArgumentException("decodeStream returned null");
        }
        Bitmap icon = squareIcon(source, 192);
        File dir = new File(context.getFilesDir(), "redirect_icons");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("mkdirs failed: " + dir);
        }
        String[] parts = splitIconKey(key);
        String fileName = RedirectIconDB.customFileName(parts[0], parts[1]);
        File out = new File(dir, fileName);
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        icon.compress(Bitmap.CompressFormat.PNG, 100, bytes);
        FileOutputStream fos = new FileOutputStream(out);
        try {
            fos.write(bytes.toByteArray());
        } finally {
            fos.close();
        }
        if (icon != source) {
            icon.recycle();
        }
        source.recycle();
        File original = customShareOriginal(context, parts[0], parts[1]);
        original.delete();
        try (InputStream originalInput = context.getContentResolver().openInputStream(uri)) {
            if (originalInput != null) {
                byte[] png = readAllBytes(originalInput, 512 * 1024);
                if (png.length >= 33 && java.nio.ByteBuffer.wrap(png).getLong() == 0x89504e470d0a1a0aL) {
                    android.util.AtomicFile stored = new android.util.AtomicFile(original);
                    FileOutputStream stream = stored.startWrite();
                    try {
                        stream.write(png);
                        stored.finishWrite(stream);
                    } catch (java.io.IOException error) {
                        stored.failWrite(stream);
                    }
                }
            }
        } catch (java.io.IOException | SecurityException ignored) {
        }
        return bytes.toByteArray();
    }

    private static Bitmap squareIcon(Bitmap source, int size) {
        int width = source.getWidth();
        int height = source.getHeight();
        int side = Math.min(width, height);
        int left = (width - side) / 2;
        int top = (height - side) / 2;
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        Rect src = new Rect(left, top, left + side, top + side);
        Rect dst = new Rect(0, 0, size, size);
        canvas.drawBitmap(source, src, dst, paint);
        return out;
    }

    private static View iconPageFooter(Context context, SettingsResourceContext settingsContext, Resources resources) {
        int layoutId = resources.getIdentifier("app_icon_settings_footer", "layout", SETTINGS_PKG);
        if (layoutId != 0) {
            try {
                return LayoutInflater.from(context).cloneInContext(settingsContext)
                        .inflate(layoutId, null, false);
            } catch (Throwable ignored) {
            }
        }
        TextView footer = text(context, getString(resources, "icon_setting_footer_text",
                "你可以选择一个普适性图标来替换未被重绘的应用程序的图标，在该应用的图标被重绘后，图标将被替换"),
                12, 0xff999999, false);
        footer.setPadding(dp(context, 30), dp(context, 18), dp(context, 30), dp(context, 18));
        footer.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        footer.setLayoutParams(new AbsListView.LayoutParams(-1, dp(context, 64)));
        return footer;
    }

    private static View iconPageUnavailableView(Context context) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(context, 38), dp(context, 90), dp(context, 38), dp(context, 90));
        root.setLayoutParams(new AbsListView.LayoutParams(-1, dp(context, 360)));

        TextView title = text(context, "应用图标功能后续接入", 18, 0xff666666, true);
        title.setGravity(Gravity.CENTER);
        TextView body = text(context,
                "该功能需要原生主题/图标包服务支持。当前版本先隐藏错误的图标替换列表，避免显示不真实的锤子图标映射。",
                14, 0xff999999, false);
        body.setGravity(Gravity.CENTER);
        body.setPadding(0, dp(context, 16), 0, 0);
        body.setSingleLine(false);

        root.addView(title, new LinearLayout.LayoutParams(-1, -2));
        root.addView(body, new LinearLayout.LayoutParams(-1, -2));
        return root;
    }

    private static TextView dialogButton(Context context, String label, int color) {
        TextView button = text(context, label, 16, color, false);
        button.setGravity(Gravity.CENTER);
        button.setClickable(true);
        return button;
    }

    static TextView text(Context context, String value, int sp, int color, boolean bold) {
        TextView tv = new TextView(context);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        tv.setGravity(Gravity.CENTER_VERTICAL);
        tv.setIncludeFontPadding(true);
        if (bold) {
            tv.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
        }
        return tv;
    }

    static TextView settingsSectionHeader(Context context, Resources resources, String value) {
        try {
            int layoutId = resources == null ? 0
                    : resources.getIdentifier("settings_section_header", "layout", SETTINGS_PKG);
            if (layoutId != 0) {
                SettingsResourceContext settingsContext = new SettingsResourceContext(context, resources);
                TextView header = (TextView) LayoutInflater.from(context).cloneInContext(settingsContext)
                        .inflate(layoutId, null, false);
                header.setText(value);
                return header;
            }
        } catch (Throwable ignored) {
        }
        TextView header = text(context, value, 15, 0x80000000, false);
        header.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        header.setPadding(dp(context, 30), dp(context, 11), 0, dp(context, 1));
        header.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        return header;
    }

    static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    static void showFailure(Activity activity, Throwable t) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(activity, 24), dp(activity, 24), dp(activity, 24), dp(activity, 24));
        root.setBackgroundColor(0xfff4f4f7);
        TextView message = text(activity,
                "maintained 桌面设置页加载失败\n\n" + shortError(t),
                16, 0xff333333, false);
        message.setGravity(Gravity.CENTER);
        root.addView(message, new LinearLayout.LayoutParams(-1, -2));
        if (LauncherSettingsOverlayHost.isShowing(activity)) {
            LauncherSettingsOverlayHost.showPageDirect(activity, root);
        } else if (LauncherSettingsOverlayHost.isLauncherActivity(activity)) {
            Log.e(LOG_TAG, "SETTINGS_FAILURE_AFTER_OVERLAY_CLOSED", t);
        } else {
            activity.setContentView(root);
        }
        SmartisanToast.show(activity, "maintained 设置页加载失败：" + t.getClass().getSimpleName(), Toast.LENGTH_LONG);
    }

    static String shortError(Throwable t) {
        StringBuilder sb = new StringBuilder();
        Throwable cur = t;
        int depth = 0;
        while (cur != null && depth < 5) {
            if (depth > 0) sb.append("\n<- ");
            sb.append(cur.getClass().getSimpleName());
            if (cur.getMessage() != null) {
                sb.append(": ").append(cur.getMessage());
            }
            cur = cur.getCause();
            depth++;
        }
        return sb.toString();
    }

    static final class ThemeEntry {
        final String id;
        final String pkg;
        final String name;
        final boolean local;

        ThemeEntry(String id, String pkg, String name, boolean local) {
            this.id = id;
            this.pkg = pkg;
            this.name = name;
            this.local = local;
        }
    }

    static void bindGridCellAppearance(View view, int position, int count) {
        SettingsAppearance.setCard(view, SettingsAppearance.Card.grid(position, count),
                isSettingsDarkMode(view.getContext()));
    }

    private static Drawable loadChoiceLibraryIcon(Context context, Resources resources,
            String sourceId, boolean cachedOnly) {
        return loadChoiceLibraryIcon(context, resources, sourceId, cachedOnly, null);
    }

    static Drawable loadChoiceLibraryIcon(Context context, Resources resources,
            String sourceId, boolean cachedOnly, java.util.concurrent.atomic.AtomicReference<String> verifiedDigest) {
        if (isImprovedIconEnabled(context) && IconHubSource.isAvailable(context)) {
            if (IconHubSource.isUnavailable(sourceId)) return null;
            IconPreviewRepository repo = IconPreviewRepository.get(context);
            String digest = sIconHubDigests.get(sourceId);
            Bitmap bitmap = repo.readVerifiedIconHubRaster(digest);
            if (!isUsableIconBitmap(bitmap) && !cachedOnly) {
                // A thumbnail or a stale digest cannot stand in for the original.
                Map<String, String> published = IconHubSource.resolve(context,
                        new ArrayList<>(Collections.singletonList(sourceId)), false,
                        new String[2], new ArrayList<String>());
                if (published != null) {
                    digest = published.get(sourceId);
                    bitmap = repo.readVerifiedIconHubRaster(digest);
                    if (!isUsableIconBitmap(bitmap) && !TextUtils.isEmpty(digest)
                            && repo.cacheIconHubOriginal(sourceId, digest)) {
                        bitmap = repo.readVerifiedIconHubRaster(digest);
                    }
                }
            }
            if (!isUsableIconBitmap(bitmap)) return null;
            if (verifiedDigest != null) verifiedDigest.set(digest);
            return new BitmapDrawable(resources, bitmap);
        }
        Drawable local = libraryIconDrawableNonBlocking(context, resources, sourceId);
        if (local != null || cachedOnly) return local;
        // Ask IconHub for the original through the existing desktop cache path.
        Bitmap downloaded = smartisanNetworkIconBitmap(context, sourceId, true);
        if (downloaded != null && isImprovedIconEnabled(context)) {
            java.util.Set<String> affected = promoteDownloadedImprovedIcon(context, sourceId);
            if (!affected.isEmpty()) scheduleSmartisanIconRefresh(context, affected);
        }
        return downloaded == null ? null : new BitmapDrawable(context.getResources(), downloaded);
    }

    /** Search and chooser previews use the desktop RAW resolver on the existing worker. */
    public static Drawable loadLibraryIconForPreview(Context context, String sourceId, boolean cachedOnly) {
        if (Looper.myLooper() == Looper.getMainLooper()) return null;
        final Resources resources;
        try {
            resources = settingsResources(context);
        } catch (Exception error) {
            throw new IllegalStateException("Icon preview resources unavailable", error);
        }
        return loadChoiceLibraryIcon(context, resources, sourceId, cachedOnly);
    }

    private static List<String> choiceLibrarySourceIds(Context activity, Resources resources, IconManager iconManager, RedirectIconInfo info) {
        if (isImprovedIconEnabled(activity)) {
            List<String> published = IconHubSource.candidates(activity, info.packageName, info.componentName);
            if (published != null) return published;
        }
        ArrayList<String> names = new ArrayList<String>();
        IconPreviewRepository repository = IconPreviewRepository.get(activity);
        IconPreviewRepository.ImprovedCandidate mainCandidate =
                repository.resolveImprovedCandidate(info.packageName, info.componentName);
        if (mainCandidate.exists && !names.contains(mainCandidate.sourceId)) {
            names.add(mainCandidate.sourceId);
        }
        String alias = smartisanSystemIconAlias(activity, iconManager.getResolveInfo(info.packageName, info.componentName));
        if (alias != null && !names.contains(alias)) {
            names.add(alias);
        }
        String baseName = info.packageName;
        if (alias == null && !names.contains(baseName)) {
            names.add(baseName);
        }
        List<String> repoVariants = repository.getVariantsForPackage(info.packageName);
        if (repoVariants != null) {
            for (String v : repoVariants) {
                if (!TextUtils.isEmpty(v) && !names.contains(v)) names.add(v);
            }
        }
        List<String> variants = iconVariantNames(activity, info.packageName);
        if (variants != null) {
            for (String v : variants) {
                String name = stripPng(v);
                if (!TextUtils.isEmpty(name) && !names.contains(name)) names.add(name);
            }
        }
        RedirectIconInfo latest = RedirectIconDB.getRedirectIconMetadata(activity, info.packageName, info.componentName);
        if (RedirectIconDB.MODE_RESOURCE.equals(RedirectIconDB.modeOf(latest))) {
            String current = RedirectIconDB.resourceNameOf(latest);
            if (!TextUtils.isEmpty(current) && !names.contains(current)) names.add(0, current);
        }
        // The legacy list contains drawable stems. Resolve both spellings against
        // one published snapshot before exposing a selectable library entry.
        ArrayList<String> lookup = new ArrayList<>();
        Map<String, String> variantIds = new java.util.LinkedHashMap<>();
        for (String name : names) {
            if (!IconHubSource.isValidSourceId(name)) continue;
            lookup.add(name);
            if (!name.equals(baseName) && name.indexOf('~') < 0) {
                String variant = baseName + "~" + name;
                if (IconHubSource.isValidSourceId(variant)) {
                    variantIds.put(name, variant);
                    lookup.add(variant);
                }
            }
        }
        String matched = sIconHubMatches.get(info.packageName + "/" + info.componentName);
        if (IconHubSource.isValidSourceId(matched) && !names.contains(matched)) {
            names.add(0, matched);
            lookup.add(matched);
        }
        Map<String, String> published = IconHubSource.isAvailable(activity)
                ? IconHubSource.resolve(activity, lookup, false, new String[2], new ArrayList<String>()) : null;
        java.util.LinkedHashSet<String> usable = new java.util.LinkedHashSet<>();
        for (String name : names) {
            if (!IconHubSource.isValidSourceId(name)) continue;
            if (IconHubSource.isUnavailable(name)) continue;
            String variant = variantIds.get(name);
            boolean variantPublished = published != null && variant != null && !TextUtils.isEmpty(published.get(variant));
            boolean namePublished = published != null && !TextUtils.isEmpty(published.get(name));
            boolean builtIn = isBuiltInResource(activity, resources, name);
            if (variantPublished) {
                usable.add(variant);
            } else if (namePublished || (builtIn && (published == null || !isImprovedIconEnabled(activity)))) {
                usable.add(name);
            } else if (published != null) {
                // 已联网解析，但在 IconHub 中已无此资源且不是内置资源 -> 属于下架/失效图标，清理旧缓存
                File deadCache = new File(new File(activity.getFilesDir(), SMARTISAN_ICON_CACHE_DIR), name + ".png");
                if (deadCache.exists()) deadCache.delete();
            } else if (hasLocalChoiceSource(activity, resources, name)) {
                usable.add(name);
            }
        }
        return new ArrayList<>(usable);
    }

    private static boolean isBuiltInResource(Context context, Resources resources, String sourceId) {
        if (context == null || TextUtils.isEmpty(sourceId) || sourceId.startsWith("ch-")) return false;
        String name = candidateIdToDrawableName(sourceId);
        try {
            if (resources != null && resources.getIdentifier(name, "drawable", SETTINGS_PKG) != 0) return true;
            if (context.getResources().getIdentifier(name, "drawable", context.getPackageName()) != 0) return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static String selectedChoiceKey(Context activity, Resources resources, ResolveInfo resolved, RedirectIconInfo info) {
        return resolveManagedIconSource(activity, resolved, resources, null).choiceKey;
    }

    private static boolean hasLocalChoiceSource(Context context, Resources resources, String sourceId) {
        if (IconHubSource.isUnavailable(sourceId)) return false;
        String name = candidateIdToDrawableName(sourceId);
        if (resources.getIdentifier(name, "drawable", SETTINGS_PKG) != 0
                || context.getResources().getIdentifier(name, "drawable", context.getPackageName()) != 0) return true;
        File raw = new File(new File(context.getFilesDir(), SMARTISAN_ICON_CACHE_DIR), sourceId + ".png");
        return raw.isFile() && raw.length() > 0L;
    }

    /** Preserve automatic-source promotion after a preview yields to the IO executor. */
    public static void onPreviewLibrarySourceDownloaded(Context context, String sourceId, String pkg, String component) {
        if (!isImprovedIconEnabled(context)) return;
        RedirectIconInfo info = RedirectIconDB.getRedirectIconMetadata(context, pkg, component);
        if (!RedirectIconDB.MODE_AUTO.equals(RedirectIconDB.modeOf(info))) return;
        IconPreviewRepository.ImprovedCandidate primary = IconPreviewRepository.get(context).resolveImprovedCandidate(pkg, component);
        if (!sourceId.equals(primary.sourceId)) return;
        IconPreviewRepository.get(context).invalidateAppCandidates(pkg);
        java.util.Set<String> affected = promoteDownloadedImprovedIcon(context, sourceId);
        if (!affected.isEmpty()) scheduleSmartisanIconRefresh(context, affected);
    }

    private static List<String> iconVariantNames(Context context, String packageName) {
        if (TextUtils.isEmpty(packageName)) {
            return Collections.emptyList();
        }
        Map<String, List<String>> map = loadIconVariantMap(context);
        List<String> exact = map == null ? null : map.get(packageName);
        if (exact != null && !exact.isEmpty()) {
            return exact;
        }
        return Collections.emptyList();
    }

    private static Map<String, List<String>> loadIconVariantMap(Context context) {
        if (sIconVariants != null) {
            return sIconVariants;
        }
        HashMap<String, List<String>> out = new HashMap<String, List<String>>();
        InputStream in = null;
        try {
            AssetManager assets = context == null ? null : context.getAssets();
            if (assets == null) {
                sIconVariants = out;
                return out;
            }
            in = assets.open("icons/variants.json");
            String json = new String(readAllBytes(in, 1024 * 1024), "UTF-8");
            JSONObject root = new JSONObject(json);
            JSONObject variants = root.optJSONObject("variants");
            if (variants != null) {
                JSONArray names = variants.names();
                if (names != null) {
                    for (int i = 0; i < names.length(); i++) {
                        String pkg = names.optString(i, null);
                        JSONArray arr = pkg == null ? null : variants.optJSONArray(pkg);
                        if (pkg == null || arr == null) {
                            continue;
                        }
                        ArrayList<String> list = new ArrayList<String>();
                        for (int j = 0; j < arr.length(); j++) {
                            String value = stripPng(arr.optString(j, null));
                            if (!TextUtils.isEmpty(value) && !list.contains(value)) {
                                list.add(value);
                            }
                        }
                        if (!list.isEmpty()) {
                            out.put(pkg, list);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable ignored) {
                }
            }
        }
        sIconVariants = out;
        return out;
    }

    private static String stripPng(String value) {
        if (value == null) {
            return null;
        }
        String out = value.trim();
        if (out.toLowerCase(Locale.US).endsWith(".png")) {
            out = out.substring(0, out.length() - 4);
        }
        return out;
    }

    private static final class AppIconAdapter extends BaseAdapter {
        private static final int TYPE_SECTION = 0;
        private static final int TYPE_APP = 1;
        private final Activity activity;
        private final SettingsResourceContext context;
        private final Resources resources;
        private final IconManager iconManager;
        private final List<RedirectIconInfo> apps = new ArrayList<RedirectIconInfo>();
        private final List<Object> rows = new ArrayList<Object>();
        private final LayoutInflater inflater;
        private final AppIconRowRenderer rowRenderer;
        private final IconPreviewRepository.RequestSession requestSession;
        private long iconDataGeneration;
        private long publishedIconDataGeneration = -1L;
        private IconPreviewRepository.RequestSession choiceSession;
        private boolean choiceApplyPending;
        private int groupingGeneration;
        private String searchQuery = "";
        private final List<RedirectIconInfo> normalRows = new ArrayList<>();
        private final java.util.HashSet<String> redrawnRows = new java.util.HashSet<>();
        private AppIconSearchIndex<RedirectIconInfo> searchIndex;
        private Runnable rowsReadyAction;
        private Runnable rowsFailedAction;
        private final java.util.HashSet<String> managedRows = new java.util.HashSet<String>();
        private Map<String, Long> rowVersions = Collections.emptyMap();
        private Map<String, String> rowLabels = Collections.emptyMap();

        AppIconAdapter(Activity activity, SettingsResourceContext context, Resources resources) {
            this.activity = activity;
            this.requestSession = sCurrentIconPageSession;
            this.context = context;
            this.resources = resources;
            this.inflater = LayoutInflater.from(activity).cloneInContext(context);
            this.rowRenderer = createRowRenderer();
            this.iconManager = new IconManager(activity);
            this.apps.addAll(loadEntries(activity, this.iconManager));
            rebuildRows();
        }

        AppIconAdapter(Activity activity, SettingsResourceContext context, Resources resources,
                       List<RedirectIconInfo> entries) {
            this(activity, context, resources, entries, new IconManager(activity));
        }

        AppIconAdapter(Activity activity, SettingsResourceContext context, Resources resources,
                       List<RedirectIconInfo> entries, IconManager iconManager) {
            this.activity = activity;
            this.requestSession = sCurrentIconPageSession;
            this.context = context;
            this.resources = resources;
            this.inflater = LayoutInflater.from(activity).cloneInContext(context);
            this.rowRenderer = createRowRenderer();
            this.iconManager = iconManager == null ? new IconManager(activity) : iconManager;
            if (entries != null) {
                this.apps.addAll(entries);
            }
            // The page seeds matching published rows before deciding whether to refresh.
        }

        private AppIconRowRenderer createRowRenderer() {
            return new AppIconRowRenderer(activity, context, resources, inflater,
                    new AppIconRowRenderer.Callbacks() {
                        public Drawable loadOfficialIcon(ResolveInfo resolveInfo) {
                            return resolveInfo == null ? null
                                    : loadApkIcon(resolveInfo, activity.getApplicationContext().getPackageManager());
                        }
                        public Drawable loadManagedIcon(ResolveInfo resolveInfo) {
                            return resolveManagedIcon(activity.getApplicationContext(), resolveInfo, resources, null);
                        }
                        public void onSelectOriginal(View rowView, RedirectIconInfo info) {
                            selectOriginal(rowView, info);
                        }
                        public void onOpenIconChoice(View rowView, RedirectIconInfo info) {
                            showIconChoiceDialog(rowView, info);
                        }
                    });
        }

        static List<RedirectIconInfo> loadEntries(Context context) {
            return loadEntries(context, new IconManager(context));
        }

        static List<RedirectIconInfo> loadEntries(Context context, final IconManager iconManager) {
            final ArrayList<RedirectIconInfo> result = new ArrayList<RedirectIconInfo>();
            long started = android.os.SystemClock.elapsedRealtime();
            try {
                List<RedirectIconInfo> resolved = iconManager.getIconRedirectedApplications();
                int filtered = 0;
                for (int i = 0; i < resolved.size(); i++) {
                    RedirectIconInfo info = resolved.get(i);
                    ResolveInfo resolveInfo = iconManager.getResolveInfo(info.packageName, info.componentName);
                    if (shouldShowIconEntry(resolveInfo)) {
                        result.add(info);
                    } else {
                        filtered++;
                        logOperation(context, "ICON_FILTER", "package=" + info.packageName
                                + ", component=" + info.componentName + ", resolve=" + (resolveInfo != null));
                    }
                }
                logOperation(context, "ICON_LIST", "redirected_count=" + resolved.size()
                        + ", visible_count=" + result.size() + ", filtered_count=" + filtered);
                final HashMap<String, String> labels = new HashMap<String, String>();
                Collections.sort(result, new Comparator<RedirectIconInfo>() {
                    public int compare(RedirectIconInfo a, RedirectIconInfo b) {
                        String la = cachedLabel(labels, iconManager, a);
                        String lb = cachedLabel(labels, iconManager, b);
                        return la.compareToIgnoreCase(lb);
                    }
                });
            } catch (Throwable ignored) {
                logOperation(context, "ICON_LIST", "resolve_failed " + shortError(ignored));
            }
            logOperation(context, "ICON_LIST", "resolve_elapsed_ms="
                    + (android.os.SystemClock.elapsedRealtime() - started));
            return result;
        }

        private static String cachedLabel(HashMap<String, String> labels, IconManager iconManager,
                                          RedirectIconInfo info) {
            if (info == null) {
                return "";
            }
            String key = info.packageName + ";" + info.componentName;
            String label = labels.get(key);
            if (label == null) {
                label = iconManager.getLableForPackage(info.packageName, info.componentName);
                if (label == null) {
                    label = "";
                }
                labels.put(key, label);
            }
            return label;
        }

        public int getCount() {
            return rows.size();
        }

        public Object getItem(int position) {
            return rows.get(position);
        }

        public long getItemId(int position) {
            return position;
        }

        boolean isActivityInvalid() {
            return activity == null || activity.isFinishing()
                    || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed());
        }

        /** Invalidates selection and previews, rejecting results from earlier generations. */
        void invalidateIconData() {
            invalidateIconData(true);
        }

        /** Refresh preview selection without regrouping after a global disable. */
        void invalidateIconData(boolean rebuildSections) {
            if (isActivityInvalid()) {
                return;
            }
            // This adapter's worker is cancelled when the chooser returns to a new
            // page session. Keep the known rows for an instant first frame, but
            // force that new page to refresh its saved source/section snapshot.
            synchronized (MaintainedLauncherSettingsHost.class) {
                sIconPageDataCacheUptime = 0L;
            }
            iconDataGeneration++;
            IconPreviewRepository.get(activity).invalidateCandidates();
            rebuildRows(rebuildSections);
            logOperation(activity, "ICON_ADAPTER_INVALIDATED",
                    "generation=" + iconDataGeneration + ", count=" + apps.size()
                            + ", rebuildSections=" + rebuildSections);
        }

        public View getView(int position, View convertView, android.view.ViewGroup parent) {
            Object item = rows.get(position);
            if (item instanceof IconSection) {
                return rowRenderer.bindSectionHeader(convertView, parent, ((IconSection) item).title);
            }
            // Rows are the worker-published DB snapshot. Binding must not read custom PNGs or query PM.
            final RedirectIconInfo info = (RedirectIconInfo) item;
            final ResolveInfo resolveInfo = iconManager.getResolveInfo(info.packageName, info.componentName);
            final int iconPx = dp(activity, 52);
            final long versionStamp = rowVersion(info.packageName);
            final IconPreviewRepository previews = IconPreviewRepository.get(activity);
            final IconPreviewRepository.IconRenderKey officialKey = new IconPreviewRepository.IconRenderKey(
                    info.packageName, info.componentName, info.ownerId, "DEFAULT", "", versionStamp,
                    iconPx, activity.getResources().getDisplayMetrics().densityDpi, 1);
            // The list's selected preview must use the identical decision as the
            // launcher icon and the single-app header; candidate tiles are choices,
            // not a second rendering policy.
            final boolean hasCandidate = managedRows.contains(rowIdentity(info));
            final IconPreviewRepository.IconRenderKey effectiveKey = hasCandidate
                    ? managedRowKey(info, versionStamp, iconPx) : null;
            return rowRenderer.bindAppRow(convertView, parent, info, resolveInfo, previews, requestSession,
                    officialKey, effectiveKey, hasCandidate, rowLabels.get(rowIdentity(info)),
                    cardBackgroundFor(position), (int) iconDataGeneration);
        }

        public int getViewTypeCount() {
            return 2;
        }

        public int getItemViewType(int position) {
            return rows.get(position) instanceof IconSection ? TYPE_SECTION : TYPE_APP;
        }

        private String rowIdentity(RedirectIconInfo info) {
            return info.ownerId + "|" + info.packageName + "|" + info.componentName;
        }

        /** Reuse the previous published metadata until the background refresh is ready. */
        private boolean seedKnownRows(AppIconAdapter previous) {
            if (previous == null || previous.activity != activity || previous.normalRows.isEmpty()
                    || previous.publishedIconDataGeneration != previous.iconDataGeneration
                    || previous.apps.size() != apps.size()) return false;
            java.util.HashSet<String> identities = new java.util.HashSet<String>();
            for (RedirectIconInfo info : apps) identities.add(rowIdentity(info));
            for (RedirectIconInfo info : previous.apps)
                if (!identities.remove(rowIdentity(info))) return false;
            if (!identities.isEmpty()) return false;
            normalRows.addAll(previous.normalRows);
            redrawnRows.addAll(previous.redrawnRows);
            managedRows.addAll(previous.managedRows);
            rowVersions = previous.rowVersions;
            rowLabels = previous.rowLabels;
            searchIndex = previous.searchIndex;
            publishedIconDataGeneration = iconDataGeneration;
            return true;
        }

        private void rebuildRows() {
            rebuildRows(true);
        }

        private void rebuildRows(final boolean rebuildSections) {
            final int generation = ++groupingGeneration;
            final long dataGeneration = iconDataGeneration;
            final ArrayList<RedirectIconInfo> snapshot = new ArrayList<RedirectIconInfo>(apps);
            final Context appContext = activity.getApplicationContext();
            final IconPreviewRepository previews = IconPreviewRepository.get(appContext);
            previews.schedule(requestSession, IconPreviewRepository.Priority.P0_VISIBLE, new Runnable() {
                public void run() {
                    try {
                        final ArrayList<RedirectIconInfo> grouped = new ArrayList<>();
                        final java.util.HashSet<String> redrawnIds = new java.util.HashSet<>();
                        final java.util.HashSet<String> managed = new java.util.HashSet<String>();
                        final Map<String, Long> versions = new HashMap<String, Long>();
                        final Map<String, String> labels = new HashMap<String, String>();
                        ArrayList<RedirectIconInfo> redrawn = new ArrayList<RedirectIconInfo>();
                        ArrayList<RedirectIconInfo> unredrawn = new ArrayList<RedirectIconInfo>();
                        final AppIconSearchIndex<RedirectIconInfo> index = new AppIconSearchIndex<RedirectIconInfo>();
                        boolean buildSearchIndex = true;
                        boolean dynamic = LauncherSettingBridge.dynamicWeatherCalendarEnabled(appContext);
                        for (RedirectIconInfo info : snapshot) {
                            if (isActivityInvalid() || (requestSession != null
                                    && !previews.isSessionActive(requestSession))) return;
                            RedirectIconInfo latest = RedirectIconDB.getRedirectIconInfo(appContext,
                                    info.packageName, info.componentName);
                            RedirectIconInfo effective = latest != null ? latest : info;
                            if (!versions.containsKey(info.packageName))
                                versions.put(info.packageName, packageVersionStamp(appContext, info.packageName));
                            String label = iconManager.getLableForPackage(info.packageName, info.componentName);
                            labels.put(rowIdentity(effective), label);
                            if (buildSearchIndex) index.add(effective, label, info.packageName, info.componentName);
                            ResolveInfo resolved = iconManager.getResolveInfo(effective.packageName,
                                    effective.componentName);
                            // Keep the same source decision, including malformed-image fallback.
                            ManagedIconSource source = resolveManagedIconSource(appContext, resolved, resources, null);
                            Drawable managedDrawable = source.drawable;
                            boolean hasManaged = managedDrawable != null;
                            String selectedKey = source.choiceKey;
                            if (hasManaged && selectedKey.startsWith("IMPROVED:")) {
                                previews.seedCachedCandidate(info.packageName, info.componentName, info.ownerId,
                                        selectedKey.substring(9), managedDrawable, true);
                            }
                            if (hasManaged) managed.add(rowIdentity(effective));
                            if (hasManaged || (dynamic && LauncherSettingBridge.isDynamicIconPackage(effective.packageName)))
                                redrawn.add(effective);
                            else unredrawn.add(effective);
                        }
                        for (RedirectIconInfo info : redrawn) redrawnIds.add(rowIdentity(info));
                        grouped.addAll(redrawn);
                        grouped.addAll(unredrawn);
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            public void run() {
                                if (generation != groupingGeneration || dataGeneration != iconDataGeneration
                                        || isActivityInvalid() || (requestSession != null
                                        && !previews.isSessionActive(requestSession))) return;
                                publishedIconDataGeneration = dataGeneration;
                                searchIndex = index;
                                if (rebuildSections) {
                                    normalRows.clear();
                                    normalRows.addAll(grouped);
                                    redrawnRows.clear();
                                    redrawnRows.addAll(redrawnIds);
                                }
                                filterSearchRows();
                                managedRows.clear(); managedRows.addAll(managed);
                                rowVersions = versions; rowLabels = labels;
                                notifyDataSetChanged();
                                if (rowsReadyAction != null) rowsReadyAction.run();
                            }
                        });
                    } catch (final RuntimeException error) {
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            public void run() {
                                if (generation != groupingGeneration || dataGeneration != iconDataGeneration
                                        || isActivityInvalid() || (requestSession != null
                                        && !previews.isSessionActive(requestSession))) return;
                                logOperation(activity, "ICON_LIST", "group_failed " + shortError(error));
                                if (rowsFailedAction != null) rowsFailedAction.run();
                            }
                        });
                    }
                }
            });
        }

        void setSearchQuery(String query) {
            searchQuery = AppIconSearchIndex.normalize(query);
            filterSearchRows();
            notifyDataSetChanged();
        }

        void refreshIconFilter() {
            filterSearchRows();
            notifyDataSetChanged();
        }

        private void filterSearchRows() {
            rows.clear();
            boolean searching = !searchQuery.isEmpty();
            if (searching && searchIndex == null) return;
            List<RedirectIconInfo> candidates = searching ? searchIndex.filter(searchQuery) : normalRows;
            for (RedirectIconInfo info : candidates) {
                if (sAppIconFilter == 0 || redrawnRows.contains(rowIdentity(info)) == (sAppIconFilter == 1)) {
                    rows.add(info);
                }
            }
            if (publishedIconDataGeneration >= 0L && rows.isEmpty()) {
                rows.add(new IconSection(getString(context, "icon_filter_empty", "没有符合条件的应用")));
            }
        }

        private String cardBackgroundFor(int position) {
            boolean first = position == 0 || rows.get(position - 1) instanceof IconSection;
            boolean last = position == rows.size() - 1 || rows.get(position + 1) instanceof IconSection;
            return AppIconRowRenderer.cardBackgroundFor(first, last);
        }

        private long rowVersion(String pkg) {
            Long stamp = rowVersions.get(pkg);
            return stamp == null ? 0L : stamp.longValue();
        }

        private IconPreviewRepository.IconRenderKey managedRowKey(RedirectIconInfo info, long version, int px) {
            return new IconPreviewRepository.IconRenderKey(info.packageName, info.componentName, info.ownerId,
                    "SETTINGS_MANAGED", String.valueOf(IconPreviewRepository.get(activity).candidateRevision()),
                    version, px, activity.getResources().getDisplayMetrics().densityDpi, 1);
        }

        /** Scroll callbacks only enqueue bounded work; no bitmap work or UI refresh happens here. */
        void requestVisibleRange(int first, int count, IconPreviewRepository.Priority priority) {
            if (isActivityInvalid() || count <= 0) return;
            final IconPreviewRepository previews = IconPreviewRepository.get(activity);
            int end = Math.min(rows.size(), Math.max(0, first) + count);
            for (int position = Math.max(0, first); position < end; position++) {
                Object item = rows.get(position);
                if (!(item instanceof RedirectIconInfo)) continue;
                final RedirectIconInfo info = (RedirectIconInfo) item;
                final ResolveInfo resolved = iconManager.getResolveInfo(info.packageName, info.componentName);
                if (resolved == null) continue;
                int px = dp(activity, 52);
                long version = rowVersion(info.packageName);
                IconPreviewRepository.IconRenderKey official = new IconPreviewRepository.IconRenderKey(
                        info.packageName, info.componentName, info.ownerId, "DEFAULT", "", version, px,
                        activity.getResources().getDisplayMetrics().densityDpi, 1);
                previews.request(requestSession, official, priority, new IconPreviewRepository.DrawableLoader() {
                    public Drawable load() { return loadApkIcon(resolved, activity.getPackageManager()); }
                }, null);
                if (!managedRows.contains(rowIdentity(info))) continue;
                IconPreviewRepository.IconRenderKey effective = managedRowKey(info, version, px);
                previews.request(requestSession, effective, priority, new IconPreviewRepository.DrawableLoader() {
                    public Drawable load() {
                        return previewIconDrawable(activity.getApplicationContext(), resolved, resources);
                    }
                }, null);
            }
        }

        private Drawable plusIcon(Resources resources) {
            Drawable icon = safeDrawable(resources, drawable(resources, "ic_add_icon_plus"));
            if (icon == null) {
                icon = safeDrawable(resources, drawable(resources, "default_icon_1"));
            }
            return icon;
        }

        private void selectOriginal(View row, RedirectIconInfo info) {
            if (info == null) {
                return;
            }
            info.useImprovedAppIcon = false;
            info.drawableName = RedirectIconDB.MODE_ORIGINAL;
            info.iconData = null;
            RedirectIconDB.resetIconToDefault(activity, info.packageName, info.componentName);
            IconHubSource.setOriginalIcon(activity, info.packageName, info.componentName);
            forceUpdateIcon(activity, info);
            invalidateIconData();
        }

        private void showIconChoiceDialog(final View row, final RedirectIconInfo info) {
            if (info == null) {
                return;
            }
            showIconChoicePage(row, info, currentIconListPosition(activity));
        }

        private void showIconChoicePage(final View row, final RedirectIconInfo info, final int returnScrollY) {
            showIconChoicePage(row, info, returnScrollY, 0, true);
        }

        private void showIconChoicePage(final View row, final RedirectIconInfo info, final int returnScrollY,
                final int choiceScrollY, boolean forward) {
            cancelCurrentIconPageSession(activity);
            choiceSession = IconPreviewRepository.get(activity).openSession("APP_ICON_CHOICE");
            choiceApplyPending = false;
            sCurrentIconPageSession = choiceSession;
            sCurrentIconPageOwner = new WeakReference<Activity>(activity);
            IconChoicePage.showChoicePage(activity, context, resources, iconManager,
                    row, info, returnScrollY, choiceScrollY, forward, createChoiceCallbacks());
        }

        private IconChoicePage.Callbacks createChoiceCallbacks() {
            return new IconChoicePage.Callbacks() {
                public IconPreviewRepository.RequestSession session() { return choiceSession; }
                public boolean isActivityInvalid() { return AppIconAdapter.this.isActivityInvalid(); }
                public boolean isApplyPending() { return choiceApplyPending; }
                public void setApplyPending(boolean pending) { choiceApplyPending = pending; }
                public boolean sameCandidates(Object cached, List<AppIconCandidate> current) {
                    return sameChoiceCandidates(cached, current);
                }
                public void discoverCandidates(final RedirectIconInfo info,
                                               IconPreviewRepository.CandidateCallback callback) {
                    IconPreviewRepository.get(activity).discoverCandidates(
                            choiceSession, info.packageName, info.componentName, info.ownerId,
                            new IconPreviewRepository.CandidateLibrary() {
                                public List<String> sourceIds() {
                                    return choiceLibrarySourceIds(activity, resources, iconManager, info);
                                }
                                public boolean contains(String id) { return true; }
                                public List<AppIconCandidate> extraCandidates() {
                                    RedirectIconInfo latest = RedirectIconDB.getRedirectIconMetadata(
                                            activity, info.packageName, info.componentName);
                                    String pack = RedirectIconDB.packNameOf(latest);
                                    String name = RedirectIconDB.packDrawableNameOf(latest);
                                    if (TextUtils.isEmpty(pack) || TextUtils.isEmpty(name)
                                            || !IconSourceManager.isInstalledIconPack(activity, pack)) {
                                        return Collections.emptyList();
                                    }
                                    return Collections.singletonList(new AppIconCandidate(
                                            AppIconCandidate.TYPE_PACKED, pack,
                                            IconPackManager.getIconPackLabel(activity, pack),
                                            true, name, packageVersionStamp(activity, pack), true));
                                }
                                public Drawable load(String id, boolean cachedOnly) {
                                    return loadChoiceLibraryIcon(activity, resources, id, cachedOnly);
                                }
                                public String selectedKey() {
                                    return selectedChoiceKey(activity, resources,
                                            iconManager.getResolveInfo(info.packageName, info.componentName), info);
                                }
                            }, callback);
                }
                public Drawable loadCandidateDrawable(RedirectIconInfo info, AppIconCandidate choice) {
                    return iconDrawableForChoice(info, choice);
                }
                public Drawable plusIconDrawable() { return plusIcon(resources); }
                public void applyCandidate(View row, RedirectIconInfo info, AppIconCandidate choice,
                                           int returnScrollY, String verifiedDigest) {
                    applyChoice(row, info, choice, returnScrollY, verifiedDigest);
                }
                public void pickFromAlbum(RedirectIconInfo info, int returnScrollY) {
                    pickCustomIcon(info, returnScrollY);
                }
                public void invalidateAfterRename() {
                    invalidateIconData(false);
                }
                public String resolveSelectedKey(RedirectIconInfo info) {
                    return selectedChoiceKey(activity, resources,
                            iconManager.getResolveInfo(info.packageName, info.componentName), info);
                }
                public void reopenChoice(View row, RedirectIconInfo info, int returnScrollY,
                                         int choiceScrollY, boolean forward) {
                    showIconChoicePage(row, info, returnScrollY, choiceScrollY, forward);
                }
            };
        }

        private boolean sameChoiceCandidates(Object cached, List<AppIconCandidate> current) {
            if (!(cached instanceof List)) return false;
            List<?> previous = (List<?>) cached;
            if (previous.size() != current.size()) return false;
            for (int i = 0; i < current.size(); i++) {
                if (!(previous.get(i) instanceof AppIconCandidate)) return false;
                AppIconCandidate a = (AppIconCandidate) previous.get(i), b = current.get(i);
                if (!a.stableKey.equals(b.stableKey) || a.selected != b.selected
                        || a.packVersion != b.packVersion || !a.packLabel.equals(b.packLabel)
                        || !a.packDrawableName.equals(b.packDrawableName)) return false;
            }
            return true;
        }

        private Drawable iconDrawableForChoice(RedirectIconInfo info, AppIconCandidate choice) {
            if (choice == null) {
                return null;
            }
            if (choice.type == AppIconCandidate.TYPE_ORIGINAL) {
                return iconManager.getOfficialIcon(info);
            }
            if (choice.type == AppIconCandidate.TYPE_LIBRARY) {
                return loadChoiceLibraryIcon(activity, resources, choice.sourceId, false);
            }
            if (choice.type == AppIconCandidate.TYPE_PACKED) {
                return TextUtils.isEmpty(choice.packDrawableName)
                        ? IconPackManager.getPackedIcon(activity, choice.packPackage, info.packageName, info.componentName)
                        : IconPackManager.loadCandidateDrawable(activity, choice);
            }
            if (choice.type == AppIconCandidate.TYPE_CUSTOM) {
                RedirectIconInfo latest = RedirectIconDB.getRedirectIconInfo(activity, info.packageName, info.componentName);
                byte[] iconData = latest == null ? null : latest.iconData;
                if (iconData == null) {
                    iconData = RedirectIconDB.getRedirectIcon(activity, info.packageName, info.componentName);
                }
                if (iconData != null) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(iconData, 0, iconData.length);
                    if (bitmap != null) {
                        return new BitmapDrawable(activity.getResources(), bitmap);
                    }
                }
                return null;
            }
            return null;
        }

        private void applyChoice(View row, RedirectIconInfo info, AppIconCandidate choice, int returnScrollY) {
            applyChoice(row, info, choice, returnScrollY, null);
        }

        private void applyChoice(View row, RedirectIconInfo info, AppIconCandidate choice,
                                 int returnScrollY, String verifiedDigest) {
            if (choice == null || info == null) {
                return;
            }
            Log.i("SmartisanPerf", "ICON_CHOICE_APPLY target=" + info.packageName
                    + " component=" + info.componentName + " source=" + choice.stableKey);
            if (choice.type == AppIconCandidate.TYPE_ORIGINAL) {
                selectOriginal(row, info);
                return;
            }
            if (choice.type == AppIconCandidate.TYPE_CUSTOM) {
                pickCustomIcon(info, returnScrollY);
                return;
            }
            if (choice.type == AppIconCandidate.TYPE_LIBRARY) {
                info.useImprovedAppIcon = true;
                info.drawableName = RedirectIconDB.MODE_RESOURCE + ":" + choice.sourceId;
                info.iconData = null;
                saveSelectedLibraryIcon(activity, info.packageName, info.componentName, choice.sourceId, verifiedDigest);
                forceUpdateIcon(activity, info);
                invalidateIconData();
            }
            if (choice.type == AppIconCandidate.TYPE_PACKED) {
                info.useImprovedAppIcon = true;
                info.drawableName = RedirectIconDB.MODE_PACK + ":" + choice.sourceId
                        + (choice.explicitPackDrawable ? "#" + choice.packDrawableName : "");
                info.iconData = null;
                RedirectIconDB.updatePackIcon(activity, info.packageName, info.componentName, choice.sourceId,
                        choice.explicitPackDrawable ? choice.packDrawableName : "");
                forceUpdateIcon(activity, info);
                invalidateIconData();
            }
        }

        private void pickCustomIcon(RedirectIconInfo info, int returnScrollY) {
            activity.getSharedPreferences(ICON_OVERRIDE_PREFS, Context.MODE_PRIVATE).edit()
                    .putString(PREF_PENDING_CUSTOM_ICON_KEY, info.getPrimaryId())
                    .putInt(PREF_PENDING_CUSTOM_ICON_RETURN_SCROLL_Y, returnScrollY)
                    .putInt(PREF_PENDING_CUSTOM_ICON_CHOICE_SCROLL_Y, currentScrollY(activity))
                    .putBoolean(PREF_PENDING_CUSTOM_ICON_RESTORE_CHOICE, true).apply();
            beginPickCustomIcon(activity);
        }

        static long packageVersionStamp(Context context, String packageName) {
            if (context == null || TextUtils.isEmpty(packageName)) return 0L;
            try {
                return context.getPackageManager().getPackageInfo(packageName, 0).lastUpdateTime;
            } catch (Throwable ignored) {
                return 0L;
            }
        }

        private static String iconSourceType(String mode, IconSourceManager.Selection global) {
            if (RedirectIconDB.MODE_CUSTOM.equals(mode)) return "CUSTOM";
            if (RedirectIconDB.MODE_RESOURCE.equals(mode)) return "RESOURCE";
            if (RedirectIconDB.MODE_PACK.equals(mode)) return "PACK";
            if (global == null || global.type == IconSourceManager.Type.DEFAULT) return "DEFAULT";
            return global.type == IconSourceManager.Type.PACK ? "PACK" : "IMPROVED";
        }

        private static String effectivePreviewMode(Context context, RedirectIconInfo info) {
            String mode = RedirectIconDB.modeOf(info);
            return RedirectIconDB.MODE_PACK.equals(mode)
                    && !IconSourceManager.isInstalledIconPack(context, RedirectIconDB.packNameOf(info))
                    ? RedirectIconDB.MODE_AUTO : mode;
        }

        private static String iconSourceId(RedirectIconInfo info, IconSourceManager.Selection global) {
            String mode = effectivePreviewMode(currentApplicationContext(), info);
            if (RedirectIconDB.MODE_RESOURCE.equals(mode)) return String.valueOf(RedirectIconDB.resourceNameOf(info));
            if (RedirectIconDB.MODE_PACK.equals(mode)) return String.valueOf(RedirectIconDB.packNameOf(info))
                    + "#" + RedirectIconDB.packDrawableNameOf(info);
            if (RedirectIconDB.MODE_CUSTOM.equals(mode)) {
                byte[] data = info == null ? null : info.iconData;
                return "custom_" + (data == null ? 0 : data.length);
            }
            return global == null || global.packageName == null ? "" : global.packageName;
        }

        private Drawable safeDrawable(Resources resources, int resId) {
            try {
                return resources.getDrawable(resId);
            } catch (Throwable ignored) {
                return null;
            }
        }

    }

    private static final class IconSection {
        final String title;

        IconSection(String title) {
            this.title = title;
        }
    }

    private static boolean shouldShowIconEntry(ResolveInfo info) {
        if (info == null || info.activityInfo == null || info.activityInfo.packageName == null) {
            return false;
        }
        String pkg = info.activityInfo.packageName;
        return !"app.lawnchair".equals(pkg)
                && !"com.smartisanos.launcher".equals(pkg)
                && !pkg.startsWith("com.smartisanos.launcher.theme");
    }

    private static Drawable selectedIconDrawable(Context context, ResolveInfo info, CharSequence label, Resources resources) {
        return resolveManagedIcon(context, info, resources, null);
    }

    /**
     * The settings row always keeps the right-hand alternative visible.  Its
     * selection state is decided separately from the drawable preview, so
     * disabling global improved icons moves the check to the left original
     * icon instead of replacing the right-hand candidate with the plus tile.
     */
    private static Drawable previewIconDrawable(Context context, ResolveInfo info, Resources resources) {
        return effectiveIconDrawable(context, info, resources, null);
    }

    private static Drawable previewIconDrawable(Context context, ResolveInfo info, Resources resources,
                                                IconSourceManager.Selection temporary) {
        if (context == null || info == null || info.activityInfo == null || temporary == null) {
            return info == null ? null : loadApkIcon(info, context.getPackageManager());
        }
        ActivityInfo ai = info.activityInfo;
        if (temporary.type == IconSourceManager.Type.DEFAULT) {
            try {
                return loadApkIcon(info, context.getPackageManager());
            } catch (Throwable ignored) {
                return null;
            }
        }
        if (temporary.type == IconSourceManager.Type.PACK) {
            Drawable packIcon = packedIconFromPackage(context, temporary.packageName, info);
            if (packIcon != null) return packIcon;
            try {
                return loadApkIcon(info, context.getPackageManager());
            } catch (Throwable ignored) {
                return null;
            }
        }
        if (temporary.type == IconSourceManager.Type.IMPROVED) {
            com.smartisanos.home.settings.icons.IconPreviewRepository repository =
                    com.smartisanos.home.settings.icons.IconPreviewRepository.get(context);
            com.smartisanos.home.settings.icons.IconPreviewRepository.ImprovedCandidate candidate =
                    repository.resolveImprovedCandidate(ai.packageName, ai.name);
            if (candidate != null && candidate.exists) {
                Drawable loaded = repository.loadImprovedIconDrawable(candidate.sourceId);
                if (loaded != null) return loaded;
            }
            try {
                return loadApkIcon(info, context.getPackageManager());
            } catch (Throwable ignored) {
                return null;
            }
        }
        try {
            return loadApkIcon(info, context.getPackageManager());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Drawable candidateIconDrawable(Context context, ResolveInfo info, Resources resources) {
        return resolveManagedIcon(context, info, resources, null);
    }

    /** RAW artwork and chooser identity are decided together, never from file existence alone. */
    static final class ManagedIconSource {
        final Drawable drawable;
        final String choiceKey;
        final String desktopType;
        final String desktopIdentity;
        final String desktopHash;
        ManagedIconSource(Drawable drawable, String key) {
            this(drawable, key, null, null);
        }
        ManagedIconSource(Drawable drawable, String key, String type, String identity) {
            this(drawable, key, type, identity, null);
        }
        ManagedIconSource(Drawable drawable, String key, String type, String identity, String hash) {
            this.drawable = drawable;
            this.choiceKey = drawable == null ? "DEFAULT" : key;
            this.desktopType = type;
            this.desktopIdentity = identity;
            this.desktopHash = hash;
        }
    }

    private static Drawable resolveManagedIcon(Context context, ResolveInfo info, Resources resources,
                                               IconSourceManager.Selection temporaryGlobal) {
        return resolveManagedIconSource(context, info, resources, temporaryGlobal).drawable;
    }

    private static ManagedIconSource resolveManagedIconSource(Context context, ResolveInfo info, Resources resources,
                                                              IconSourceManager.Selection temporaryGlobal) {
        if (context == null || info == null || info.activityInfo == null) return new ManagedIconSource(null, "DEFAULT");
        ActivityInfo ai = info.activityInfo;
        RedirectIconInfo redirect = RedirectIconDB.getRedirectIconInfo(context, ai.packageName, ai.name);
        return resolveManagedIconSource(context, info, resources, temporaryGlobal, redirect);
    }

    private static ManagedIconSource resolveManagedIconSource(Context context, ResolveInfo info, Resources resources,
            IconSourceManager.Selection temporaryGlobal, RedirectIconInfo redirect) {
        ActivityInfo ai = info.activityInfo;
        String mode = RedirectIconDB.modeOf(redirect);
        if (RedirectIconDB.MODE_ORIGINAL.equals(mode)) return new ManagedIconSource(null, "DEFAULT");
        if (RedirectIconDB.MODE_CUSTOM.equals(mode)) {
            Bitmap bitmap = redirect == null || redirect.iconData == null ? null
                    : BitmapFactory.decodeByteArray(redirect.iconData, 0, redirect.iconData.length);
            return new ManagedIconSource(bitmap == null ? null
                    : new BitmapDrawable(context.getResources(), bitmap), "CUSTOM");
        }
        if (RedirectIconDB.MODE_RESOURCE.equals(mode)) {
            if (shouldFollowIconHub(context, ai.packageName, ai.name, temporaryGlobal)) {
                return resolveImprovedIconSource(context, info, resources);
            }
            String source = RedirectIconDB.resourceNameOf(redirect);
            if (IconHubSource.hasPendingChoice(context, ai.packageName + "/" + ai.name)
                    && !IconHubSource.isUnavailable(source)) {
                String digest = sIconHubDigests.get(source);
                Bitmap raster = IconPreviewRepository.get(context).readVerifiedIconHubRaster(digest);
                if (isUsableIconBitmap(raster)) {
                    return new ManagedIconSource(new BitmapDrawable(resources, raster), "IMPROVED:" + source);
                }
            }
            if (!IconHubSource.isUnavailable(source)) {
                Drawable d = libraryIconDrawable(context, resources, source);
                if (d != null) {
                    return new ManagedIconSource(d, "IMPROVED:" + source);
                }
            }
            // Preserve the explicit source across missing files, revocation and reconnect.
            // The normal global fallback still determines what can be shown now.
        }
        if (RedirectIconDB.MODE_PACK.equals(mode)) {
            String pack = RedirectIconDB.packNameOf(redirect);
            if (IconSourceManager.isInstalledIconPack(context, pack)) {
                String explicit = RedirectIconDB.packDrawableNameOf(redirect);
                Drawable icon = TextUtils.isEmpty(explicit)
                        ? IconPackManager.getPackedIcon(context, pack, ai.packageName, ai.name)
                        : IconPackManager.getPackedDrawable(context, pack, explicit);
                return new ManagedIconSource(icon, "PACK:" + pack
                        + (TextUtils.isEmpty(explicit) ? "" : "#" + explicit));
            }
        }
        IconSourceManager.Selection global = temporaryGlobal == null ? IconSourceManager.get(context) : temporaryGlobal;
        if (global.type == IconSourceManager.Type.PACK)
            return new ManagedIconSource(packedIconFromPackage(context, global.packageName, info), "PACK:" + global.packageName);
        if (global.type == IconSourceManager.Type.IMPROVED) return resolveImprovedIconSource(context, info, resources);
        return new ManagedIconSource(null, "DEFAULT");
    }

    private static boolean shouldFollowIconHub(Context context, String pkg, String component,
                                               IconSourceManager.Selection temporaryGlobal) {
        IconSourceManager.Selection global = temporaryGlobal == null ? IconSourceManager.get(context) : temporaryGlobal;
        if (global.type != IconSourceManager.Type.IMPROVED) return false;
        if (!sIconHubProjectionLoaded) loadStoredIconHubProjection(context);
        String target = pkg + "/" + component;
        return sIconHubMatches.containsKey(target)
                && !IconHubSource.hasPendingChoice(context, target);
    }

    private static ManagedIconSource resolveImprovedIconSource(Context context, ResolveInfo info, Resources resources) {
        ActivityInfo ai = info == null ? null : info.activityInfo;
        if (ai == null) return new ManagedIconSource(null, "DEFAULT");
        if (!sIconHubProjectionLoaded) loadStoredIconHubProjection(context);
        String target = ai.packageName + "/" + ai.name;
        Map<String, String> matches = sIconHubMatches;
        String publishedSource = matches.get(target);

        // 1. 在线图库 IconHub 返回的权威款式优先（已融合用户手选偏好与官方拟物优先计算结果）
        if (!TextUtils.isEmpty(publishedSource) && !IconHubSource.isUnavailable(publishedSource)
                && !LauncherSettingBridge.isDynamicIconPackage(ai.packageName)) {
            String digest = sIconHubDigests.get(publishedSource);
            Bitmap verified = null;
            if (!TextUtils.isEmpty(digest)) {
                String key = "hub:" + digest;
                synchronized (sSmartisanIconCache) {
                    verified = sSmartisanIconCache.get(key);
                }
                if (verified == null) {
                    verified = IconPreviewRepository.get(context).readVerifiedIconHubRaster(digest);
                    if (isUsableIconBitmap(verified)) {
                        synchronized (sSmartisanIconCache) { sSmartisanIconCache.put(key, verified); }
                    }
                }
            }
            Drawable drawable = verified == null ? null : new BitmapDrawable(resources, verified);
            if (drawable != null) {
                return new ManagedIconSource(drawable, "IMPROVED:" + publishedSource);
            }
        }

        if (matches.containsKey(target) && !LauncherSettingBridge.isDynamicIconPackage(ai.packageName)) {
            return new ManagedIconSource(null, "DEFAULT");
        }

        // 2. 本地回退（离线或 IconHub 未准备好）：官方原版拟物图标绝对优先（Official First）
        // 系统应用别名优先（如相册对应沙漠相框）
        String alias = smartisanSystemIconAlias(context, info);
        if (!TextUtils.isEmpty(alias) && !alias.startsWith("ch-") && !IconHubSource.isUnavailable(alias)) {
            Drawable raw = libraryIconDrawableNonBlocking(context, resources, alias);
            if (raw != null) return new ManagedIconSource(raw, "IMPROVED:" + alias);
        }

        // 本地内置或映射的官方拟物资源（如微信、企业微信官方双气泡）
        String local = smartisanIconNameFor(context, info);
        if (!TextUtils.isEmpty(local) && !local.startsWith("ch-") && !IconHubSource.isUnavailable(local)) {
            Drawable localDraw = maintainedResourceIcon(context, resources, local);
            if (localDraw != null) return new ManagedIconSource(localDraw, "IMPROVED:" + local);
        }

        // 同名包名的官方拟物图标（如 com.tencent.wework 官方双气泡）
        if (!ai.packageName.startsWith("ch-") && !IconHubSource.isUnavailable(ai.packageName)) {
            Drawable pkgDraw = libraryIconDrawableNonBlocking(context, resources, ai.packageName);
            if (pkgDraw != null) return new ManagedIconSource(pkgDraw, "IMPROVED:" + ai.packageName);
        }

        // 官方候选图标（非 ch- 社区图标）
        IconPreviewRepository.ImprovedCandidate candidate = IconPreviewRepository.get(context)
                .resolveImprovedCandidate(ai.packageName, ai.name);
        if (candidate.exists && !TextUtils.isEmpty(candidate.sourceId)
                && !candidate.sourceId.startsWith("ch-") && !IconHubSource.isUnavailable(candidate.sourceId)) {
            Drawable candDraw = libraryIconDrawableNonBlocking(context, resources, candidate.sourceId);
            if (candDraw != null) return new ManagedIconSource(candDraw, "IMPROVED:" + candidate.sourceId);
        }

        // 社区候选图标
        if (candidate.exists && !TextUtils.isEmpty(candidate.sourceId) && !IconHubSource.isUnavailable(candidate.sourceId)) {
            Drawable candDraw = libraryIconDrawableNonBlocking(context, resources, candidate.sourceId);
            if (candDraw != null) return new ManagedIconSource(candDraw, "IMPROVED:" + candidate.sourceId);
        }

        if (!TextUtils.isEmpty(alias) && !IconHubSource.isUnavailable(alias)) {
            Drawable raw = libraryIconDrawableNonBlocking(context, resources, alias);
            if (raw != null) return new ManagedIconSource(raw, "IMPROVED:" + alias);
        }

        return new ManagedIconSource(null, "DEFAULT");
    }

    static Drawable effectiveIconDrawable(Context context, ResolveInfo info, Resources resources,
                                                  IconSourceManager.Selection temporaryGlobal) {
        Drawable managed = resolveManagedIcon(context, info, resources, temporaryGlobal);
        if (managed != null) return managed;
        try {
            return info == null ? null : loadApkIcon(info, context.getPackageManager());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean hasManualIconOverride(Context context, ActivityInfo activityInfo) {
        if (context == null || activityInfo == null) return false;
        RedirectIconInfo info = RedirectIconDB.getRedirectIconMetadata(context,
                activityInfo.packageName, activityInfo.name);
        String mode = RedirectIconDB.modeOf(info);
        return RedirectIconDB.MODE_CUSTOM.equals(mode) || RedirectIconDB.MODE_RESOURCE.equals(mode)
                || RedirectIconDB.MODE_PACK.equals(mode) || RedirectIconDB.MODE_ORIGINAL.equals(mode);
    }

    private static Drawable packedIconFromPackage(Context context, String pack, ResolveInfo info) {
        ActivityInfo ai = info == null ? null : info.activityInfo;
        if (ai == null) return null;
        return com.smartisanos.home.settings.icons.IconPackManager
                .getPackedIconNonBlocking(context, pack, ai.packageName, ai.name);
    }

    public static Drawable currentLauncherIconDrawable(Context context, String packageName) {
        if (context == null || TextUtils.isEmpty(packageName)) {
            return null;
        }
        try {
            Drawable cachedImproved = smartisanNetworkIconDrawable(context, packageName);
            if (cachedImproved != null) {
                return normalizeLauncherIcon(cachedImproved);
            }
            PackageManager pm = context.getPackageManager();
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.setPackage(packageName);
            java.util.List<ResolveInfo> activities = pm.queryIntentActivities(intent, 0);
            if (activities == null || activities.isEmpty()) {
                return null;
            }
            ResolveInfo best = activities.get(0);
            for (ResolveInfo item : activities) {
                if (item != null && item.activityInfo != null
                        && item.activityInfo.enabled && item.activityInfo.exported) {
                    best = item;
                    break;
                }
            }
            return normalizeLauncherIcon(candidateIconDrawable(context, best, context.getResources()));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Drawable singleAppChoiceDrawable(Context context, ResolveInfo info, Resources resources) {
        if (context == null || info == null || info.activityInfo == null) {
            return null;
        }
        ActivityInfo ai = info.activityInfo;
        RedirectIconInfo redirect = RedirectIconDB.getRedirectIconInfo(context, ai.packageName, ai.name);
        String mode = RedirectIconDB.modeOf(redirect);
        if (RedirectIconDB.MODE_CUSTOM.equals(mode) && redirect != null && redirect.iconData != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(redirect.iconData, 0, redirect.iconData.length);
            if (bitmap != null) {
                return new android.graphics.drawable.BitmapDrawable(context.getResources(), bitmap);
            }
        }
        if (RedirectIconDB.MODE_RESOURCE.equals(mode)
                && !shouldFollowIconHub(context, ai.packageName, ai.name, null)) {
            Drawable custom = libraryIconDrawable(context, resources, RedirectIconDB.resourceNameOf(redirect));
            if (custom != null) {
                return custom;
            }
        }
        return selectedIconDrawable(context, info, null, resources);
    }

    private static Drawable smartisanIconDrawable(Context context, ResolveInfo info, Resources resources) {
        ActivityInfo activityInfo = info == null ? null : info.activityInfo;
        String packageName = activityInfo == null ? null : activityInfo.packageName;
        String systemAlias = smartisanSystemIconAlias(context, info);
        if (systemAlias != null) {
            Drawable onlineSystemIcon = smartisanNetworkIconDrawable(context, systemAlias);
            if (onlineSystemIcon != null) {
                return onlineSystemIcon;
            }
        }
        Drawable local = maintainedResourceIcon(context, resources, smartisanIconNameFor(context, info));
        if (local != null) {
            return local;
        }
        return smartisanNetworkIconDrawable(context, info);
    }

    /** Same resolution order as the normal icon path, but never schedules HTTP work. */
    private static Drawable smartisanIconDrawableCachedOnly(Context context, ResolveInfo info,
                                                            Resources resources) {
        return resolveImprovedIconSource(context, info, resources).drawable;
    }

    private static Drawable libraryIconDrawable(Context context, Resources resources, String name) {
        if (name == null || name.length() == 0) {
            return null;
        }
        if (IconHubSource.isUnavailable(name) || "".equals(sIconHubDigests.get(name))) return null;
        Drawable local = maintainedResourceIcon(context, resources, name);
        if (local != null) {
            return local;
        }
        return smartisanNetworkIconDrawable(context, name);
    }

    private static Drawable libraryIconDrawableNonBlocking(Context context, Resources resources, String name) {
        if (name == null || name.length() == 0) {
            return null;
        }
        if (IconHubSource.isUnavailable(name) || "".equals(sIconHubDigests.get(name))) return null;
        Drawable local = maintainedResourceIcon(context, resources, name);
        if (local != null) {
            return local;
        }
        Bitmap cached = null;
        synchronized (sSmartisanIconCache) {
            cached = sSmartisanIconCache.get(name);
        }
        if (isUsableIconBitmap(cached)) {
            return new android.graphics.drawable.BitmapDrawable(context.getResources(), cached);
        }
        if (cached != null) {
            synchronized (sSmartisanIconCache) {
                sSmartisanIconCache.remove(name);
            }
            Log.w(LOG_TAG, "ICON_EMPTY_RESULT_REJECTED memory key=" + name);
        }
        // The choice grid is built from libraryIconStored(), which also sees
        // the persistent cache. Reload that local PNG here after a process
        // restart so a valid disk entry cannot become an empty grid cell just
        // because the in-memory bitmap map has not been warmed yet.
        Bitmap diskCached = readCachedSmartisanIcon(context, name);
        if (diskCached != null) {
            synchronized (sSmartisanIconCache) {
                sSmartisanIconCache.put(name, diskCached);
            }
            return new android.graphics.drawable.BitmapDrawable(context.getResources(), diskCached);
        }
        return null;
    }

    private static boolean libraryIconAvailable(Context context, Resources resources, String name) {
        if (name == null || name.length() == 0) {
            return false;
        }
        if (maintainedResourceIcon(context, resources, name) != null) {
            return true;
        }
        return readCachedSmartisanIcon(context, name) != null;
    }

    private static boolean libraryIconStored(Context context, Resources resources, String name) {
        if (IconHubSource.isUnavailable(name)) return false;
        if (name == null || name.length() == 0) {
            return false;
        }
        if (maintainedResourceIcon(context, resources, name) != null) {
            return true;
        }
        synchronized (sSmartisanIconCache) {
            if (sSmartisanIconCache.get(name) != null) return true;
        }
        File file = smartisanIconCacheFile(context, name);
        return file != null && file.exists() && file.length() > 0;
    }

    /**
     * Map vendor-specific system packages to one canonical Smartisan icon.
     * The alias is deliberately restricted to system/updated-system apps so a
     * third-party app named "Camera" or "Music" is never replaced by accident.
     * Calendar and clock stay on the existing dynamic-icon implementation.
     */
    private static String smartisanSystemIconAlias(Context context, ResolveInfo info) {
        ActivityInfo ai = info == null ? null : info.activityInfo;
        if (ai == null) {
            return null;
        }
        CharSequence label = null;
        try {
            label = context == null ? null : info.loadLabel(context.getPackageManager());
        } catch (Throwable ignored) {
        }
        return com.smartisanos.home.settings.icons.IconManager.resolveSmartisanSystemIconName(
                ai.packageName, ai.name, label, isSystemApp(ai));
    }

    private static String smartisanIconNameFor(Context context, ResolveInfo info) {
        ActivityInfo ai = info == null ? null : info.activityInfo;
        if (ai == null) {
            return null;
        }
        CharSequence label = null;
        try {
            label = context == null ? null : info.loadLabel(context.getPackageManager());
        } catch (Throwable ignored) {
        }
        return com.smartisanos.home.settings.icons.IconManager.resolveSmartisanSystemIconName(
                ai.packageName, ai.name, label, isSystemApp(ai));
    }

    private static boolean isSmartisanPackage(String pkg) {
        return pkg != null && pkg.startsWith("com.smartisanos.");
    }

    private static boolean isSystemApp(ActivityInfo ai) {
        try {
            ApplicationInfo app = ai == null ? null : ai.applicationInfo;
            return app != null && (app.flags & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void tagThemeDetailControl(View view, ThemeEntry entry) {
        if (view != null && entry != null) {
            view.setTag(entry.pkg);
        }
    }

    private static boolean isThemeDetailControlCurrent(View view, ThemeEntry entry) {
        if (view == null || entry == null) {
            return true;
        }
        Object tag = view.getTag();
        return tag == null || entry.pkg.equals(tag);
    }

    public static String candidateIdToDrawableName(String candidateId) {
        if (TextUtils.isEmpty(candidateId)) return "";
        return candidateId.replace('.', '_').replace('-', '_');
    }

    private static Drawable maintainedResourceIcon(Context context, Resources resources, String name) {
        if (TextUtils.isEmpty(name)) return null;
        String resourceName = candidateIdToDrawableName(name);
        Drawable icon = IconBitmapDecoder.loadResourceDrawablePreservingPixels(resources, drawable(resources, resourceName));
        if (icon != null) {
            return icon;
        }
        icon = IconBitmapDecoder.loadResourceDrawablePreservingPixels(resources, drawable(resources, name));
        if (icon != null || context == null) {
            return icon;
        }
        try {
            Resources appResources = context.getResources();
            icon = IconBitmapDecoder.loadResourceDrawablePreservingPixels(appResources,
                    IconPreviewRepository.drawableResourceId(appResources, resourceName, context.getPackageName()));
            if (icon != null) {
                return icon;
            }
            return IconBitmapDecoder.loadResourceDrawablePreservingPixels(appResources, IconPreviewRepository.drawableResourceId(appResources,
                    name, context.getPackageName()));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Drawable smartisanNetworkIconDrawable(Context context, ResolveInfo info) {
        ActivityInfo ai = info == null ? null : info.activityInfo;
        if (context == null || ai == null || ai.packageName == null || ai.packageName.length() == 0) {
            return null;
        }
        return smartisanNetworkIconDrawable(context, ai.packageName);
    }

    private static Drawable smartisanNetworkIconDrawable(Context context, String packageName) {
        if (context == null || packageName == null || packageName.length() == 0) {
            return null;
        }
        Bitmap bitmap = smartisanNetworkIconBitmap(context, packageName);
        return bitmap == null ? null : new android.graphics.drawable.BitmapDrawable(context.getResources(), bitmap);
    }

    private static Bitmap smartisanNetworkIconBitmap(Context context, String packageName) {
        return smartisanNetworkIconBitmap(context, packageName, false);
    }

    private static Bitmap smartisanNetworkIconBitmap(Context context, String packageName, boolean allowNetwork) {
        if (IconHubSource.isUnavailable(packageName)) return null;
        if (!IconHubSource.isValidSourceId(packageName)) {
            return null;
        }
        synchronized (sSmartisanIconCache) {
            Bitmap memoryCached = sSmartisanIconCache.get(packageName);
            if (isUsableIconBitmap(memoryCached)) return memoryCached;
            if (memoryCached != null) {
                sSmartisanIconCache.remove(packageName);
                Log.w(LOG_TAG, "ICON_CACHE_WRITE_REJECTED memory recycled_or_transparent key=" + packageName);
            }
        }
        Bitmap cached = readCachedSmartisanIcon(context, packageName);
        if (cached != null) {
            synchronized (sSmartisanIconCache) {
                sSmartisanIconCache.put(packageName, cached);
            }
            return cached;
        }
        if (!allowNetwork) {
            scheduleSmartisanIconFetch(context, packageName);
            return null;
        }
        Drawable result = IconPreviewRepository.get(context).loadImprovedIconDrawable(packageName);
        return result instanceof BitmapDrawable ? ((BitmapDrawable) result).getBitmap() : null;
    }

    private static void scheduleSmartisanIconFetch(final Context context, final String packageName) {
        if (context == null || packageName == null) {
            return;
        }
        synchronized (sSmartisanIconFetchPending) {
            if (sSmartisanIconFetchPending.containsKey(packageName)) {
                return;
            }
            sSmartisanIconFetchPending.put(packageName, Boolean.TRUE);
        }
        final Context appContext = context.getApplicationContext() == null ? context : context.getApplicationContext();
        SMARTISAN_ICON_FETCH_EXECUTOR.execute(new Runnable() {
            public void run() {
                try {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                    Bitmap downloaded = smartisanNetworkIconBitmap(appContext, packageName, true);
                    if (downloaded != null && isImprovedIconEnabled(appContext)) {
                        java.util.Set<String> changedPackages =
                                promoteDownloadedImprovedIcon(appContext, packageName);
                        if (!changedPackages.isEmpty()) {
                            scheduleSmartisanIconRefresh(appContext, changedPackages);
                        }
                    }
                } finally {
                    synchronized (sSmartisanIconFetchPending) {
                        sSmartisanIconFetchPending.remove(packageName);
                    }
                }
            }
        });
    }

    private static java.util.Set<String> promoteDownloadedImprovedIcon(Context context, String packageName) {
        java.util.LinkedHashSet<String> changedPackages = new java.util.LinkedHashSet<String>();
        if (context == null || TextUtils.isEmpty(packageName)) {
            return changedPackages;
        }
        if (!isImprovedIconEnabled(context)) {
            return changedPackages;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> matches = context.getPackageManager().queryIntentActivities(intent, 0);
            for (int i = 0; matches != null && i < matches.size(); i++) {
                ResolveInfo match = matches.get(i);
                ActivityInfo ai = match == null ? null : match.activityInfo;
                if (ai == null) continue;
                // Downloads may be keyed by a canonical Smartisan system-icon alias
                // (for example, the vendor's file manager or compass). That key is
                // not an installed Android package, so setPackage(key) would find no
                // row to promote. Resolve the alias back to its real launcher
                // activity, then keep the downstream update_icon dispatch scoped to
                // that real package only.
                String alias = smartisanSystemIconAlias(context, match);
                com.smartisanos.home.settings.icons.IconPreviewRepository.ImprovedCandidate candidate =
                        com.smartisanos.home.settings.icons.IconPreviewRepository.get(context)
                        .resolveImprovedCandidate(ai.packageName, ai.name);
                if (!packageName.equals(ai.packageName)
                        && !packageName.equals(alias)
                        && !packageName.equals(candidate.sourceId)) {
                    continue;
                }
                RedirectIconInfo stored = RedirectIconDB.getRedirectIconInfo(context, ai.packageName, ai.name);
                String mode = RedirectIconDB.modeOf(stored);
                if (stored == null || RedirectIconDB.MODE_AUTO.equals(mode)) {
                    if (!isAutoIconSelection(stored)) {
                        RedirectIconDB.updateAutoIcon(context, ai.packageName, ai.name);
                    }
                    // AUTO may already be persisted; newly available artwork still changes its effective source.
                    changedPackages.add(ai.packageName);
                }
            }
            Log.i(LOG_TAG, "ONLINE_ICON_AUTO_PROMOTION key=" + packageName
                    + " changedPackageCount=" + changedPackages.size()
                    + " packages=" + changedPackages);
        } catch (Throwable ignored) {
        }
        return changedPackages;
    }

    private static Bitmap readCachedSmartisanIcon(Context context, String packageName) {
        if (IconHubSource.isUnavailable(packageName)) return null;
        try {
            File file = smartisanIconCacheFile(context, packageName);
            if (file == null || !file.exists()) {
                return null;
            }
            Bitmap bitmap = IconBitmapDecoder.decodeFileNearTarget(file, 256);
            if (!isUsableIconBitmap(bitmap)) {
                file.delete();
                Log.w(LOG_TAG, "ICON_EMPTY_RESULT_REJECTED disk key=" + packageName);
                return null;
            }
            return bitmap;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Removes only the uninstalled package's optional improved-icon cache. */
    public static void clearCachedImprovedIcon(Context context, String packageName) {
        if (context == null || TextUtils.isEmpty(packageName)) {
            return;
        }
        synchronized (sSmartisanIconCache) {
            sSmartisanIconCache.remove(packageName);
        }
        try {
            File file = smartisanIconCacheFile(context, packageName);
            if (file != null && file.isFile()) {
                file.delete();
            }
            context.getSharedPreferences(SMARTISAN_ICON_CACHE_PREFS, Context.MODE_PRIVATE).edit()
                    .remove("miss." + packageName).apply();
        } catch (Throwable ignored) {
        }
    }

    private static void writeCachedSmartisanIcon(Context context, String packageName, Bitmap bitmap) {
        if (!isUsableIconBitmap(bitmap)) {
            Log.w(LOG_TAG, "ICON_CACHE_WRITE_REJECTED disk invalid key=" + packageName);
            return;
        }
        FileOutputStream out = null;
        File temp = null;
        try {
            File file = smartisanIconCacheFile(context, packageName);
            if (file == null) {
                return;
            }
            File dir = file.getParentFile();
            if (dir != null && !dir.exists()) {
                dir.mkdirs();
            }
            temp = new File(file.getParentFile(), file.getName() + ".tmp");
            out = new FileOutputStream(temp);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
            out.close();
            out = null;
            if (!temp.renameTo(file)) {
                temp.delete();
                Log.w(LOG_TAG, "ICON_CACHE_WRITE_REJECTED atomic_rename key=" + packageName);
                return;
            }
            context.getSharedPreferences(SMARTISAN_ICON_CACHE_PREFS, Context.MODE_PRIVATE).edit()
                    .remove("miss." + packageName).apply();
        } catch (Throwable ignored) {
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable ignored) {
                }
            }
            if (temp != null && temp.exists()) {
                temp.delete();
            }
        }
    }

    /**
     * Resolves the source that is effective now, rather than asking whether a
     * candidate exists on disk.  Smali uses this as the single split between
     * the original APK path and the managed replacement path.
     */
    public static boolean hasEffectiveManagedIcon(Object itemInfo) {
        if (itemInfo == null) return false;
        try {
            // QuickLaunchItem owns a provider-supplied final bitmap.  It may share
            // WeChat/Alipay's package name, but it is not an application Cell and
            // must never be converted to the selected global app-icon source.
            java.lang.reflect.Field itemTypeField = itemInfo.getClass().getField("itemType");
            Object itemType = itemTypeField.get(itemInfo);
            if (itemType instanceof Number && ((Number) itemType).byteValue() == 1) {
                android.util.Log.i("LauncherIconRaster",
                        "EFFECTIVE_ICON_SOURCE shortcut sourceType=ORIGINAL_SHORTCUT_BITMAP");
                return false;
            }
            java.lang.reflect.Field packageField = itemInfo.getClass().getField("packageName");
            java.lang.reflect.Field componentField = itemInfo.getClass().getField("componentName");
            String packageName = String.valueOf(packageField.get(itemInfo));
            String componentName = String.valueOf(componentField.get(itemInfo));
            Context context = currentApplicationContext();
            if (context == null || TextUtils.isEmpty(packageName)) return false;
            ResolveInfo info = resolveLauncherActivity(context.getPackageManager(), packageName, componentName);
            boolean managed = info != null && iconOverrideDrawable(info, context.getPackageManager()) != null;
            android.util.Log.i("LauncherIconRaster", "EFFECTIVE_ICON_SOURCE packageName=" + packageName
                    + " componentName=" + componentName + " sourceType="
                    + (managed ? "MANAGED_OVERRIDE" : "DEFAULT_APK"));
            return managed;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isUsableIconBitmap(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled() || bitmap.getWidth() <= 0 || bitmap.getHeight() <= 0) {
            return false;
        }
        try {
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            int[] row = new int[width];
            for (int y = 0; y < height; y++) {
                bitmap.getPixels(row, 0, width, 0, y, width, 1);
                for (int x = 0; x < width; x++) {
                    if ((row[x] >>> 24) != 0) return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void scheduleSmartisanIconRefresh(Context context,
                                                      java.util.Collection<String> packages) {
        if (context == null || packages == null || packages.isEmpty()) {
            return;
        }
        if (com.smartisanos.launcher.backup.RestoreIconSourceReconciler.queueIfPending(context, packages)) {
            return;
        }
        synchronized (MaintainedLauncherSettingsHost.class) {
            sSmartisanIconRefreshPackages.addAll(packages);
            if (sSmartisanIconRefreshScheduled) {
                return;
            }
            sSmartisanIconRefreshScheduled = true;
        }
        final Context app = context.getApplicationContext() == null
                ? context : context.getApplicationContext();
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            public void run() {
                java.util.ArrayList<String> changedPackages;
                synchronized (MaintainedLauncherSettingsHost.class) {
                    sSmartisanIconRefreshScheduled = false;
                    changedPackages = new java.util.ArrayList<String>(sSmartisanIconRefreshPackages);
                    sSmartisanIconRefreshPackages.clear();
                }
                applyIconChanges(app, changedPackages);
                invalidateActiveIconAdapter();
            }
        });
    }

    private static boolean shouldSkipSmartisanIconFetch(Context context, String packageName) {
        try {
            long lastMiss = context.getSharedPreferences(SMARTISAN_ICON_CACHE_PREFS, Context.MODE_PRIVATE)
                    .getLong("miss." + packageName, 0L);
            return lastMiss > 0L && System.currentTimeMillis() - lastMiss < SMARTISAN_ICON_MISS_RETRY_MS;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static File smartisanIconCacheFile(Context context, String packageName) {
        if (context == null || packageName == null) {
            return null;
        }
        if (IconHubSource.isValidSourceId(packageName)) {
            File imported = new File(new File(context.getFilesDir(), SMARTISAN_ICON_CACHE_DIR),
                    packageName + ".png");
            if (imported.isFile()) return imported;
        }
        File persistent = new File(new File(context.getFilesDir(), SMARTISAN_ICON_CACHE_DIR),
                Integer.toHexString(packageName.hashCode()) + ".png");
        // Preserve icons downloaded by earlier builds that used cacheDir.
        if (!persistent.exists()) {
            File legacy = new File(new File(context.getCacheDir(), SMARTISAN_ICON_CACHE_DIR),
                    persistent.getName());
            if (legacy.exists()) {
                File parent = persistent.getParentFile();
                if (parent != null) parent.mkdirs();
                legacy.renameTo(persistent);
            }
        }
        return persistent;
    }

    private static byte[] readAllBytes(InputStream in, int maxBytes) throws java.io.IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int read;
        while ((read = in.read(buffer)) != -1) {
            total += read;
            if (total > maxBytes) {
                throw new java.io.IOException("icon too large");
            }
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    private static boolean isBrowserApp(ResolveInfo info) {
        ActivityInfo ai = info == null ? null : info.activityInfo;
        if (ai == null) {
            return false;
        }
        String pkg = ai.packageName == null ? "" : ai.packageName;
        String cls = ai.name == null ? "" : ai.name;
        String key = (pkg + " " + cls).toLowerCase();
        return "com.android.browser".equals(pkg)
                || "com.smartisanos.browser".equals(pkg)
                || key.contains("browser")
                || key.contains("chrome");
    }

    private static Drawable packedIcon(Context context, ResolveInfo info) {
        try {
            ActivityInfo ai = info == null ? null : info.activityInfo;
            if (ai == null || ai.packageName == null) {
                return null;
            }
            return com.smartisanos.home.settings.icons.IconPackManager
                    .getPackedIconNonBlocking(context, ai.packageName, ai.name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String iconSourceText(Context context, ResolveInfo info, CharSequence label, Resources resources) {
        ActivityInfo ai = info == null ? null : info.activityInfo;
        RedirectIconInfo redirect = ai == null ? null : RedirectIconDB.getRedirectIconInfo(context, ai.packageName, ai.name);
        String mode = RedirectIconDB.modeOf(redirect);
        if (RedirectIconDB.MODE_CUSTOM.equals(mode)) {
            return "相册自定义图标";
        }
        if (RedirectIconDB.MODE_RESOURCE.equals(mode)) {
            return "自定义图标";
        }
        if (packedIcon(context, info) != null) {
            return "图标包图标";
        }
        if (isImprovedIconEnabled(context) && smartisanIconDrawable(context, info, resources) != null) {
            return "改进版图标";
        }
        return "系统原图，可自定义";
    }

    static Drawable safeDrawable(Resources resources, int resId) {
        if (resources == null || resId == 0) {
            return null;
        }
        try {
            return resources.getDrawable(resId);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String iconKey(ResolveInfo info) {
        ActivityInfo ai = info == null ? null : info.activityInfo;
        if (ai == null) {
            return "";
        }
        return String.valueOf(ai.packageName) + ";" + String.valueOf(ai.name);
    }

    private static String[] splitIconKey(String key) {
        String[] parts = key == null ? new String[0] : key.split(";", 2);
        if (parts.length == 2) {
            return parts;
        }
        return new String[]{"", ""};
    }

    static View byId(View root, Resources resources, String idName) {
        int id = resources.getIdentifier(idName, "id", SETTINGS_PKG);
        return id == 0 ? null : root.findViewById(id);
    }

    static final class SearchPageBackendController
            implements com.smartisanos.launcher.quicksearch.SearchIndexRepository.SnapshotListener {
        private final Activity activity;
        private final Context appContext;
        private final View root;
        private final EditText query;
        private final LinearLayout commonApps;
        private final LinearLayout chipBox;
        private final ArrayList<SearchEntry> all;
        private final ArrayList<SearchEntry> visible;
        private final SearchAdapter adapter;
        private final int commonItemWidth;
        private final long searchSession;
        private final ArrayList<com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest>
                iconRequests;
        private final boolean[] pageActive;
        private final Runnable imeRequest;
        private final com.smartisanos.launcher.quicksearch.SearchIndexRepository repository;
        private long boundGeneration;
        private boolean fallbackStarted;

        SearchPageBackendController(Activity activity, Context appContext, View root,
                EditText query, LinearLayout commonApps, LinearLayout chipBox,
                ArrayList<SearchEntry> all, ArrayList<SearchEntry> visible,
                SearchAdapter adapter, int commonItemWidth, long searchSession,
                ArrayList<com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest>
                iconRequests, boolean[] pageActive, Runnable imeRequest) {
            this.activity = activity;
            this.appContext = appContext;
            this.root = root;
            this.query = query;
            this.commonApps = commonApps;
            this.chipBox = chipBox;
            this.all = all;
            this.visible = visible;
            this.adapter = adapter;
            this.commonItemWidth = commonItemWidth;
            this.searchSession = searchSession;
            this.iconRequests = iconRequests;
            this.pageActive = pageActive;
            this.imeRequest = imeRequest;
            this.repository = com.smartisanos.launcher.quicksearch.SearchIndexRepository
                    .get(appContext);
        }

        void start() {
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                public void onViewAttachedToWindow(View view) {
                }

                public void onViewDetachedFromWindow(View view) {
                    pageActive[0] = false;
                    query.removeCallbacks(imeRequest);
                    repository.removeSnapshotListener(SearchPageBackendController.this);
                    adapter.cancelIconRequests();
                    for (com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest request
                            : iconRequests) {
                        if (request != null) request.cancel();
                    }
                    iconRequests.clear();
                }
            });
            com.smartisanos.launcher.quicksearch.SearchSnapshot snapshot =
                    repository.getCurrentSnapshot();
            qsShow(searchSession, "QS_SHOW_SNAPSHOT_READ", "state=" + repository.getState()
                    + " generation=" + snapshot.generation
                    + " entries=" + snapshot.entries.size());
            if (snapshot.generation > 0L && !snapshot.entries.isEmpty()) {
                bindSnapshot(snapshot);
            } else if (repository.getState()
                    == com.smartisanos.launcher.quicksearch.SearchIndexRepository.State.FAILED
                    || (repository.getState()
                    == com.smartisanos.launcher.quicksearch.SearchIndexRepository.State.READY
                    && snapshot.generation > 0L && snapshot.entries.isEmpty())) {
                startFallback("repository_" + repository.getState());
            } else {
                qsShow(searchSession, "QS_SEARCH_BACKEND_PATH", "mode=SNAPSHOT state=WAITING");
                qsShow(searchSession, "QS_SHOW_COMPLETE", "mode=shell_waiting");
                repository.scheduleWarmup("search_early");
            }
            repository.addSnapshotListener(this);
        }

        public void onSnapshotPublished(final com.smartisanos.launcher.quicksearch.SearchSnapshot snapshot) {
            activity.runOnUiThread(new Runnable() {
                public void run() {
                    if (!isActive() || snapshot == null || snapshot.generation <= boundGeneration) {
                        return;
                    }
                    bindSnapshot(snapshot);
                }
            });
        }

        private boolean isActive() {
            return pageActive[0] && !activity.isFinishing()
                    && (Build.VERSION.SDK_INT < 17 || !activity.isDestroyed());
        }

        private void bindSnapshot(
                com.smartisanos.launcher.quicksearch.SearchSnapshot snapshot) {
            if (!isActive() || snapshot == null || snapshot.generation <= boundGeneration) return;
            long begin = android.os.SystemClock.elapsedRealtime();
            ArrayList<String> history = readSearchHistory(appContext);
            ArrayList<SearchEntry> mapped = new ArrayList<SearchEntry>(snapshot.entries.size());
            HashMap<String, Boolean> identities = new HashMap<String, Boolean>();
            int duplicates = 0;
            int decoded = 0;
            int encoded = 0;
            int misses = 0;
            for (com.smartisanos.launcher.quicksearch.SearchEntry source : snapshot.entries) {
                if (source == null || TextUtils.isEmpty(source.packageName)
                        || TextUtils.isEmpty(source.className)) continue;
                if (identities.put(source.entryKey, Boolean.TRUE) != null) {
                    duplicates++;
                    continue;
                }
                Bitmap bitmap = com.smartisanos.launcher.quicksearch.SearchIconBackend
                        .getDecoded(source);
                Drawable icon = bitmap == null ? null
                        : new BitmapDrawable(activity.getResources(), bitmap);
                if (bitmap != null) decoded++;
                else if (com.smartisanos.launcher.quicksearch.SearchIconBackend
                        .getEncoded(source) != null) encoded++;
                else misses++;
                UserHandle profile = source.userId > 0
                        ? userHandleForSerial(appContext, source.profileSerial) : null;
                if (profile == null && source.userId > 0) {
                    profile = userHandleForIdentifier(source.userId);
                }
                SearchEntry entry = SearchEntry.snapshot(source, icon, profile);
                entry.historyRank = history.indexOf(entry.key);
                entry.usageForegroundTime =
                        com.smartisanos.launcher.quicksearch.SearchIconBackend
                        .getUsageForegroundTime(source.packageName);
                mapped.add(entry);
            }
            boundGeneration = snapshot.generation;
            all.clear();
            all.addAll(mapped);
            qsShow(searchSession, "QS_SEARCH_BACKEND_PATH", "mode=SNAPSHOT");
            qsShow(searchSession, "QS_SHOW_FIRST_BIND", "generation=" + boundGeneration
                    + " entries=" + mapped.size() + " duplicates=" + duplicates);
            if (!mapped.isEmpty()) {
                qsShow(searchSession, "QS_SHOW_FIRST_NAME", "label=" + mapped.get(0).label);
            }
            if (isSearchCommonAppsEnabled(activity)) {
                SearchPage.addSearchCommonApps(activity, commonApps, all, commonItemWidth, searchSession,
                        iconRequests, pageActive);
            }
            chipBox.removeAllViews();
            SearchPage.addSearchHistoryChips(activity, chipBox, all);
            CharSequence current = query.getText();
            filterSearchEntries(current == null ? "" : current.toString(), all, visible, adapter);
            qsShow(searchSession, "QS_SHOW_ICON_CACHE", "scope=snapshot visibleRequested=0"
                    + " decodedHits=" + decoded + " encodedHits=" + encoded
                    + " asyncRequests=0 misses=" + misses);
            qsShow(searchSession, "QS_SHOW_COMPLETE", "mode=snapshot elapsedMs="
                    + (android.os.SystemClock.elapsedRealtime() - begin));
            enrichUsageAndShortcuts(boundGeneration, history, mapped);
        }

        private void enrichUsageAndShortcuts(final long generation,
                final ArrayList<String> history,
                final ArrayList<SearchEntry> snapshotEntries) {
            new Thread(new Runnable() {
                public void run() {
                    for (SearchEntry entry : snapshotEntries) {
                        entry.prepareSearchTokens();
                    }
                    final ArrayList<SearchEntry> shortcuts = new ArrayList<SearchEntry>();
                    loadPinnedShortcutSearchEntries(appContext, appContext.getPackageManager(),
                            history, shortcuts);
                    publishQuickSearchTokenReady();
                    activity.runOnUiThread(new Runnable() {
                        public void run() {
                            if (!isActive() || generation != boundGeneration) return;
                            HashMap<String, Boolean> seen = new HashMap<String, Boolean>();
                            for (SearchEntry entry : all) {
                                seen.put(entry.key, Boolean.TRUE);
                            }
                            for (SearchEntry shortcut : shortcuts) {
                                if (!seen.containsKey(shortcut.key)) all.add(shortcut);
                            }
                            sortMaintainedSearchEntries(all);
                            if (isSearchCommonAppsEnabled(activity)) {
                                SearchPage.addSearchCommonApps(activity, commonApps, all, commonItemWidth,
                                        searchSession, iconRequests, pageActive);
                            }
                            chipBox.removeAllViews();
                            SearchPage.addSearchHistoryChips(activity, chipBox, all);
                            CharSequence current = query.getText();
                            filterSearchEntries(current == null ? "" : current.toString(), all,
                                    visible, adapter);
                        }
                    });
                }
            }, "launcher-search-shortcuts").start();
        }

        private void startFallback(final String reason) {
            if (fallbackStarted) return;
            fallbackStarted = true;
            qsShow(searchSession, "QS_SEARCH_BACKEND_PATH", "mode=FALLBACK");
            qsShow(searchSession, "QS_SEARCH_FALLBACK", "reason=" + reason);
            new Thread(new Runnable() {
                public void run() {
                    final ArrayList<SearchEntry> loaded = new ArrayList<SearchEntry>();
                    qsPerf(searchSession, "QS_LOAD_ENTRIES_BEGIN");
                    loadSearchEntries(appContext, loaded, searchSession);
                    activity.runOnUiThread(new Runnable() {
                        public void run() {
                            if (!isActive()) return;
                            all.clear();
                            all.addAll(loaded);
                            if (isSearchCommonAppsEnabled(activity)) {
                                SearchPage.addSearchCommonApps(activity, commonApps, all, commonItemWidth,
                                        searchSession, iconRequests, pageActive);
                            }
                            chipBox.removeAllViews();
                            SearchPage.addSearchHistoryChips(activity, chipBox, all);
                            CharSequence current = query.getText();
                            filterSearchEntries(current == null ? "" : current.toString(), all,
                                    visible, adapter);
                        }
                    });
                }
            }, "launcher-search-fallback").start();
        }
    }

    private static void sortMaintainedSearchEntries(ArrayList<SearchEntry> entries) {
        Collections.sort(entries, new Comparator<SearchEntry>() {
            public int compare(SearchEntry a, SearchEntry b) {
                if (a.historyRank != b.historyRank) {
                    if (a.historyRank < 0) return 1;
                    if (b.historyRank < 0) return -1;
                    return a.historyRank - b.historyRank;
                }
                int label = a.label.compareToIgnoreCase(b.label);
                return label != 0 ? label : a.userId - b.userId;
            }
        });
    }

    static final class SearchEntry {
        final String label;
        final String labelLower;
        final String packageName;
        final String className;
        final String shortcutId;
        final int userId;
        final UserHandle profileUser;
        final long profileSerial;
        final String key;
        final SharedSearchMatchModel matchModel;
        Drawable icon;
        final com.smartisanos.launcher.quicksearch.SearchEntry backendEntry;
        int historyRank = -1;
        long usageForegroundTime;
        int lastScore;

        SearchEntry(String label, String packageName, String className, int userId, Drawable icon) {
            this(label, packageName, className, userId, icon, null, -1L);
        }

        SearchEntry(String label, String packageName, String className, int userId, Drawable icon,
                    UserHandle profileUser, long profileSerial) {
            this(label, packageName, className, null, userId, icon, profileUser, profileSerial);
        }

        private SearchEntry(String label, String packageName, String className, String shortcutId,
                            int userId, Drawable icon, UserHandle profileUser, long profileSerial) {
            this(label, packageName, className, shortcutId, userId, icon, profileUser,
                    profileSerial, null, false);
        }

        private SearchEntry(String label, String packageName, String className, String shortcutId,
                int userId, Drawable icon, UserHandle profileUser, long profileSerial,
                com.smartisanos.launcher.quicksearch.SearchEntry backendEntry,
                boolean deferSearchTokens) {
            this.label = label;
            this.labelLower = label == null ? "" : label.toLowerCase();
            this.packageName = packageName;
            this.className = className;
            this.shortcutId = shortcutId;
            this.userId = userId;
            this.profileUser = profileUser;
            this.profileSerial = profileSerial;
            this.key = packageName + "\t" + (shortcutId == null ? className : "shortcut:" + shortcutId) + "\t"
                    + (profileSerial >= 0L ? profileSerial : userId);
            this.matchModel = obtainSharedSearchMatchModel(label, packageName);
            if (!deferSearchTokens) prepareSearchTokens();
            this.icon = icon;
            this.backendEntry = backendEntry;
        }

        static SearchEntry snapshot(
                com.smartisanos.launcher.quicksearch.SearchEntry source, Drawable icon,
                UserHandle profileUser) {
            return new SearchEntry(source.label, source.packageName, source.className,
                    source.shortcutId, source.userId, icon, profileUser,
                    source.profileSerial, source, true);
        }

        void prepareSearchTokens() {
            prepareSharedSearchMatchModel(matchModel);
        }

        static SearchEntry pinnedShortcut(String label, String packageName, String shortcutId,
                                         int userId, Drawable icon, UserHandle profileUser,
                                         long profileSerial) {
            return new SearchEntry(label, packageName, "", shortcutId, userId, icon,
                    profileUser, profileSerial);
        }

        boolean isPinnedShortcut() {
            return !TextUtils.isEmpty(shortcutId);
        }
    }

    private static final class SharedSearchMatchModel {
        final String label;
        final String labelLower;
        final String packageName;
        final String packageLower;
        volatile String pinyinSpaced = "";
        volatile String pinyinCompact = "";
        volatile String initials = "";
        volatile ArrayList<String> pinyinForms = new ArrayList<String>();
        volatile ArrayList<String> initialForms = new ArrayList<String>();
        volatile String t9Initials = "";
        volatile String t9FullPinyin = "";
        volatile boolean ready;
        boolean queued;

        SharedSearchMatchModel(String label, String packageName) {
            this.label = label;
            this.labelLower = label.toLowerCase();
            this.packageName = packageName;
            this.packageLower = packageName.toLowerCase();
        }
    }

    static final class ProfileAppEntry {
        final String label;
        final String packageName;
        final ComponentName componentName;
        final UserHandle profileUser;
        final int userId;
        final long profileSerial;
        final Drawable icon;

        ProfileAppEntry(String label, ComponentName componentName, UserHandle profileUser,
                        int userId, long profileSerial, Drawable icon) {
            this.label = label == null ? "" : label;
            this.componentName = componentName;
            this.packageName = componentName == null ? "" : componentName.getPackageName();
            this.profileUser = profileUser;
            this.userId = userId;
            this.profileSerial = profileSerial;
            this.icon = icon;
        }
    }

    private static String toLatinPinyin(String text) {
        if (text == null || text.length() == 0) {
            return "";
        }
        try {
            Class<?> cls = Class.forName("android.icu.text.Transliterator");
            Object instance = cls.getMethod("getInstance", String.class)
                    .invoke(null, "Han-Latin/Names; Latin-ASCII; Lower()");
            Object value = cls.getMethod("transliterate", String.class).invoke(instance, text);
            return value == null ? "" : value.toString().toLowerCase();
        } catch (Throwable ignored) {
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < text.length(); i++) {
                char c = Character.toLowerCase(text.charAt(i));
                char initial = chineseInitial(c);
                out.append(initial == 0 ? c : initial).append(' ');
            }
            return out.toString().trim();
        }
    }

    private static String compactLetters(String text) {
        StringBuilder out = new StringBuilder();
        if (text == null) {
            return "";
        }
        for (int i = 0; i < text.length(); i++) {
            char c = Character.toLowerCase(text.charAt(i));
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String pinyinInitials(String text) {
        StringBuilder out = new StringBuilder();
        if (text == null) {
            return "";
        }
        boolean atWordStart = true;
        for (int i = 0; i < text.length(); i++) {
            char c = Character.toLowerCase(text.charAt(i));
            if (c >= 'a' && c <= 'z') {
                if (atWordStart) {
                    out.append(c);
                    atWordStart = false;
                }
            } else {
                atWordStart = true;
            }
        }
        return out.toString();
    }

    private static ArrayList<String> buildTokenForms(String spaced, boolean initialsOnly) {
        ArrayList<String> forms = new ArrayList<String>();
        if (spaced == null || spaced.length() == 0) return forms;
        String[] words = spaced.trim().split("\\s+");
        StringBuilder full = new StringBuilder();
        StringBuilder initials = new StringBuilder();
        for (String word : words) {
            if (word == null || word.length() == 0) continue;
            full.append(word);
            initials.append(Character.toLowerCase(word.charAt(0)));
            forms.add(initialsOnly
                    ? String.valueOf(Character.toLowerCase(word.charAt(0))) : word);
            forms.add((initialsOnly ? initials : full).toString());
        }
        return forms;
    }

    private static boolean isDigitQuery(String text) {
        if (text == null || text.length() == 0) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    private static String toT9Code(String text) {
        StringBuilder out = new StringBuilder();
        if (text == null) {
            return "";
        }
        for (int i = 0; i < text.length(); i++) {
            char c = Character.toLowerCase(text.charAt(i));
            if (c >= '0' && c <= '9') {
                out.append(c);
                continue;
            }
            if (c >= 'a' && c <= 'z') {
                out.append(letterToT9(c));
                continue;
            }
            char initial = chineseInitial(c);
            if (initial != 0) {
                out.append(letterToT9(initial));
            }
        }
        return out.toString();
    }

    private static char letterToT9(char c) {
        if (c >= 'a' && c <= 'c') return '2';
        if (c >= 'd' && c <= 'f') return '3';
        if (c >= 'g' && c <= 'i') return '4';
        if (c >= 'j' && c <= 'l') return '5';
        if (c >= 'm' && c <= 'o') return '6';
        if (c >= 'p' && c <= 's') return '7';
        if (c >= 't' && c <= 'v') return '8';
        if (c >= 'w' && c <= 'z') return '9';
        return '0';
    }

    private static char chineseInitial(char c) {
        String table = "的一是在不了有和人这中大为上个国我以要他"
                + "时来用们生到作地于出就分对成会可主发年动"
                + "同工也能下过子说产种面而方后多定行学法所"
                + "民得经十三之进着等部度家电力里如水化高自"
                + "二理起小物现实加量都两体制机当使点从业本"
                + "去把性好应开它合还因由其些然前外天政四日";
        int index = table.indexOf(c);
        if (index < 0) {
            return 0;
        }
        char[] initials = new char[]{
                'd','y','s','z','b','l','y','h','r','z','z','d','w','s','g','g','w','y','y','t',
                's','l','y','m','s','d','z','d','y','c','j','f','d','c','h','k','z','f','n','d',
                't','g','y','n','x','g','z','s','c','z','m','e','f','h','d','x','x','f','s','m',
                'd','j','s','s','z','j','z','d','b','d','j','d','z','t','b','q','x','w','x','j',
                'l','d','l','t','l','t','z','j','d','s','d','c','y','b','q','b','q','h','y','q',
                'x','r','q','w','t','z','s','r'
        };
        return index < initials.length ? initials[index] : 0;
    }

    private static final class WrapContentGridView extends GridView {
        WrapContentGridView(Context context, android.util.AttributeSet attrs) {
            super(context, attrs);
        }

        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int expandSpec = View.MeasureSpec.makeMeasureSpec(Integer.MAX_VALUE >> 2, View.MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, expandSpec);
        }
    }

    private static final class SquareFrameLayout extends FrameLayout {
        SquareFrameLayout(Context context) {
            super(context);
        }

        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int size = View.MeasureSpec.getSize(widthMeasureSpec);
            int exact = View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY);
            super.onMeasure(exact, exact);
        }
    }

    private static final class IconPageData {
        final IconManager iconManager;
        final List<RedirectIconInfo> entries;
        final IconPreviewRepository.AppIconSnapshot snapshot;

        IconPageData(IconManager iconManager, List<RedirectIconInfo> entries,
                     IconPreviewRepository.AppIconSnapshot snapshot) {
            this.iconManager = iconManager;
            this.entries = entries == null
                    ? new ArrayList<RedirectIconInfo>() : entries;
            this.snapshot = snapshot == null
                    ? new IconPreviewRepository.AppIconSnapshot(null) : snapshot;
        }
    }

    static final class SettingsResourceContext extends ContextWrapper {
        private final Resources resources;
        private final Resources.Theme theme;

        SettingsResourceContext(Context base, Resources resources) {
            super(base);
            this.resources = resources;
            this.theme = resources.newTheme();
            this.theme.setTo(base.getTheme());
        }

        public Resources getResources() {
            return resources;
        }

        public AssetManager getAssets() {
            return resources.getAssets();
        }

        public Resources.Theme getTheme() {
            return theme;
        }

        public String getPackageName() {
            return SETTINGS_PKG;
        }

        public ClassLoader getClassLoader() {
            return MaintainedLauncherSettingsHost.class.getClassLoader();
        }

        public Object getSystemService(String name) {
            Object service = super.getSystemService(name);
            if (Context.LAYOUT_INFLATER_SERVICE.equals(name) && service instanceof LayoutInflater) {
                return ((LayoutInflater) service).cloneInContext(this);
            }
            return service;
        }
    }
}
