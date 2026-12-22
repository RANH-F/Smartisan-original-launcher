package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class RuntimeSettingsPage {
    private RuntimeSettingsPage() {}

    static void showBackgroundRuntimePage(final Activity activity) {
        try {
            Log.i(LOG_TAG, "BACKGROUND_RUNTIME_PAGE event=RESUME");
            final SettingsResourceContext context = createSettingsContext(activity);
            final Resources resources = context.getResources();
            View root = inflate(activity, context, "setting_background_runtime");
            trackRuntimeSettings(root, resources);
            bindBackTitle(activity, resources, root, "view_title",
                    getString(resources, "background_runtime_title", "后台运行设置"),
                    "BACKGROUND_RUNTIME", backToMainAction(activity));
            updateStatus(activity, resources, root);
            click(activity, resources, root, "background_runtime_autostart",
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            if (openAutoStartSettings(activity)) {
                                activity.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                                        .edit().putBoolean(PREF_BACKGROUND_RUNTIME_AUTOSTART_PENDING, true)
                                        .apply();
                            }
                        }
                    });
            click(activity, resources, root, "background_runtime_power",
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            if (openSystemBatteryRestriction(activity)) {
                                activity.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                                        .edit().putBoolean(PREF_BACKGROUND_RUNTIME_POWER_PENDING, true)
                                        .apply();
                            }
                        }
                    });
            tuneScrollBars(root);
            setSettingsContentView(activity, context, resources, root, true);
        } catch (Throwable error) {
            Log.w(LOG_TAG, "BACKGROUND_RUNTIME_PAGE event=DESTROY error", error);
            showInfoDialog(activity, "后台运行设置", "无法打开后台运行设置");
        }
    }

    static void updateStatus(Activity activity, Resources resources, View root) {
        if (activity == null || resources == null || root == null) return;
        SharedPreferences settings = activity.getSharedPreferences("launcher_settings",
                Context.MODE_PRIVATE);
        View autostart = find(resources, root, "background_runtime_autostart_status");
        View power = find(resources, root, "background_runtime_power_status");
        if (autostart instanceof TextView) {
            ((TextView) autostart).setText(settings.getBoolean(
                    PREF_BACKGROUND_RUNTIME_AUTOSTART_CHECKED, false) ? "已检查" : "未检查");
        }
        if (power instanceof TextView) {
            ((TextView) power).setText(settings.getBoolean(
                    PREF_BACKGROUND_RUNTIME_POWER_CHECKED, false) ? "已检查" : "未检查");
        }
    }
}
