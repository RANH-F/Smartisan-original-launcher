package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import com.smartisanos.home.widget.sys.Title;
import com.smartisanos.launcher.backup.BackupArchiveReader;
import com.smartisanos.launcher.backup.BackupRestoreResult;
import com.smartisanos.launcher.backup.DesktopBackupController;
import com.smartisanos.launcher.backup.DesktopRestoreController;
import com.smartisanos.launcher.backup.RestoreMergePlanner;
import com.smartisanos.home.settings.icons.IconPackManager;
import java.util.List;
import java.util.Locale;
import org.json.JSONObject;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class BackupPreviewPage {
    private static Dialog sProgressDialog;

    private BackupPreviewPage() {}

    static View show(final Activity activity,
            final BackupArchiveReader.ValidatedBackup backup,
            final RestoreMergePlanner.Plan plan,
            final boolean creatingBackup, final String displayName,
            final View existingRoot, final boolean forward) {
        try {
            SettingsResourceContext context = createSettingsContext(activity);
            Resources resources = context.getResources();
            final View root = existingRoot == null ? inflate(activity, context,
                    "setting_backup_restore_preview") : existingRoot;
            bindBackTitle(activity, resources, root, "restore_preview_title",
                    getString(resources, creatingBackup ? "backup_preview_title" : "restore_preview_title",
                            creatingBackup ? "备份桌面" : "恢复桌面备份"),
                    creatingBackup ? "BACKUP_PREVIEW" : "RESTORE_PREVIEW", new Runnable() {
                        public void run() {
                            if (creatingBackup) {
                                if (sPendingBackupPreviewRoot == root) {
                                    cancelPendingBackupPreview(activity);
                                }
                                DesktopBackupController.discardPreparedBackupPreview(activity);
                            } else {
                                DesktopRestoreController.discardPreparedRestore(activity);
                            }
                            showDesktopBackupPage(activity, false);
                        }
                    });
            View titleView = find(resources, root, "restore_preview_title");
            if (titleView instanceof Title) {
                Title title = (Title) titleView;
                title.setOkButtonText(getString(resources,
                        creatingBackup ? "backup_preview_start" : "restore_start",
                        creatingBackup ? "开始备份" : "开始恢复"));
                title.setOkButtonListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        if (creatingBackup) {
                            View nameView = find(resources, root, "preview_backup_time_value");
                            confirmStartBackup(activity,
                                    nameView instanceof TextView ? ((TextView) nameView).getText().toString() : "");
                        } else {
                            confirmStartRestore(activity);
                        }
                    }
                });
                if (creatingBackup && title.getOkButton() != null) {
                    SettingsAppearance.bind(title.getOkButton(), new SettingsAppearance.Palette() {
                        @Override
                        public void apply(View view, boolean dark) {
                            SettingsAppearance.applyBackupButtonColor(view, dark);
                        }
                    }, isSettingsDarkMode(activity));
                }
                title.updateOkButtonEnableState(backup != null);
            }
            View nameRow = find(resources, root, "preview_backup_time");
            if (nameRow instanceof ViewGroup && ((ViewGroup) nameRow).getChildCount() > 0
                    && ((ViewGroup) nameRow).getChildAt(0) instanceof TextView) {
                ((TextView) ((ViewGroup) nameRow).getChildAt(0)).setText(
                        getString(resources, "backup_name_title", "备份名称"));
            }
            String shownName = displayBackupName(displayName);
            if (TextUtils.isEmpty(shownName) && backup != null) {
                shownName = backupDate(backup.manifest.createdAt);
            }
            setBackupValue(resources, root, "preview_backup_time", shownName);
            if (creatingBackup && backup != null) {
                final TextView nameValue = (TextView) find(resources, root, "preview_backup_time_value");
                if (nameRow != null) {
                    nameRow.setOnClickListener(new View.OnClickListener() {
                        public void onClick(View v) {
                            final String currentName = nameValue == null ? "" : nameValue.getText().toString();
                            final Resources res = getMaintainedResources(activity);
                            String title = getString(res, "backup_name_title", "备份名称");
                            SettingsSubpageBuilder.showTextInputPage(activity, title,
                                    "BACKUP_NAME_EDIT", currentName, title,
                                    getString(res, "activity_title_confirm", "确定"), null,
                                    new Runnable() {
                                        public void run() {
                                            show(activity, backup, plan, true, currentName, null, false);
                                        }
                                    },
                                    new SettingsSubpageBuilder.InputCallback() {
                                        public boolean onConfirm(EditText input, String value) {
                                            String normalized = DesktopBackupController.normalizeBackupFileName(value);
                                            if (TextUtils.isEmpty(normalized)) {
                                                input.setError(getString(getMaintainedResources(activity),
                                                        "backup_name_empty", "请输入备份名称。"));
                                                return false;
                                            }
                                            show(activity, backup, plan, true,
                                                    displayBackupName(normalized), null, false);
                                            return true;
                                        }
                                    });
                        }
                    });
                }
            }
            bind(activity, resources, root, backup, plan, creatingBackup);
            if (existingRoot == null) {
                setSettingsContentView(activity, context, resources, root, forward);
            }
            return root;
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to show backup preview", error);
            Resources resources = getMaintainedResources(activity);
            showInfoDialog(activity,
                    getString(resources, creatingBackup ? "backup_preview_title" : "restore_preview_title",
                            creatingBackup ? "备份桌面" : "恢复桌面备份"),
                    getString(resources, "restore_preview_failed", "无法显示恢复预览"));
            if (creatingBackup) DesktopBackupController.discardPreparedBackupPreview(activity);
            return null;
        }
    }

    static void showProgress(final Activity activity, String message,
            final boolean cancellableBeforeTransition) {
        dismissProgress();
        sProgressDialog = showSmartisanProgressDialog(activity, message);
        if (sProgressDialog != null && cancellableBeforeTransition) {
            sProgressDialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
                public boolean onKey(DialogInterface dialog, int keyCode, android.view.KeyEvent event) {
                    if (keyCode == android.view.KeyEvent.KEYCODE_BACK
                            && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                        Resources resources = getMaintainedResources(activity);
                        showConfirmDialog(activity,
                                getString(resources, "cancel_operation_title", "取消操作"),
                                getString(resources, "cancel_operation_message", "是否取消本次操作？"),
                                getString(resources, "continue_operation", "继续"),
                                getString(resources, "cancel_operation_action", "取消"),
                                new View.OnClickListener() {
                                    public void onClick(View v) {
                                        DesktopBackupController.cancelRunningBackup();
                                        DesktopRestoreController.cancelBeforeTransition();
                                    }
                                });
                    }
                    return keyCode == android.view.KeyEvent.KEYCODE_BACK;
                }
            });
        }
    }

    static void updateProgressMessage(String message) {
        Dialog dialog = sProgressDialog;
        if (dialog == null) return;
        try {
            dialog.getClass().getMethod("setMessage", String.class).invoke(dialog, message);
        } catch (Throwable ignored) {
        }
    }

    static void dismissProgress() {
        dismissDialog(sProgressDialog);
        sProgressDialog = null;
    }

    static void showFailureDialog(final Activity activity, Resources resources,
            BackupRestoreResult result) {
        if ("BACKUP_LOCATION_PERMISSION_LOST".equals(result.errorCode)) {
            showChoiceDialog(activity,
                    getString(resources, "backup_location_unavailable", "备份位置不可用"),
                    backupResultMessage(resources, result),
                    getString(resources, "cancel", "取消"), "重新选择目录",
                    null, new View.OnClickListener() {
                        public void onClick(View view) { openBackupTree(activity, false); }
                    });
        } else {
            String title = "BACKUP_LOCATION_READ_ONLY".equals(result.errorCode)
                    ? getString(resources, "backup_location_unavailable", "备份位置不可用")
                    : getString(resources, "backup_dialog_title", "桌面备份");
            showInfoDialog(activity, title, backupResultMessage(resources, result));
        }
    }

    static void bind(Activity activity, Resources resources, View root,
            BackupArchiveReader.ValidatedBackup backup, RestoreMergePlanner.Plan plan,
            boolean creatingBackup) {
        if (backup == null) {
            bindBackupExcludedSwitches(activity, resources, root, null, creatingBackup);
            String[] values = {"preview_source_version", "preview_format_version",
                    "preview_grid_mode", "preview_page_count", "preview_folder_count",
                    "preview_app_count", "preview_shortcut_count", "preview_custom_icon_count",
                    "preview_quick_desktop_component_count", "preview_theme_name",
                    "preview_page_animation", "preview_icon_pack", "preview_icon_size", "preview_default_icon_shape",
                    "preview_desktop_text_size", "preview_icon_illumination", "preview_status_height", "preview_dock_height"};
            for (String id : values) setBackupValue(resources, root, id, "…");
            hidePreviewRow(resources, root, "preview_preserved_count");
            hidePreviewRow(resources, root, "preview_preserved_shortcut_count");
            hidePreviewRow(resources, root, "preview_missing_app_count");
            hidePreviewRow(resources, root, "preview_missing_icon_pack_count");
            hidePreviewRow(resources, root, "preview_missing_theme_count");
            View tips = find(resources, root, "restore_preview_tips");
            if (tips instanceof TextView) ((TextView) tips).setText(getString(resources,
                    "backup_preview_preparing", "正在准备备份预览…"));
            return;
        }
        setBackupValue(resources, root, "preview_source_version", backup.manifest.launcherVersionName);
        setBackupValue(resources, root, "preview_format_version", String.valueOf(backup.manifest.formatVersion));
        setBackupValue(resources, root, "preview_grid_mode", backup.manifest.gridMode == 20
                ? getString(resources, "grid_mode_20", "二十宫格")
                : getString(resources, "grid_mode_12", "十二宫格"));
        setBackupValue(resources, root, "preview_page_count", String.valueOf(backup.pageCount()));
        setBackupValue(resources, root, "preview_folder_count", String.valueOf(plan.folderCount));
        setBackupValue(resources, root, "preview_app_count", String.valueOf(Math.max(0,
                backup.itemCount() - plan.folderCount - plan.shortcutCount)));
        setBackupValue(resources, root, "preview_shortcut_count", String.valueOf(plan.shortcutCount));
        setBackupValue(resources, root, "preview_custom_icon_count", String.valueOf(backup.customIconCount()));
        setBackupValue(resources, root, "preview_quick_desktop_component_count",
                quickDesktopBackupSummary(resources, backup.settings));
        setBackupValue(resources, root, "preview_theme_name", backupThemeDisplayName(resources,
                backup.theme.optString("themeId", "")));
        setBackupValue(resources, root, "preview_preserved_count", String.valueOf(plan.preservedNewAppCount));
        setBackupValue(resources, root, "preview_preserved_shortcut_count", String.valueOf(plan.preservedNewShortcutCount));
        setBackupValue(resources, root, "preview_missing_app_count", String.valueOf(plan.missingAppCount));
        setBackupValue(resources, root, "preview_missing_icon_pack_count", String.valueOf(plan.missingIconPackCount));
        setBackupValue(resources, root, "preview_missing_theme_count", String.valueOf(plan.missingThemePackageCount));

        bindBackupExcludedSwitches(activity, resources, root, backup.settings, creatingBackup);
        setBackupPreviewDetails(activity, resources, root, backup.settings, creatingBackup);
        if (creatingBackup) {
            hidePreviewRow(resources, root, "preview_preserved_count");
            hidePreviewRow(resources, root, "preview_preserved_shortcut_count");
            hidePreviewRow(resources, root, "preview_missing_app_count");
            hidePreviewRow(resources, root, "preview_missing_icon_pack_count");
            hidePreviewRow(resources, root, "preview_missing_theme_count");
        }
        View tips = find(resources, root, "restore_preview_tips");
        if (tips instanceof TextView) {
            String summary = getString(resources,
                    creatingBackup ? "backup_preview_tips" : "restore_preview_tips",
                    creatingBackup ? "以上内容来自本次待保存的备份文件。未列出的权限功能需在新设备上检查并手动开启。"
                            : "恢复将替换当前桌面布局和备份中已有的桌面设置。");
            ((TextView) tips).setText(summary);
        }
    }

    private static void bindBackupExcludedSwitches(final Activity activity, final Resources resources,
            View root, org.json.JSONObject settings, final boolean creatingBackup) {
        final java.util.List<String> keys = com.smartisanos.launcher.backup.PreferenceBackupCodec
                .excludedSwitchKeys(settings);
        final String title = getString(resources, creatingBackup
                ? "backup_excluded_switches_title" : "permission_count",
                creatingBackup ? "无法备份的开关" : "需要重新授权的功能");
        View row = find(resources, root, "preview_permission_count");
        View label = find(resources, root, "preview_permission_count_label");
        if (label instanceof TextView) ((TextView) label).setText(title);
        setBackupValue(resources, root, "preview_permission_count", keys.size()
                + getString(resources, "backup_switch_count_suffix", " 项"));
        if (row != null) row.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                StringBuilder message = new StringBuilder(getString(resources, creatingBackup
                        ? "backup_excluded_switches_intro" : "restore_excluded_switches_intro",
                        creatingBackup ? "以下开关依赖系统权限，无法随备份迁移："
                                : "以下开关未随备份迁移，请在对应设置中手动开启，并按提示授予权限："));
                for (String key : keys) {
                    String name = "automatic_location".equals(key) ? "backup_excluded_location"
                            : "launcher_dynamic_weather_calendar_enabled".equals(key) ? "backup_excluded_dynamic_icons"
                            : "launcher_hide_badge".equals(key) ? "backup_excluded_badges"
                            : "launcher_badge_swipe_clean".equals(key) ? "backup_excluded_badge_clean"
                            : "search_contacts_enabled".equals(key) ? "backup_excluded_contacts"
                            : "backup_excluded_system_panels";
                    message.append("\n• ").append(getString(resources, name, key));
                }
                showInfoDialog(activity, title, message.toString());
            }
        });
    }

    static String displayBackupName(String value) {
        if (value == null) return "";
        String name = value.trim();
        String extension = ".slauncherbackup";
        if (name.toLowerCase(Locale.US).endsWith(extension)) {
            name = name.substring(0, name.length() - extension.length());
        }
        return name;
    }

    private static String backupThemeDisplayName(Resources resources, String themeId) {
        if (TextUtils.isEmpty(themeId)) {
            return getString(resources, "backup_default_theme", "默认主题");
        }
        for (ThemeEntry entry : allThemeEntries()) {
            if (themeId.equals(entry.id)) return themeDisplayName(resources, entry);
        }
        if ("smartisan_theme_trans".equals(themeId)) {
            return getString(resources, "transparent_theme_title", "透明主题");
        }
        return getString(resources, themeId.toLowerCase(Locale.US) + "_name", themeId);
    }

    private static void hidePreviewRow(Resources resources, View root, String id) {
        View row = find(resources, root, id);
        if (row != null) row.setVisibility(View.GONE);
    }

    static void setBackupValue(Resources resources, View root, String id, String value) {
        TextView item = (TextView) find(resources, root, id + "_value");
        if (item != null) item.setText(value == null ? "" : value);
    }

    private static void setBackupPreviewDetails(Context activity, Resources resources, View root,
            org.json.JSONObject settings, boolean creatingBackup) {
        Object pageAnimation = backupSetting(settings, "launcher_page_animation");
        String pageAnimationName = getString(resources, "backup_archive_value_missing", "此备份未记录");
        if (pageAnimation instanceof Number) {
            int animation = ((Number) pageAnimation).intValue();
            String name = animation == 0 ? "flip_anim_default"
                    : animation == 3 ? "flip_anim_grid_flip"
                    : animation == 4 ? "flip_anim_shutter"
                    : animation == 6 ? "flip_anim_cut_card" : null;
            if (name != null) pageAnimationName = getString(resources, name, pageAnimationName);
        }
        setBackupValue(resources, root, "preview_page_animation", pageAnimationName);
        setBackupValue(resources, root, "preview_icon_pack",
                backupIconPackLabel(activity, settings, resources));
        setBackupValue(resources, root, "preview_icon_size",
                formatIconSizePercent(backupSetting(settings, "launcher_icon_size"),
                        getString(resources, "backup_archive_value_missing", "此备份未记录")));
        Object iconShape = backupSetting(settings, "launcher_default_icon_shape_v1");
        String shapeValue = getString(resources, "backup_archive_value_missing", "此备份未记录");
        if ("circle".equals(iconShape)) {
            shapeValue = getString(resources, "default_icon_shape_circle", "圆形");
        } else if ("follow_app".equals(iconShape)) {
            shapeValue = getString(resources, "default_icon_shape_follow_app", "跟随应用");
        }
        setBackupValue(resources, root, "preview_default_icon_shape", shapeValue);
        setBackupValue(resources, root, "preview_desktop_text_size",
                formatDesktopTextSize(backupSetting(settings, "launcher_desktop_text_size"),
                        getString(resources, "backup_archive_value_missing", "此备份未记录"),
                        getString(resources, "adjustment_default_value", "默认")));
        Boolean illumination = backupSettingBooleanValue(
                backupSetting(settings, "launcher_icon_illumination_enabled"));
        setBackupValue(resources, root, "preview_icon_illumination",
                getString(resources, illumination == null ? "backup_archive_value_missing"
                        : illumination ? "backup_switch_on" : "backup_switch_off",
                        illumination == null ? "此备份未记录" : illumination ? "开启" : "关闭"));
        Object autoStatusValue = backupSetting(settings, "status_bar_auto_enabled");
        Object statusExtraValue = backupSetting(settings, "status_bar_extra_dp");
        Boolean autoStatus = backupSettingBooleanValue(autoStatusValue);
        String statusSetting = autoStatus != null
                ? getString(resources, autoStatus.booleanValue()
                        ? "backup_status_auto_value" : "backup_status_manual_value",
                        autoStatus.booleanValue() ? "自动适配" : "手动")
                : getString(resources, "backup_archive_value_missing", "此备份未记录");
        if (statusExtraValue instanceof Number) {
            statusSetting += " · " + formatDp(resources, ((Number) statusExtraValue).intValue());
        }
        setBackupValue(resources, root, "preview_status_height", statusSetting);
        Object dockExtraValue = backupSetting(settings, "dock_extra_dp");
        setBackupValue(resources, root, "preview_dock_height",
                dockExtraValue instanceof Number
                        ? formatDp(resources, ((Number) dockExtraValue).intValue())
                        : getString(resources, "backup_archive_value_missing", "此备份未记录"));
        if (!creatingBackup) {
            setBackground(find(resources, root, "preview_dock_height"), resources,
                    "setting_item_down");
        }
    }

    private static Object backupSetting(org.json.JSONObject settings, String key) {
        org.json.JSONObject files = settings == null ? null : settings.optJSONObject("files");
        if (files == null) return null;
        org.json.JSONObject launcherSettings = files.optJSONObject("launcher_settings");
        org.json.JSONObject canonical = launcherSettings == null
                ? null : launcherSettings.optJSONObject(key);
        if (canonical != null && canonical.has("value")) return canonical.opt("value");
        java.util.Iterator<String> names = files.keys();
        while (names.hasNext()) {
            org.json.JSONObject values = files.optJSONObject(names.next());
            org.json.JSONObject typed = values == null ? null : values.optJSONObject(key);
            if (typed != null && typed.has("value")) return typed.opt("value");
        }
        return null;
    }

    private static Boolean backupSettingBooleanValue(Object value) {
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof Number) return Boolean.valueOf(((Number) value).intValue() != 0);
        if (value instanceof String) return Boolean.valueOf(Boolean.parseBoolean((String) value));
        return null;
    }

    private static String formatDp(Resources resources, int value) {
        return value == 0 ? getString(resources, "backup_default_value", "默认")
                : (value > 0 ? "+" : "") + value + " dp";
    }

    private static String formatIconSizePercent(Object value, String fallback) {
        if (!(value instanceof Number)) return fallback;
        int percent = ((Number) value).intValue();
        if (percent == 0) percent = 100;
        else if (percent == 1) percent = 110;
        else if (percent == 2) percent = 120;
        percent = Math.max(50, Math.min(150, percent));
        return percent + "%";
    }

    private static String formatDesktopTextSize(Object value, String fallback,
            String defaultLabel) {
        if (!(value instanceof Number)) return fallback;
        int adjustment = Math.max(0, Math.min(10, ((Number) value).intValue()));
        adjustment = ((adjustment + 1) / 2) * 2;
        return adjustment == 0 ? defaultLabel : "+" + adjustment;
    }

    private static String backupIconPackLabel(Context context, org.json.JSONObject settings,
            Resources resources) {
        String source = String.valueOf(backupSetting(settings, "launcher_global_icon_source_v2"));
        String packageName = source.startsWith("pack:") ? source.substring(5) : "";
        if ("improved".equals(source)) {
            return getString(resources, "backup_icon_source_improved", "改进版图标");
        }
        if ("default".equals(source)) {
            return getString(resources, "backup_icon_source_default", "默认图标");
        }
        if (packageName.length() == 0 && (source.length() == 0 || "null".equals(source))) {
            Object selected = backupSetting(settings, "prefs_key_selected_icon_pack");
            if (selected instanceof String) packageName = (String) selected;
        }
        if (TextUtils.isEmpty(packageName) || "disabled".equals(packageName)
                || "__disabled__".equals(packageName)) {
            if (source.length() == 0 || "null".equals(source)) {
                return getString(resources, "backup_archive_value_missing", "此备份未记录");
            }
            return getString(resources, "backup_icon_source_default", "默认图标");
        }
        try {
            return com.smartisanos.home.settings.icons.IconPackManager
                    .getIconPackLabel(context, packageName) + " (" + packageName + ")";
        } catch (Throwable ignored) {
            return packageName;
        }
    }

    private static String quickDesktopBackupSummary(Resources resources,
            org.json.JSONObject settings) {
        org.json.JSONObject files = settings == null ? null : settings.optJSONObject("files");
        org.json.JSONObject quickDesktop = files == null
                ? null : files.optJSONObject("quick_desktop_private");
        String[] componentKeys = {
                "card_music_payment", "card_shortcuts", "card_calendar", "card_life"
        };
        if (quickDesktop == null || !quickDesktop.has("enabled")) {
            return getString(resources, "quick_desktop_backup_not_included", "旧备份未包含");
        }
        int enabledCount = 0;
        for (String key : componentKeys) {
            org.json.JSONObject value = quickDesktop.optJSONObject(key);
            if (value == null || !value.has("value")) {
                return getString(resources, "quick_desktop_backup_not_included", "旧备份未包含");
            }
            if (value.optBoolean("value", false)) enabledCount++;
        }
        org.json.JSONObject enabled = quickDesktop.optJSONObject("enabled");
        boolean featureEnabled = enabled != null && enabled.optBoolean("value", false);
        return enabledCount + " / " + componentKeys.length + " · "
                + getString(resources, featureEnabled
                        ? "quick_desktop_backup_enabled" : "quick_desktop_backup_disabled",
                        featureEnabled ? "已开启" : "已关闭");
    }
}
