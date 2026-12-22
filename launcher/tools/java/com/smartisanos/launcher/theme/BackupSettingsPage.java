package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import com.smartisanos.launcher.backup.DesktopBackupController;
import com.smartisanos.launcher.backup.DesktopRestoreController;
import java.io.File;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class BackupSettingsPage {
    private BackupSettingsPage() {}

    static void showDesktopBackupPage(final Activity activity, boolean forward) {
        try {
            SettingsResourceContext context = createSettingsContext(activity);
            Resources resources = context.getResources();
            View root = inflate(activity, context, "setting_backup_restore");
            bindBackTitle(activity, resources, root, "backup_title",
                    getString(resources, "desktop_backup_title", "桌面备份与恢复"),
                    "DESKTOP_BACKUP", backToMainAction(activity));
            SharedPreferences prefs = activity.getSharedPreferences(
                    DesktopBackupController.PREFS, Context.MODE_PRIVATE);
            TextView locationValue = (TextView) find(resources, root, "backup_location_value");
            TextView backupNowValue = (TextView) find(resources, root, "backup_now_value");
            TextView undoValue = (TextView) find(resources, root, "undo_last_restore_value");
            View undoRow = find(resources, root, "undo_last_restore");
            String locationName = prefs.getString(DesktopBackupController.KEY_TREE_DISPLAY_NAME, "");
            String locationUri = prefs.getString(DesktopBackupController.KEY_TREE_URI, "");
            if (!TextUtils.isEmpty(locationUri)) {
                locationName = DesktopBackupController.directoryDisplayPath(activity, Uri.parse(locationUri));
            }
            if (TextUtils.isEmpty(locationName)) {
                locationName = getString(resources, "backup_not_selected", "尚未选择");
            } else if ("已选择目录".equals(locationName)) {
                locationName = getString(resources, "backup_location_selected", "已选择目录");
            }
            if (locationValue != null) locationValue.setText(locationName);
            long lastBackup = prefs.getLong(DesktopBackupController.KEY_LAST_BACKUP_TIME, 0L);
            boolean incomplete = prefs.getBoolean("last_backup_incomplete", false);
            if (backupNowValue != null) backupNowValue.setText(incomplete
                    ? getString(resources, "backup_last_incomplete", "上次备份未完成")
                    : (lastBackup == 0L
                    ? getString(resources, "backup_last_none", "上次备份：暂无")
                    : getFormattedString(resources, "backup_last_format", "上次备份：%1$s",
                            backupDate(lastBackup))));
            boolean canUndo = DesktopRestoreController.hasUndoSnapshot(activity);
            if (undoValue != null) {
                undoValue.setText(canUndo ? backupDate(new File(activity.getFilesDir(),
                        "backup_restore/rollback_latest/archive.slauncherbackup").lastModified())
                        : getString(resources, "backup_no_undo", "暂无可撤销内容"));
            }
            if (undoRow != null) {
                undoRow.setEnabled(canUndo);
                undoRow.setAlpha(canUndo ? 1f : 0.55f);
            }
            click(activity, resources, root, "backup_location", new View.OnClickListener() {
                public void onClick(View v) { openBackupTree(activity, false); }
            });
            click(activity, resources, root, "backup_now", new View.OnClickListener() {
                public void onClick(View v) { startBackupFromSavedLocation(activity); }
            });
            click(activity, resources, root, "restore_from_backup", new View.OnClickListener() {
                public void onClick(View v) { startRestoreFromSavedLocation(activity); }
            });
            if (canUndo) click(activity, resources, root, "undo_last_restore", new View.OnClickListener() {
                public void onClick(View v) { confirmUndoRestore(activity); }
            });
            setSettingsContentView(activity, context, resources, root, forward);
            String message = prefs.getString("pending_restore_message", "");
            if (!TextUtils.isEmpty(message)) {
                prefs.edit().remove("pending_restore_message").commit();
                // Older builds used this key to show a delayed full-page dialog.
                // Current restores report at completion using the original toast.
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to show desktop backup page", error);
            Resources resources = getMaintainedResources(activity);
            showInfoDialog(activity,
                    getString(resources, "desktop_backup_title", "桌面备份与恢复"),
                    getString(resources, "backup_page_open_failed", "无法打开备份页面"));
        }
    }
}
