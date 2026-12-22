package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import com.smartisanos.home.settings.SettingItemSwitch;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class GestureSettingsPage {
    private GestureSettingsPage() {}

    static void showSearchVerticalGesturesPage(final Activity activity) {
        try {
            final SettingsResourceContext context = createSettingsContext(activity);
            final Resources resources = context.getResources();
            View root = inflate(activity, context, "setting_search_vertical_gestures");
            bindBackTitle(activity, resources, root, "view_title",
                    getString(resources, "search_vertical_gestures_title",
                            "搜索与桌面手势"), "SEARCH_VERTICAL_GESTURES",
                    backToMainAction(activity));
            migrateSearchGestureSetting(activity);
            bindSwitch(activity, resources, root, "item_id_search_page_enabled",
                    KEY_SWIPE_UP_SEARCH_ENABLED, true);
            bindSwitch(activity, resources, root, "item_id_search_t9_enabled",
                    KEY_SEARCH_T9_ENABLED, false);
            bindSearchCommonAppsSwitch(activity, resources, root);
            bindSearchContactsSwitch(activity, resources, root);
            bindSwitch(activity, resources, root, "item_id_swipe_down_system_panels",
                    KEY_SWIPE_DOWN_SYSTEM_PANELS_ENABLED, true);
            bindVerticalGestureDirectionSwitch(activity, resources, root);
            updateVerticalGestureDirectionText(resources, root,
                    readSystemBool(activity, KEY_VERTICAL_GESTURE_DIRECTION_REVERSED, false));
            tuneScrollBars(root);
            setSettingsContentView(activity, context, resources, root, true);
        } catch (Throwable t) {
            showInfoDialog(activity, "搜索与桌面手势", "无法打开搜索与桌面手势设置");
        }
    }

    private static void bindVerticalGestureDirectionSwitch(final Context context,
            final Resources resources, final View root) {
        View candidate = find(resources, root,
                "item_id_vertical_gesture_direction_reversed");
        if (!(candidate instanceof SettingItemSwitch)) return;
        final SettingItemSwitch item = (SettingItemSwitch) candidate;
        final boolean reversed = readSystemBool(context,
                KEY_VERTICAL_GESTURE_DIRECTION_REVERSED, false);
        item.setChecked(reversed);
        updateVerticalGestureDirectionText(resources, root, reversed);
        bindSwitchControlOnly(item, new View.OnClickListener() {
            public void onClick(View view) {
                boolean next = !item.isChecked();
                item.setCheckedAnimated(next);
                writeBoolSetting(context, KEY_VERTICAL_GESTURE_DIRECTION_REVERSED, next);
                updateVerticalGestureDirectionText(resources, root, next);
                Log.i(LOG_TAG, "VERTICAL_GESTURE_DIRECTION_CHANGED mode="
                        + (next ? "REVERSED" : "NORMAL")
                        + " effective=NEXT_ACTION_DOWN");
            }
        });
    }

    private static void updateVerticalGestureDirectionText(Resources resources,
            View root, boolean reversed) {
        setTextResource(resources, root, "item_id_search_page_tips",
                reversed ? "search_page_gesture_tips_reversed"
                        : "search_page_gesture_tips_normal");
        setTextResource(resources, root, "item_id_swipe_down_system_panels_tips",
                reversed ? "swipe_up_system_panels_tips" : "swipe_down_system_panels_tips");
        setTextResource(resources, root, "item_id_vertical_gesture_direction_reversed_tips",
                reversed ? "vertical_gesture_direction_reversed_tips"
                        : "vertical_gesture_direction_normal_tips");
    }

    private static void setTextResource(Resources resources, View root, String idName,
            String stringName) {
        View view = find(resources, root, idName);
        if (view instanceof TextView) {
            ((TextView) view).setText(getString(resources, stringName, ""));
        }
    }
}
