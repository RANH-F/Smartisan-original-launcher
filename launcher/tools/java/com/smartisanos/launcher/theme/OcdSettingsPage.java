package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.provider.Settings;
import android.view.View;
import com.smartisanos.launcher.reload.LauncherColdReloadCoordinator;
import com.smartisanos.home.settings.SettingItemSwitch;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class OcdSettingsPage {
    private OcdSettingsPage() {}

    static void showOcdOptionsPage(final Activity activity, final boolean forward) {
        try {
            final SettingsResourceContext context = createSettingsContext(activity);
            Resources resources = context.getResources();
            View root = inflate(activity, context, "setting_ocd_options");
            bindBackTitle(activity, resources, root, "view_title",
                    getString(resources, "obsession_header_title", "OCD Settings"), "OCD_OPTIONS", backToMainAction(activity));
            bindSwitch(activity, resources, root, "item_id_hide_lable", "launcher_hide_lable", false);
            bindDesktopPreferenceSwitch(activity, resources, root, "item_id_hide_dock_labels",
                    LauncherSettingBridge.KEY_HIDE_DOCK_LABELS, false, true);
            bindDesktopPreferenceSwitch(activity, resources, root, "item_id_theme_auto_fallback",
                    LauncherSettingBridge.KEY_FILL_THEME_GRID, true, false);
            bindSwitch(activity, resources, root, "item_id_hide_navigation_bar", "launcher_hide_navigation_bar", false);
            bindBadgeVisibilitySwitch(activity, resources, root);
            bindBadgeSwipeCleanSwitch(activity, resources, root);
            bindSwitch(activity, resources, root, "item_id_unlock_anim", "launcher_unlock_animation_enabled", false);
            bindUnlockCompatibilitySwitch(activity, resources, root);
            View networkView = find(resources, root, "item_id_launcher_network");
            if (networkView instanceof SettingItemSwitch) {
                final SettingItemSwitch item = (SettingItemSwitch) networkView;
                item.setChecked(LauncherNetworkPolicy.isEnabled());
                bindSwitchControlOnly(item, new View.OnClickListener() {
                    public void onClick(View view) {
                        boolean enabled = !LauncherNetworkPolicy.isEnabled();
                        if (enabled) {
                            applyLauncherNetworkSetting(activity, item, true);
                            return;
                        }
                        showConfirmDialog(activity,
                                getString(resources, "launcher_network_disable_title", "关闭桌面联网？"),
                                getString(resources, "launcher_network_disable_message",
                                        "关闭后，桌面无法检查或下载更新、下载在线主题及刷新动态天气，正在进行的桌面下载也会取消。Smartisan Icon 使用自己的联网设置。"),
                                getString(resources, "cancel", "取消"),
                                getString(resources, "launcher_network_disable_action", "关闭"),
                                new View.OnClickListener() {
                                    @Override public void onClick(View button) {
                                        applyLauncherNetworkSetting(activity, item, false);
                                    }
                                });
                    }
                });
            }
            migrateSearchGestureSetting(activity);
            synchronizeBadgeSettingsWithNotificationAccess(activity,
                    com.smartisanos.launcher.badge.BadgeBridge.hasNotificationAccess(activity));
            tuneScrollBars(root);
            setSettingsContentView(activity, context, resources, root, forward);
        } catch (Throwable t) {
            showInfoDialog(activity, "OCD Settings", "Unable to open OCD settings");
        }
    }

    private static void bindDesktopPreferenceSwitch(final Activity activity, Resources resources,
            View root, String idName, final String key, boolean defaultValue, final boolean reload) {
        View view = find(resources, root, idName);
        if (!(view instanceof SettingItemSwitch)) return;
        final SettingItemSwitch item = (SettingItemSwitch) view;
        final SharedPreferences prefs = activity.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE);
        item.setChecked(prefs.getBoolean(key, defaultValue));
        bindSwitchControlOnly(item, new View.OnClickListener() {
            @Override public void onClick(View view) {
                boolean enabled = !item.isChecked();
                if (!prefs.edit().putBoolean(key, enabled).commit()) return;
                if (reload && !LauncherColdReloadCoordinator.beginDockLabelReload(activity)) {
                    prefs.edit().putBoolean(key, !enabled).commit();
                    return;
                }
                item.setCheckedAnimated(enabled);
            }
        });
    }

    private static void bindUnlockCompatibilitySwitch(final Activity activity,
            Resources resources, View root) {
        View view = find(resources, root, "item_id_unlock_wait_for_focus");
        if (!(view instanceof SettingItemSwitch)) return;
        final SettingItemSwitch item = (SettingItemSwitch) view;
        final SharedPreferences preferences = activity.getSharedPreferences(
                "launcher_settings", Context.MODE_PRIVATE);
        item.setChecked(preferences.getBoolean(LauncherBelowKeyguardCompat.KEY_WAIT_FOR_FOCUS, false));
        bindSwitchControlOnly(item, new View.OnClickListener() {
            @Override public void onClick(View view) {
                boolean enabled = !item.isChecked();
                item.setCheckedAnimated(enabled);
                // Sampled at the next lock session; do not reload original settings
                // or interrupt an animation that is already in progress.
                preferences.edit().putBoolean(LauncherBelowKeyguardCompat.KEY_WAIT_FOR_FOCUS,
                        enabled).apply();
            }
        });
    }
}
