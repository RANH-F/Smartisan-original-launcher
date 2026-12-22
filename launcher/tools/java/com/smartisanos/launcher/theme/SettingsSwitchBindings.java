package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.smartisanos.home.settings.SettingItemSwitch;

import java.lang.ref.WeakReference;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

/** Binds controls without taking ownership of permission requests or persistence. */
final class SettingsSwitchBindings {
    private SettingsSwitchBindings() {}

    private static WeakReference<SettingItemSwitch> sBadgeReminderSwitch;
    private static WeakReference<SettingItemSwitch> sBadgeSwipeCleanSwitch;

    static void bindSwitch(final Context context, Resources resources, View root, String idName, final String key, boolean def) {
        View view = find(resources, root, idName);
        if (!(view instanceof SettingItemSwitch)) {
            return;
        }
        final SettingItemSwitch item = (SettingItemSwitch) view;
        item.setChecked(readSystemBool(context, key, def));
        bindSwitchControlOnly(item, new View.OnClickListener() {
            public void onClick(View v) {
                toggleBoundSwitch(context, item, key);
            }
        });
    }

    static void bindSwitchControlOnly(final SettingItemSwitch item,
                                              final View.OnClickListener listener) {
        item.setLabelNavigationEnabled(false);
        item.setOnClickListener(null);
        item.setClickable(false);
        if (item.getSwitch() == null) {
            return;
        }
        item.getSwitch().setClickable(true);
        item.getSwitch().setOnClickListener(null);
        item.getSwitch().setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP && listener != null) {
                    listener.onClick(v);
                }
                return true;
            }
        });
    }

    static void bindBadgeVisibilitySwitch(final Activity activity, Resources resources, View root) {
        View view = find(resources, root, "item_id_hide_badge");
        if (!(view instanceof SettingItemSwitch)) {
            return;
        }
        final SettingItemSwitch item = (SettingItemSwitch) view;
        sBadgeReminderSwitch = new WeakReference<SettingItemSwitch>(item);
        item.setTitle(getString(resources, "obsession_hide_badge", "角标提醒"));
        item.setChecked(!readSystemBool(activity, KEY_BADGE_HIDE, true));
        bindSwitchControlOnly(item, new View.OnClickListener() {
            public void onClick(View v) {
                boolean show = !item.isChecked();
                if (show) {
                    Log.i(LOG_TAG, "BADGE_REMINDER_ENABLE_REQUESTED targetSwitch=badge_reminder"
                            + " oldUiChecked=false newUiChecked=true");
                }
                if (show && !com.smartisanos.launcher.badge.BadgeBridge
                        .hasNotificationAccess(activity)) {
                    requestBadgeNotificationAccess(activity, BADGE_PENDING_REMINDER, item);
                    return;
                }
                if (show) {
                    Log.i(LOG_TAG, "BADGE_NOTIFICATION_ACCESS_ALREADY_GRANTED"
                            + " targetSwitch=badge_reminder notificationAccess=true");
                }
                applyBadgeReminderSetting(activity, item, show, show);
            }
        });
    }

    static void bindBadgeSwipeCleanSwitch(final Activity activity, Resources resources,
            View root) {
        View view = find(resources, root, "item_id_badge_swipe_clean");
        if (!(view instanceof SettingItemSwitch)) {
            return;
        }
        final SettingItemSwitch item = (SettingItemSwitch) view;
        sBadgeSwipeCleanSwitch = new WeakReference<SettingItemSwitch>(item);
        item.setChecked(readSystemBool(activity, KEY_BADGE_SWIPE_CLEAN, false));
        bindSwitchControlOnly(item, new View.OnClickListener() {
            public void onClick(View v) {
                boolean enabled = !item.isChecked();
                if (enabled) {
                    Log.i(LOG_TAG, "BADGE_SWIPE_CLEAN_ENABLE_REQUESTED"
                            + " targetSwitch=badge_swipe_clean oldUiChecked=false"
                            + " newUiChecked=true");
                }
                if (enabled && !com.smartisanos.launcher.badge.BadgeBridge
                        .hasNotificationAccess(activity)) {
                    requestBadgeNotificationAccess(activity, BADGE_PENDING_SWIPE_CLEAN, item);
                    return;
                }
                if (enabled) {
                    Log.i(LOG_TAG, "BADGE_NOTIFICATION_ACCESS_ALREADY_GRANTED"
                            + " targetSwitch=badge_swipe_clean notificationAccess=true");
                }
                applyBadgeSwipeCleanSetting(activity, item, enabled);
            }
        });
    }

    static SettingItemSwitch badgeSwitchForTarget(String target) {
        WeakReference<SettingItemSwitch> reference = BADGE_PENDING_REMINDER.equals(target)
                ? sBadgeReminderSwitch : sBadgeSwipeCleanSwitch;
        return reference == null ? null : reference.get();
    }
}
