package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

/**
 * Standalone Nut Pro 3 "One-handed Settings" subpage.
 * Ports hand-preference selection and Dock swipe direction cards (12/20-grid aware)
 * using original Nut Pro 3 assets, omitting the dialpad section.
 */
final class OneHandSettingsPage {
    private static final ColorFilter DARK_DIAGRAM_FILTER = new ColorMatrixColorFilter(new float[]{
            0.27f, -0.57f, -0.57f, 0f, 256f,
            -0.57f, 0.27f, -0.57f, 0f, 256f,
            -0.57f, -0.57f, 0.27f, 0f, 260f,
            0f, 0f, 0f, 1f, 0f
    });

    private OneHandSettingsPage() {}

    static void show(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            final SettingsSubpageBuilder.Shell shell = SettingsSubpageBuilder.createShell(
                    activity,
                    getString(getMaintainedResources(activity), "one_hand_mode", "单手操作优化"),
                    "ONE_HAND_MODE",
                    backToMainAction(activity));
            shell.content.setPadding(0, dp(shell.context, 4), 0, dp(shell.context, 24));

            // Section 1: Left / Right hand preference
            shell.content.addView(settingsSectionHeader(shell.context, shell.resources,
                    getString(shell.resources, "one_hand_mode_options", "左右手选项")));

            final boolean[] preferLeft = {isPreferLeftHand(activity)};
            final int[] dockDirection = {effectiveDockFlipDirection(activity)};

            final SettingsSubpageBuilder.CheckRow[] handRows = new SettingsSubpageBuilder.CheckRow[2];
            final ImageView[] diagramChecks = new ImageView[2];

            final Runnable syncChecks = new Runnable() {
                @Override public void run() {
                    if (handRows[0] != null) handRows[0].setChecked(preferLeft[0]);
                    if (handRows[1] != null) handRows[1].setChecked(!preferLeft[0]);
                    // SLIDE_DOCK_ACTION_TYPE == 1: top card (swipe left-to-right ->)
                    // SLIDE_DOCK_ACTION_TYPE == 0: bottom card (swipe right-to-left <-)
                    if (diagramChecks[0] != null) {
                        diagramChecks[0].setVisibility(dockDirection[0] == 1 ? View.VISIBLE : View.GONE);
                    }
                    if (diagramChecks[1] != null) {
                        diagramChecks[1].setVisibility(dockDirection[0] == 0 ? View.VISIBLE : View.GONE);
                    }
                }
            };

            handRows[0] = SettingsSubpageBuilder.createCheckRow(
                    shell.context, shell.resources,
                    getString(shell.resources, "prefer_left_hand", "我习惯用左手单手操作"),
                    null, preferLeft[0],
                    "selector_setting_sub_item_bg_top",
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            preferLeft[0] = true;
                            dockDirection[0] = 1;
                            savePreferences(activity, true, 1);
                            syncChecks.run();
                        }
                    });
            handRows[1] = SettingsSubpageBuilder.createCheckRow(
                    shell.context, shell.resources,
                    getString(shell.resources, "prefer_right_hand", "我习惯用右手单手操作"),
                    null, !preferLeft[0],
                    "selector_setting_sub_item_bg_bottom",
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            preferLeft[0] = false;
                            dockDirection[0] = 0;
                            savePreferences(activity, false, 0);
                            syncChecks.run();
                        }
                    });
            shell.content.addView(handRows[0].view, new LinearLayout.LayoutParams(-1, -2));
            shell.content.addView(handRows[1].view, new LinearLayout.LayoutParams(-1, -2));

            SettingsSubpageBuilder.addOptionalTips(shell,
                    getString(shell.resources, "hand_switch_tips",
                            "系统会根据你的选择调整按键和功能，你可以对下列每一项进行调整"));

            // Section 2: Single-block to multi-block Dock swipe direction
            TextView flipHeader = settingsSectionHeader(shell.context, shell.resources,
                    getString(shell.resources, "launcher_flip_orientation_title",
                            "单板块视图切换至多板块视图"));
            LinearLayout.LayoutParams flipHeaderLp = new LinearLayout.LayoutParams(-1, -2);
            flipHeaderLp.topMargin = dp(shell.context, 10);
            shell.content.addView(flipHeader, flipHeaderLp);

            boolean is20Grid = readLauncherMode(activity) == 20;
            String topDrawable = is20Grid ? "zz_pro3_onehand_flip_80_right" : "zz_pro3_onehand_flip_48_right";
            String bottomDrawable = is20Grid ? "zz_pro3_onehand_flip_80_left" : "zz_pro3_onehand_flip_48_left";

            RelativeLayout topCard = createDiagramCard(
                    activity, shell.context, shell.resources,
                    "selector_setting_sub_item_bg_top",
                    topDrawable,
                    getString(shell.resources, "one_hand_mode_flip_to_right", "屏幕下方从左向右滑"),
                    diagramChecks, 0,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            dockDirection[0] = 1;
                            saveDockDirectionOnly(activity, 1);
                            syncChecks.run();
                        }
                    });
            RelativeLayout bottomCard = createDiagramCard(
                    activity, shell.context, shell.resources,
                    "selector_setting_sub_item_bg_bottom",
                    bottomDrawable,
                    getString(shell.resources, "one_hand_mode_flip_to_left", "屏幕下方从右向左滑"),
                    diagramChecks, 1,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            dockDirection[0] = 0;
                            saveDockDirectionOnly(activity, 0);
                            syncChecks.run();
                        }
                    });
            shell.content.addView(topCard, new LinearLayout.LayoutParams(-1, dp(shell.context, 243)));
            shell.content.addView(bottomCard, new LinearLayout.LayoutParams(-1, dp(shell.context, 243)));

            syncChecks.run();
            setSettingsContentView(activity, shell.context, shell.resources, shell.root, true);
        } catch (Throwable t) {
            t.printStackTrace();
            showInfoDialog(activity, "单手操作优化", "无法打开单手操作优化设置");
        }
    }

    private static RelativeLayout createDiagramCard(Activity activity, Context context, Resources resources,
                                                    String bgName, String diagramDrawableName,
                                                    String contentDesc, ImageView[] checkOut, int checkSlot,
                                                    View.OnClickListener click) {
        RelativeLayout card = new RelativeLayout(context);
        card.setClipChildren(false);
        card.setClipToPadding(false);
        card.setClickable(false);
        card.setFocusable(false);
        card.setAddStatesFromChildren(false);
        setBackground(card, resources, bgName);

        // Keep StockCard non-pressed so tapping the diagram only moves the checkmark badge,
        // matching Nut Pro 3's VerticalOptionsCheckView without flashing blue.
        RelativeLayout hitLayer = new RelativeLayout(context);
        hitLayer.setClipChildren(false);
        hitLayer.setClipToPadding(false);
        hitLayer.setBackground(null);
        hitLayer.setClickable(true);
        hitLayer.setFocusable(true);
        hitLayer.setContentDescription(contentDesc);
        hitLayer.setOnClickListener(click);
        card.addView(hitLayer, new RelativeLayout.LayoutParams(-1, -1));

        int previewWidth = Math.min(dp(context, 298),
                Math.max(dp(context, 220), context.getResources().getDisplayMetrics().widthPixels - dp(context, 56)));
        final ImageView preview = new ImageView(context);
        preview.setId(View.generateViewId());
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        Drawable diagram = safeDrawable(resources, drawable(resources, diagramDrawableName));
        if (diagram != null) {
            preview.setImageDrawable(diagram.mutate());
        }
        RelativeLayout.LayoutParams previewLp = new RelativeLayout.LayoutParams(previewWidth, -2);
        previewLp.addRule(RelativeLayout.CENTER_IN_PARENT);
        hitLayer.addView(preview, previewLp);

        SettingsAppearance.bind(preview, new SettingsAppearance.Palette() {
            @Override public void apply(View view, boolean dark) {
                if (view instanceof ImageView) {
                    if (dark) ((ImageView) view).setColorFilter(DARK_DIAGRAM_FILTER);
                    else ((ImageView) view).clearColorFilter();
                }
            }
        }, isSettingsDarkMode(activity));

        ImageView check = new ImageView(context);
        check.setScaleType(ImageView.ScaleType.FIT_CENTER);
        check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        Drawable badge = safeDrawable(resources, drawable(resources, "zz_pro3_onehand_check"));
        if (badge != null) {
            check.setImageDrawable(badge.mutate());
        }
        RelativeLayout.LayoutParams checkLp = new RelativeLayout.LayoutParams(dp(context, 25), dp(context, 25));
        checkLp.addRule(RelativeLayout.ALIGN_TOP, preview.getId());
        checkLp.addRule(RelativeLayout.ALIGN_RIGHT, preview.getId());
        checkLp.topMargin = dp(context, -8);
        checkLp.rightMargin = dp(context, -6);
        hitLayer.addView(check, checkLp);
        checkOut[checkSlot] = check;
        return card;
    }

    static int effectiveDockFlipDirection(Context context) {
        if (context == null) return 0;
        SharedPreferences prefs = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE);
        if (prefs.contains(KEY_ONE_HAND_DOCK_FLIP_DIRECTION)) {
            int saved = prefs.getInt(KEY_ONE_HAND_DOCK_FLIP_DIRECTION, 0);
            if (saved == 0 || saved == 1) return saved;
        }
        int originalType = 0;
        try {
            int raw = Settings.Global.getInt(context.getContentResolver(),
                    "launcher_switching_orientation", 0);
            if (raw == 0 || raw == 1) originalType = raw;
        } catch (Throwable ignored) {
        }
        boolean reverse = prefs.contains(KEY_DOCK_SLIDE_REVERSE_ENABLED)
                && prefs.getBoolean(KEY_DOCK_SLIDE_REVERSE_ENABLED, false);
        return reverse ? (originalType == 0 ? 1 : 0) : originalType;
    }

    private static boolean isPreferLeftHand(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE);
        if (prefs.contains(KEY_ONE_HAND_PREFER_LEFT)) {
            return prefs.getBoolean(KEY_ONE_HAND_PREFER_LEFT, false);
        }
        try {
            int raw = Settings.Global.getInt(context.getContentResolver(), "one_hand_mode", -1);
            if (raw == 0 || raw == 1) return raw == 0;
        } catch (Throwable ignored) {
        }
        return effectiveDockFlipDirection(context) == 1;
    }

    private static void savePreferences(Context context, boolean preferLeft, int dockDirection) {
        if (context == null) return;
        int originalType = readOriginalSystemOrientation(context);
        boolean reverse = dockDirection != originalType;
        context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_ONE_HAND_PREFER_LEFT, preferLeft)
                .putInt(KEY_ONE_HAND_DOCK_FLIP_DIRECTION, dockDirection)
                .putBoolean(KEY_DOCK_SLIDE_REVERSE_ENABLED, reverse)
                .apply();
        applyDockSlideDirectionPreference(context);
    }

    private static void saveDockDirectionOnly(Context context, int dockDirection) {
        if (context == null) return;
        int originalType = readOriginalSystemOrientation(context);
        boolean reverse = dockDirection != originalType;
        context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE).edit()
                .putInt(KEY_ONE_HAND_DOCK_FLIP_DIRECTION, dockDirection)
                .putBoolean(KEY_DOCK_SLIDE_REVERSE_ENABLED, reverse)
                .apply();
        applyDockSlideDirectionPreference(context);
    }

    private static int readOriginalSystemOrientation(Context context) {
        try {
            int raw = Settings.Global.getInt(context.getContentResolver(),
                    "launcher_switching_orientation", 0);
            return raw == 1 ? 1 : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
