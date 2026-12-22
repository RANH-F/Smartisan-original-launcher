package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Build;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;
import com.smartisanos.home.settings.SettingItemSwitch;
import com.smartisanos.home.settings.HomeRowIcon;
import com.smartisanos.home.widget.sys.Title;
import com.smartisanos.launcher.quickdesktop.QuickDesktopController;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class MainSettingsPage {
    private MainSettingsPage() {}

    static void bind(Activity activity, Resources resources, View root) {
        View title = find(resources, root, "view_title");
        if (title instanceof Title) {
            ((Title) title).setTitle(getString(resources, "launcher_setting_name", "Launcher Settings"));
        }

        bindMainControls(activity, resources, root);
        hideLegacyRows(resources, root);
        bindMainThemeRows(activity, resources, root);
        bindIcons(resources, root);
        bindMainVersion(activity, resources, root);
        bindAppearance(activity, resources, root);
        bindOneStep(activity, resources, root);
        bindGestures(activity, resources, root);
        bindMainWeatherLink(activity, resources, root);
        bindSystem(activity, resources, root);
        bindRecents(activity, resources, root);
        styleFooter(resources, root);
        bindMainUpdateActions(activity, resources, root);
        bindHelp(activity, resources, root);
    }

    private static void hideLegacyRows(Resources resources, View root) {
        hide(resources, root, "id_unlock_anim_tips");
        hide(resources, root, "setting_defaultsearchengine");
        hide(resources, root, "searchengine_text");
        hide(resources, root, "current_engine");
        hide(resources, root, "item_id_enable_cellular");
        hide(resources, root, "id_enable_cellular_tips");
        hide(resources, root, "launcher_flip_animation");
        hide(resources, root, "item_id_hide_lable");
        hide(resources, root, "item_id_hide_navigation_bar");
        hide(resources, root, "item_id_hide_badge");
        hide(resources, root, "item_id_badge_swipe_clean");
        hide(resources, root, "item_id_unlock_anim");
        hide(resources, root, "item_id_transparent_theme");
        hide(resources, root, "id_transparent_theme_tips");
    }

    private static void bindOneStep(final Activity activity, Resources resources, View root) {
        View oneStepEntry = find(resources, root, "setting_onestep_entry");
        if (oneStepEntry != null) {
            boolean oneStepInstalled = false;
            try {
                activity.getPackageManager().getPackageInfo("com.smartisan.onestep", 0);
                oneStepInstalled = true;
            } catch (Throwable ignored) {
            }
            oneStepEntry.setVisibility(oneStepInstalled ? View.VISIBLE : View.GONE);
            if (oneStepInstalled) {
                oneStepEntry.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        try {
                            Intent intent = new Intent();
                            intent.setClassName("com.smartisan.onestep", "com.smartisan.onestep.fusion.ShizukuFusionActivity");
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            activity.startActivity(intent);
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        } else {
            try {
                Class.forName("com.smartisan.onestep.fusion.LauncherFusionHook")
                        .getMethod("attachSettingsSwitchTo", View.class)
                        .invoke(null, root);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void bindRecents(final Activity activity, Resources resources, View root) {
        View recents = find(resources, root, "setting_open_recents");
        if (recents != null && DefaultHomeSettingsPage.canOpenVivoRecents(activity)) {
            recents.setVisibility(View.VISIBLE);
            click(activity, resources, root, "setting_open_recents", new View.OnClickListener() {
                public void onClick(View v) { DefaultHomeSettingsPage.openVivoRecents(activity); }
            });
        } else if (recents != null) {
            recents.setVisibility(View.GONE);
        }
    }

    private static void styleFooter(Resources resources, View root) {
        hide(resources, root, "setting_share");
        hide(resources, root, "setting_feedback");
        hide(resources, root, "setting_user_experience");
        setBackground(find(resources, root, "more_check_upgradation"), resources, "setting_item_up");
        setBackground(find(resources, root, "setting_switch_launcher"), resources, "more_item_middle");
        setBackground(find(resources, root, "setting_about_us"), resources, "setting_item_down");
    }

    private static void bindIcons(Resources resources, View root) {
        for (String id : new String[]{"setting_ocd_options", "setting_one_hand_mode",
                "setting_onestep_entry",
                "item_id_status_bar_compat", "item_id_search_vertical_gestures",
                "more_check_upgradation", "setting_battery_optimization", "setting_high_refresh_rate",
                "setting_switch_launcher", "setting_open_recents", "item_id_desktop_backup",
                "setting_about_us"}) {
            View row = find(resources, root, id);
            if (row instanceof ViewGroup) {
                View title = ((ViewGroup) row).getChildAt(0);
                if (title instanceof TextView) HomeRowIcon.fit((TextView) title);
            }
        }
        bindSwitchIcon(resources, root, "item_id_quick_desktop_enabled", "zz_home_quick");
        bindSwitchIcon(resources, root, "setting_dynamic_weather", "zz_home_weather");
        bindSwitchIcon(resources, root, "multi_block_fast_launch_app", "zz_home_fast");
    }

    private static void bindSwitchIcon(Resources resources, View root, String row, String icon) {
        View view = find(resources, root, row);
        if (view instanceof SettingItemSwitch) {
            ((SettingItemSwitch) view).setHomeIcon(drawable(resources, icon));
        }
    }

    private static void bindAppearance(Activity activity, Resources resources, View root) {
        click(activity, resources, root, "item_id_themes", new View.OnClickListener() {
            @Override public void onClick(View view) { showThemePage(activity); }
        });
        click(activity, resources, root, "item_id_launcher_wallpaper", new View.OnClickListener() {
            @Override public void onClick(View view) { showWallpaperPage(activity); }
        });
        click(activity, resources, root, "item_page_flip_anims", new View.OnClickListener() {
            @Override public void onClick(View view) { showPageFlipPage(activity); }
        });
        click(activity, resources, root, "item_id_icons", new View.OnClickListener() {
            @Override public void onClick(View view) { showIconPage(activity); }
        });
        click(activity, resources, root, "item_id_profile_apps", new View.OnClickListener() {
            @Override public void onClick(View view) { showProfileAppsPage(activity); }
        });
        click(activity, resources, root, "item_id_privacy_password", new View.OnClickListener() {
            @Override public void onClick(View view) { showSettingsPagePasswordEntry(activity); }
        });
        click(activity, resources, root, "setting_ocd_options", new View.OnClickListener() {
            @Override public void onClick(View view) { showOcdOptionsPage(activity); }
        });
    }

    private static void bindGestures(Activity activity, Resources resources, View root) {
        click(activity, resources, root, "setting_one_hand_mode", new View.OnClickListener() {
            @Override public void onClick(View view) { OneHandSettingsPage.show(activity); }
        });
        click(activity, resources, root, "item_id_status_bar_compat", new View.OnClickListener() {
            @Override public void onClick(View view) { showStatusBarSettingsPage(activity); }
        });
        click(activity, resources, root, "item_id_search_vertical_gestures", new View.OnClickListener() {
            @Override public void onClick(View view) { showSearchVerticalGesturesPage(activity); }
        });
    }

    private static void bindSystem(Activity activity, Resources resources, View root) {
        click(activity, resources, root, "setting_switch_launcher", new View.OnClickListener() {
            @Override public void onClick(View view) { showDefaultHomeOptions(activity); }
        });
        click(activity, resources, root, "item_id_desktop_backup", new View.OnClickListener() {
            @Override public void onClick(View view) { showDesktopBackupPage(activity, true); }
        });
    }

    private static void bindHelp(Activity activity, Resources resources, View root) {
        click(activity, resources, root, "setting_battery_optimization", new View.OnClickListener() {
            @Override public void onClick(View view) { showBackgroundRuntimePage(activity); }
        });
        bindHighRefreshRateItem(activity, resources, root);
        click(activity, resources, root, "setting_about_us", new View.OnClickListener() {
            @Override public void onClick(View view) { showAboutPage(activity); }
        });
        click(activity, resources, root, "setting_language_bar", new View.OnClickListener() {
            @Override public void onClick(View view) { showLanguagePage(activity); }
        });
    }

    private static void bindMainControls(final Activity activity, Resources resources, View root) {
        bindGrid(activity, resources, root);
        bindSwitch(activity, resources, root, "item_id_hide_lable", "launcher_hide_lable", false);
        bindSwitch(activity, resources, root, "item_id_hide_navigation_bar", "launcher_hide_navigation_bar", false);
        bindBadgeVisibilitySwitch(activity, resources, root);
        bindSwitch(activity, resources, root, "item_id_badge_swipe_clean", "launcher_badge_swipe_clean", false);
        bindSwitch(activity, resources, root, "item_id_unlock_anim", "launcher_unlock_animation_enabled", false);
        bindSwitch(activity, resources, root, "setting_dynamic_weather",
                KEY_DYNAMIC_WEATHER_CALENDAR, false);
        bindSwitch(activity, resources, root, "multi_block_fast_launch_app", "fast_launch_app_on", true);
        bindTransparentThemeSwitch(activity, resources, root);
        bindQuickDesktopEnabledSwitch(activity, resources, root);
    }

    private static void bindMainThemeRows(final Activity activity, Resources resources, View root) {
        setFirstChildText(resources, root, "setting_ocd_options",
                getString(resources, "ocd_setting", "OCD Settings"));
        boolean showWallpaperSetting = shouldShowLauncherWallpaperSetting(activity);
        View wallpaperSetting = find(resources, root, "item_id_launcher_wallpaper");
        if (wallpaperSetting != null) wallpaperSetting.setVisibility(
                showWallpaperSetting ? View.VISIBLE : View.GONE);
        if (isTransparentThemeEnabled(activity)) {
            forceDefaultPageAnimation(activity);
            hide(resources, root, "item_id_themes");
            hide(resources, root, "item_page_flip_anims");
            setBackground(find(resources, root, "item_id_launcher_wallpaper"), resources, "selector_setting_sub_item_bg_top");
            setBackground(find(resources, root, "item_id_icons"), resources, "selector_setting_sub_item_bg_middle");
            setBackground(find(resources, root, "item_id_profile_apps"), resources, "selector_setting_sub_item_bg_middle");
            setBackground(find(resources, root, "item_id_privacy_password"), resources, "selector_setting_sub_item_bg_bottom");
        }
    }

    private static void bindMainVersion(final Activity activity, Resources resources, View root) {
        TextView updateVersion = (TextView) byId(root, resources, "more_check_upgradation_text");
        if (updateVersion != null) {
            updateVersion.setText(appVersionName(activity));
        }
    }

    private static void bindMainWeatherLink(final Activity activity, Resources resources, View root) {
        click(activity, resources, root, "setting_dynamic_weather", new View.OnClickListener() {
            public void onClick(View v) {
                if (LauncherSettingBridge.dynamicWeatherCalendarEnabled(activity)) {
                    showDynamicWeatherPage(activity);
                }
            }
        });
    }

    private static void bindMainUpdateActions(final Activity activity, Resources resources, View root) {
        bindUpdateBadge(activity, find(resources, root, "more_check_upgradation_text"));
        click(activity, resources, root, "more_check_upgradation", new View.OnClickListener() {
            public void onClick(View v) {
                checkForUpdates(activity);
            }
        });
        clickToast(activity, resources, root, "setting_feedback", "反馈功能后续接入");
        clickToast(activity, resources, root, "setting_user_experience", "用户体验计划后续接入");
    }

    private static void bindHighRefreshRateItem(
            final Activity activity, final Resources resources, View root) {
        View row = find(resources, root, "setting_high_refresh_rate");
        if (row == null) return;
        View statusView = find(resources, root, "setting_high_refresh_rate_status");
        if (statusView instanceof TextView) {
            ((TextView) statusView).setText(formatRefreshRateStatus(activity));
        }
        row.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                openSystemRefreshRateSettings(activity, resources);
            }
        });
    }

    private static String formatRefreshRateStatus(Activity activity) {
        try {
            android.view.Display display = null;
            if (activity.getWindow() != null && activity.getWindow().peekDecorView() != null) {
                display = activity.getWindow().peekDecorView().getDisplay();
            }
            if (display == null) {
                android.view.WindowManager wm = (android.view.WindowManager)
                        activity.getSystemService(Context.WINDOW_SERVICE);
                if (wm != null) display = wm.getDefaultDisplay();
            }
            if (display == null) return "";
            float current = display.getRefreshRate();
            float maxRate = current;
            if (Build.VERSION.SDK_INT >= 23) {
                android.view.Display.Mode curMode = display.getMode();
                for (android.view.Display.Mode mode : display.getSupportedModes()) {
                    if (mode.getPhysicalWidth() == curMode.getPhysicalWidth()
                            && mode.getPhysicalHeight() == curMode.getPhysicalHeight()) {
                        float r = mode.getRefreshRate();
                        if (r > maxRate && !Float.isInfinite(r)) maxRate = r;
                    }
                }
            }
            int curInt = Math.round(current);
            int maxInt = Math.round(maxRate);
            if (curInt <= 0) return "";
            if (maxInt > curInt + 1) {
                return curInt + " / " + maxInt + " Hz";
            }
            return curInt + " Hz";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void openSystemRefreshRateSettings(Activity activity, Resources resources) {
        if (activity == null) return;
        String brand = ((Build.MANUFACTURER == null ? "" : Build.MANUFACTURER) + " "
                + (Build.BRAND == null ? "" : Build.BRAND)).toLowerCase(Locale.US);
        List<Intent> candidates = new ArrayList<Intent>();
        if (brand.contains("vivo") || brand.contains("iqoo")) {
            candidates.add(new Intent("com.vivo.settings.display.ACTION_SCREEN_APPLICATION_REFRESH"));
            candidates.add(new Intent().setComponent(new ComponentName(
                    "com.android.settings",
                    "com.android.settings.Settings$ScreenApplicationRefreshActivity")));
            candidates.add(new Intent().setComponent(new ComponentName(
                    "com.android.settings",
                    "com.android.settings.Settings$ScreenRefreshRateActivity")));
        } else if (brand.contains("oppo") || brand.contains("oneplus") || brand.contains("realme")) {
            candidates.add(new Intent("com.oplus.settings.action.REFRESH_RATE"));
            candidates.add(new Intent().setComponent(new ComponentName(
                    "com.android.settings",
                    "com.oplus.settings.feature.display.ScreenRefreshRateActivity")));
            candidates.add(new Intent().setComponent(new ComponentName(
                    "com.android.settings",
                    "com.oplus.settings.feature.display.RefreshRateActivity")));
            candidates.add(new Intent().setComponent(new ComponentName(
                    "com.android.settings",
                    "com.coloros.settings.feature.display.ScreenRefreshRateActivity")));
        } else if (brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco")) {
            candidates.add(new Intent().setComponent(new ComponentName(
                    "com.android.settings",
                    "com.android.settings.display.ScreenRefreshRateActivity")));
            candidates.add(new Intent().setComponent(new ComponentName(
                    "com.android.settings",
                    "com.android.settings.display.NewScreenRefreshRateActivity")));
        } else if (brand.contains("meizu")) {
            candidates.add(new Intent().setComponent(new ComponentName(
                    "com.android.settings",
                    "com.android.settings.flyme.display.RefreshRateSettingsActivity")));
        } else if (brand.contains("huawei") || brand.contains("honor")) {
            candidates.add(new Intent().setComponent(new ComponentName(
                    "com.android.settings",
                    "com.android.settings.display.ScreenRefreshRateSettings")));
        }
        candidates.add(new Intent(Settings.ACTION_DISPLAY_SETTINGS));
        candidates.add(new Intent(Settings.ACTION_SETTINGS));

        PackageManager pm = activity.getPackageManager();
        for (Intent candidate : candidates) {
            try {
                candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                if (pm != null && candidate.resolveActivity(pm) == null) continue;
                activity.startActivity(candidate);
                String tip = getString(resources, "setting_high_refresh_rate_toast",
                        "请在系统设置中切换为高刷新率，或在应用刷新率中为锤子桌面开启最高刷新率");
                SmartisanToast.showCrossApp(activity, tip, Toast.LENGTH_LONG);
                return;
            } catch (Throwable ignored) {
            }
        }
    }

    private static void bindQuickDesktopEnabledSwitch(final Activity activity,
            Resources resources, View root) {
        View view = find(resources, root, "item_id_quick_desktop_enabled");
        if (!(view instanceof SettingItemSwitch)) {
            return;
        }
        final SettingItemSwitch item = (SettingItemSwitch) view;
        item.setChecked(QuickDesktopController.isEnabled(activity));
        bindSwitchControlOnly(item, new View.OnClickListener() {
            public void onClick(View v) {
                boolean enabled = !QuickDesktopController.isEnabled(activity);
                item.setCheckedAnimated(enabled);
                QuickDesktopController.setEnabled(activity, enabled);
            }
        });
        item.setClickable(true);
        item.setLabelNavigationEnabled(true);
        item.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (QuickDesktopController.isEnabled(activity)) {
                    showQuickDesktopSettingsPage(activity);
                }
            }
        });
    }

    private static void bindTransparentThemeSwitch(final Activity activity, Resources resources, View root) {
        View view = find(resources, root, "item_id_transparent_theme");
        if (!(view instanceof SettingItemSwitch)) {
            return;
        }
        final SettingItemSwitch item = (SettingItemSwitch) view;
        item.setChecked(isTransparentThemeEnabled(activity));
        View.OnClickListener listener = new View.OnClickListener() {
            public void onClick(View v) {
                toggleTransparentTheme(activity, item);
            }
        };
        bindSwitchControlOnly(item, listener);
    }
}
