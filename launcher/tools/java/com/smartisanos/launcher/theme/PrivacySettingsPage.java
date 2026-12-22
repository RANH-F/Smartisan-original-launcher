package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.RelativeSizeSpan;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Space;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Map;
import java.util.WeakHashMap;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

/**
 * Owns Privacy Password settings pages, verification/setup PIN pads, and full-screen
 * launcher page-lock unlock/setup presentation.
 *
 * <p>Password hashing, lock persistence, and target launch policy remain owned by
 * {@link MaintainedLauncherSettingsHost}.</p>
 */
final class PrivacySettingsPage {
    private static final Map<Activity, PasswordPageExit> sPasswordPageExits =
            new WeakHashMap<Activity, PasswordPageExit>();

    private PrivacySettingsPage() {}

    interface PasswordPadCallback {
        void onComplete(String value, Runnable reset);
    }

    private static final class PasswordPageExit {
        final View root;
        Runnable afterFinish;
        boolean running;
        boolean finishCommitted;

        PasswordPageExit(View root) {
            this.root = root;
        }
    }

    static void showSettingsPagePasswordEntry(final Activity activity) {
        if (activity == null) return;
        if (hasLauncherPagePassword(activity)) {
            showSettingsPagePasswordVerify(activity, new Runnable() {
                public void run() {
                    showPrivacyPasswordPage(activity, true);
                }
            });
        } else {
            showSettingsPagePasswordSet(activity, false, new Runnable() {
                public void run() {
                    showPrivacyPasswordPage(activity, true);
                }
            });
        }
    }

    static void showSettingsPagePasswordVerify(final Activity activity, final Runnable onVerified) {
        final Resources resources = getMaintainedResources(activity);
        showSettingsPasswordPad(activity,
                getString(resources, "privacy_password_verify_title", "验证隐私密码"),
                getString(resources, "privacy_password_enter", "输入密码"),
                new PasswordPadCallback() {
                    @Override
                    public void onComplete(String value, Runnable reset) {
                        String saved = activity.getSharedPreferences(
                                "launcher_page_lock", Context.MODE_PRIVATE)
                                .getString("password_hash", "");
                        if (!saved.equals(launcherPagePasswordHash(value))) {
                            reset.run();
                            return;
                        }
                        if (onVerified != null) {
                            onVerified.run();
                        }
                    }
                }, true, false, true);
    }

    static void showSettingsPagePasswordSet(final Activity activity, boolean changing,
                                            final Runnable onSaved) {
        final Resources resources = getMaintainedResources(activity);
        final String title = changing
                ? getString(resources, "privacy_password_change_title", "修改隐私密码")
                : getString(resources, "privacy_password_set_title", "设置隐私密码");
        final String[] first = new String[1];
        showSettingsPasswordPad(activity, title,
                getString(resources, "privacy_password_enter_new", "输入新密码"),
                new PasswordPadCallback() {
                    @Override
                    public void onComplete(String value, Runnable reset) {
                        first[0] = value;
                        showSettingsPasswordPad(activity, title,
                                getString(resources, "privacy_password_enter_again", "再次输入密码"),
                                new PasswordPadCallback() {
                                    @Override
                                    public void onComplete(String value, Runnable reset) {
                                        if (!value.equals(first[0])) {
                                            SmartisanToast.show(activity, getString(resources,
                                                    "privacy_password_mismatch", "两次输入的密码不一致"),
                                                    Toast.LENGTH_SHORT);
                                            reset.run();
                                            return;
                                        }
                                        activity.getSharedPreferences(
                                                "launcher_page_lock", Context.MODE_PRIVATE)
                                                .edit().putString("password_hash",
                                                        launcherPagePasswordHash(value)).commit();
                                        SmartisanToast.show(activity, getString(resources,
                                                "privacy_password_saved", "隐私密码已保存"),
                                                Toast.LENGTH_SHORT);
                                        if (onSaved != null) {
                                            onSaved.run();
                                        } else {
                                            showPrivacyPasswordPage(activity, true);
                                        }
                                    }
                                }, false, changing, false);
                    }
                }, true, changing, false);
    }

    static void showPrivacyPasswordPage(final Activity activity, boolean forward) {
        try {
            SettingsResourceContext peek = createSettingsContext(activity);
            String titleText = getString(peek.getResources(), "privacy_password_title", "隐私密码");
            final SettingsSubpageBuilder.Shell shell = SettingsSubpageBuilder.createShell(
                    activity, titleText, "PRIVACY_SETTINGS", backToMainAction(activity));

            TextView section = new TextView(shell.context);
            section.setText(getString(shell.resources, "privacy_password_settings_section",
                    "隐私密码相关设置"));
            section.setTextSize(13.5f);
            section.setTypeface(Typeface.DEFAULT_BOLD);
            section.setTextColor(0x80000000);
            LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(-1, -2);
            secLp.leftMargin = dp(shell.context, 30);
            secLp.bottomMargin = dp(shell.context, 6);
            shell.content.addView(section, secLp);

            RelativeLayout changeRow = SettingsSubpageBuilder.createActionRow(
                    shell.context, shell.resources,
                    getString(shell.resources, "privacy_password_change", "修改密码"),
                    null, "selector_setting_sub_item_bg_single",
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            showSettingsPagePasswordSet(activity, true, null);
                        }
                    }, true, null);
            shell.content.addView(changeRow, new LinearLayout.LayoutParams(-1, -2));

            TextView close = new TextView(shell.context);
            close.setText(getString(shell.resources, "privacy_password_disable", "关闭密码"));
            close.setTextColor(Color.WHITE);
            close.setTextSize(17f);
            close.setGravity(Gravity.CENTER);
            close.setTypeface(Typeface.DEFAULT_BOLD);
            close.setBackground(roundedDrawable(0xffef5a57, 0xffdc4a47, dp(shell.context, 12)));
            close.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    activity.getSharedPreferences("launcher_page_lock", Context.MODE_PRIVATE)
                            .edit().remove("password_hash").commit();
                    SmartisanToast.show(activity, getString(shell.resources,
                            "privacy_password_disabled", "隐私密码已关闭"),
                            Toast.LENGTH_SHORT);
                    show(activity, settingsPageScroll("MAIN"));
                }
            });
            LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(-1, dp(shell.context, 52));
            closeLp.leftMargin = dp(shell.context, 12);
            closeLp.rightMargin = dp(shell.context, 12);
            closeLp.topMargin = dp(shell.context, 24);
            shell.content.addView(close, closeLp);

            setSettingsContentView(activity, shell.context, shell.resources, shell.root, forward);
        } catch (Throwable t) {
            t.printStackTrace();
            SmartisanToast.show(activity, getString(activity, "privacy_password_page_failed",
                    "隐私密码页面加载失败"), Toast.LENGTH_SHORT);
            show(activity, settingsPageScroll("MAIN"));
        }
    }

    static void showDesktopBlockLockInfoPage(final Activity activity) {
        try {
            SettingsSubpageBuilder.Shell shell = SettingsSubpageBuilder.createShell(
                    activity, "桌面板块锁", "BLOCK_LOCK_INFO", new Runnable() {
                        public void run() { showPrivacyPasswordPage(activity, false); }
                    });

            TextView card = new TextView(shell.context);
            card.setText("桌面板块锁");
            card.setTextColor(0xcc000000);
            card.setTextSize(17f);
            card.setGravity(Gravity.LEFT | Gravity.TOP);
            card.setPadding(dp(shell.context, 30), dp(shell.context, 24),
                    dp(shell.context, 30), dp(shell.context, 24));
            setBackground(card, shell.resources, "selector_setting_sub_item_bg_single");
            shell.content.addView(card, new LinearLayout.LayoutParams(-1, dp(shell.context, 220)));

            SettingsSubpageBuilder.addOptionalTips(shell,
                    "桌面底部由右向左滑动，进入板块编辑模式，可对一个或多个桌面进行加密和解锁");
            setSettingsContentView(activity, shell.context, shell.resources, shell.root, true);
        } catch (Throwable t) {
            showPrivacyPasswordPage(activity, false);
        }
    }

    private static void showSettingsPasswordPad(final Activity activity, String titleText,
            String promptText, final PasswordPadCallback callback, boolean animate,
            final boolean backToPrivacyPage, final boolean originalErrorFeedback) {
        try {
            tuneWindow(activity);
            final SettingsResourceContext context = createSettingsContext(activity);
            final Resources resources = context.getResources();
            final StringBuilder input = new StringBuilder(6);

            RelativeLayout root = new RelativeLayout(context);
            root.setFitsSystemWindows(true);
            setBackground(root, resources, "background");

            View title = inflate(activity, context, "title_layout");
            title.setId(View.generateViewId());
            bindTitleBar(activity, resources, title, titleText,
                    backToPrivacyPage ? "PASSWORD_SET" : "PASSWORD_VERIFY", new Runnable() {
                        public void run() {
                            if (backToPrivacyPage) {
                                showPrivacyPasswordPage(activity, false);
                            } else {
                                show(activity, settingsPageScroll("MAIN"), true);
                            }
                        }
                    });
            root.addView(title, new RelativeLayout.LayoutParams(-1, -2));

            LinearLayout page = new LinearLayout(context);
            page.setOrientation(LinearLayout.VERTICAL);
            RelativeLayout.LayoutParams pageLp = new RelativeLayout.LayoutParams(-1, -1);
            pageLp.addRule(RelativeLayout.BELOW, title.getId());
            root.addView(page, pageLp);

            LinearLayout content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setGravity(Gravity.CENTER);
            content.setPadding(0, 0, 0, 0);
            page.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));

            TextView prompt = new TextView(context);
            prompt.setText(promptText);
            prompt.setTextColor(0xff9d9d9d);
            prompt.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
                    originalPasswordDimen(activity, "unlocker_txt_main", dp(activity, 16)));
            prompt.setTypeface(Typeface.DEFAULT_BOLD);
            prompt.setGravity(Gravity.CENTER);
            content.addView(prompt, new LinearLayout.LayoutParams(-1, -2));

            final boolean darkPad = isSettingsDarkMode(activity);
            final LinearLayout dots = makePasswordDotsView(activity, darkPad);
            SettingsAppearance.bind(dots, new SettingsAppearance.Palette() {
                @Override
                public void apply(View view, boolean dark) {
                    Object filled = view.getTag();
                    updatePasswordDots((LinearLayout) view,
                            filled instanceof Integer ? (Integer) filled : 0, dark);
                }
            }, darkPad);
            LinearLayout.LayoutParams dotsLp = new LinearLayout.LayoutParams(-1,
                    originalPasswordDimen(activity, "unlocker_pin_dot_size", dp(activity, 15)));
            dotsLp.topMargin = originalPasswordDimen(activity,
                    "unlocker_hint_pin_view_margin_top", dp(activity, 20));
            content.addView(dots, dotsLp);

            final Runnable clear = new Runnable() {
                @Override
                public void run() {
                    input.setLength(0);
                    updatePasswordDots(dots, 0, isSettingsDarkMode(activity));
                }
            };
            final Runnable reset = new Runnable() {
                @Override
                public void run() {
                    if (originalErrorFeedback) {
                        showOriginalPasswordError(activity, prompt, dots, clear);
                        vibrateOriginalPasswordError(activity);
                    } else {
                        clear.run();
                    }
                }
            };
            addPasswordKeypad(activity, page, darkPad, false, input, dots, new PasswordPadCallback() {
                @Override
                public void onComplete(String value, Runnable ignored) {
                    if (callback != null) {
                        callback.onComplete(value, reset);
                    }
                }
            });

            View shadow = inflate(activity, context, "title_bar_shadow");
            if (shadow != null) {
                RelativeLayout.LayoutParams shadowLp = new RelativeLayout.LayoutParams(-1, -2);
                shadowLp.addRule(RelativeLayout.BELOW, title.getId());
                root.addView(shadow, shadowLp);
            }

            setSettingsContentView(activity, context, resources, root, true, animate);
        } catch (Throwable t) {
            t.printStackTrace();
            show(activity, settingsPageScroll("MAIN"));
        }
    }

    static void showLauncherPasswordActivity(final Activity activity) {
        if (activity == null) return;
        activity.setResult(Activity.RESULT_CANCELED, new Intent());
        Window window = activity.getWindow();
        if (window != null) {
            window.setWindowAnimations(0);
            window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.BLACK));
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN
                    | WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.BLACK);
            window.setNavigationBarColor(Color.BLACK);
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            if (Build.VERSION.SDK_INT >= 28) {
                window.getAttributes().layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
            }
        }
        Intent source = activity.getIntent();
        if (source != null && source.getBooleanExtra(EXTRA_PASSWORD_SET_MODE, false)) {
            showLauncherPasswordSetStep(activity, null);
            return;
        }
        if (!hasLauncherPagePassword(activity)) {
            Intent target = passwordTargetIntent(activity);
            activity.setResult(Activity.RESULT_OK, new Intent());
            activity.finish();
            activity.overridePendingTransition(0, 0);
            if (target != null) {
                startPasswordTarget(activity, target);
            }
            return;
        }

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.BLACK);

        FrameLayout hintArea = new FrameLayout(activity);
        root.addView(hintArea, new LinearLayout.LayoutParams(-1, 0, 1f));
        LinearLayout hint = new LinearLayout(activity);
        hint.setOrientation(LinearLayout.VERTICAL);
        hint.setGravity(Gravity.CENTER_HORIZONTAL);
        hintArea.addView(hint, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(createLauncherLockIcon(activity));
        icon.setTranslationY(dp(activity, 8));
        int logoSize = originalPasswordDimen(activity, "unlocker_hint_logo_size", dp(activity, 72));
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(logoSize, logoSize);
        iconLp.bottomMargin = originalPasswordDimen(activity,
                "unlocker_hint_text_margin_top", dp(activity, 18));
        hint.addView(icon, iconLp);

        final TextView title = new TextView(activity);
        title.setText("解锁板块");
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
                originalPasswordDimen(activity, "unlocker_txt_main", dp(activity, 16)));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hint.addView(title, titleLp);

        final LinearLayout dots = makePasswordDotsView(activity, true);
        LinearLayout.LayoutParams dotsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                originalPasswordDimen(activity, "unlocker_pin_dot_size", dp(activity, 15)));
        dotsLp.topMargin = originalPasswordDimen(activity,
                "unlocker_hint_pin_view_margin_top", dp(activity, 20));
        hint.addView(dots, dotsLp);

        final StringBuilder input = new StringBuilder(6);
        addPasswordKeypad(activity, root, true, true, input, dots, new PasswordPadCallback() {
            @Override
            public void onComplete(String value, Runnable reset) {
                String saved = activity.getSharedPreferences("launcher_page_lock", Context.MODE_PRIVATE)
                        .getString("password_hash", "");
                if (saved.equals(launcherPagePasswordHash(value))) {
                    final Intent target = passwordTargetIntent(activity);
                    finishPasswordPage(activity, Activity.RESULT_OK, new Runnable() {
                        @Override
                        public void run() {
                            if (target != null) {
                                startPasswordTarget(activity, target);
                            }
                        }
                    });
                } else {
                    showOriginalPasswordError(activity, title, dots, reset);
                    vibrateOriginalPasswordError(activity);
                }
            }
        });
        showPasswordPageContent(activity, root);
    }

    private static void showPasswordPageContent(final Activity activity, final View root) {
        if (activity == null || root == null) return;
        final PasswordPageExit exit = new PasswordPageExit(root);
        synchronized (sPasswordPageExits) {
            sPasswordPageExits.put(activity, exit);
        }
        int height = activity.getResources().getDisplayMetrics().heightPixels;
        root.setTranslationY(Math.max(1, height));
        activity.setContentView(root);
        root.post(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || exit.running) return;
                root.animate().translationY(0f).setDuration(300L)
                        .setInterpolator(new DecelerateInterpolator(1.35f)).start();
            }
        });
    }

    static boolean interceptLauncherPasswordActivityFinish(final Activity activity) {
        if (activity == null) return false;
        final PasswordPageExit exit;
        synchronized (sPasswordPageExits) {
            exit = sPasswordPageExits.get(activity);
            if (exit == null) return false;
            if (exit.finishCommitted) {
                sPasswordPageExits.remove(activity);
                return false;
            }
            if (exit.running) return true;
            exit.running = true;
        }
        disablePasswordPageInput(exit.root);
        final int height = Math.max(1, activity.getResources().getDisplayMetrics().heightPixels);
        exit.root.animate().translationY(height).setDuration(300L)
                .setInterpolator(new DecelerateInterpolator(1.35f))
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        synchronized (sPasswordPageExits) {
                            exit.finishCommitted = true;
                        }
                        activity.finish();
                        activity.overridePendingTransition(0, 0);
                        if (exit.afterFinish != null) exit.afterFinish.run();
                    }
                }).start();
        return true;
    }

    private static void finishPasswordPage(Activity activity, int resultCode, Runnable afterFinish) {
        if (activity == null) return;
        activity.setResult(resultCode, new Intent());
        synchronized (sPasswordPageExits) {
            PasswordPageExit exit = sPasswordPageExits.get(activity);
            if (exit != null) exit.afterFinish = afterFinish;
        }
        activity.finish();
    }

    private static void disablePasswordPageInput(View view) {
        if (view == null) return;
        view.setEnabled(false);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                disablePasswordPageInput(group.getChildAt(i));
            }
        }
    }

    private static void vibrateOriginalPasswordError(Context context) {
        if (context == null) return;
        try {
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator == null || !vibrator.hasVibrator()) return;
            if (Build.VERSION.SDK_INT >= 29) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK));
            } else if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createOneShot(10L,
                        VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(10L);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void showOriginalPasswordError(final Activity activity, final TextView title,
            final LinearLayout dots, final Runnable reset) {
        final CharSequence normalTitle = title.getText();
        final android.content.res.ColorStateList normalColor = title.getTextColors();
        final float normalSize = title.getTextSize();
        int errorColor = 0xffd44d44;
        int colorId = activity.getResources().getIdentifier(
                "unlocker_tips_wrong", "color", activity.getPackageName());
        if (colorId != 0) {
            errorColor = activity.getResources().getColor(colorId);
        }
        int errorTextId = activity.getResources().getIdentifier(
                "unlocker_invalid_password", "string", activity.getPackageName());
        title.setText(errorTextId == 0 ? "密码错误" : activity.getString(errorTextId));
        title.setTextColor(errorColor);
        int textSizeId = activity.getResources().getIdentifier(
                "unlocker_txt_main", "dimen", activity.getPackageName());
        if (textSizeId != 0) {
            title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
                    activity.getResources().getDimension(textSizeId));
        }
        int redDotId = activity.getResources().getIdentifier(
                "pin_dot_red", "drawable", activity.getPackageName());
        for (int i = 0; i < dots.getChildCount(); i++) {
            View dot = dots.getChildAt(i);
            if (redDotId != 0) {
                dot.setBackgroundResource(redDotId);
            } else {
                GradientDrawable red = new GradientDrawable();
                red.setShape(GradientDrawable.OVAL);
                red.setColor(errorColor);
                dot.setBackgroundDrawable(red);
            }
        }
        float distance = 25f;
        float[] positions = {0f, -distance, distance, -distance, distance,
                -distance, distance, 0f};
        float[] times = {0f, 0.1f, 0.26f, 0.42f, 0.58f, 0.74f, 0.9f, 1f};
        android.animation.Keyframe[] frames = new android.animation.Keyframe[positions.length];
        for (int i = 0; i < frames.length; i++) {
            frames[i] = android.animation.Keyframe.ofFloat(times[i], positions[i]);
        }
        android.animation.PropertyValuesHolder movement =
                android.animation.PropertyValuesHolder.ofKeyframe(View.TRANSLATION_X, frames);
        android.animation.ObjectAnimator.ofPropertyValuesHolder(dots, movement)
                .setDuration(400L).start();
        dots.postDelayed(new Runnable() {
            @Override
            public void run() {
                reset.run();
                title.setText(normalTitle);
                title.setTextColor(normalColor);
                title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, normalSize);
                dots.setTranslationX(0f);
            }
        }, 400L);
    }

    private static void showLauncherPasswordSetStep(final Activity activity, final String firstPassword) {
        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.BLACK);

        int height = activity.getResources().getDisplayMetrics().heightPixels;
        int topPad = Math.max(dp(activity, 48), height / 10);
        root.setPadding(0, topPad, 0, 0);

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(createLauncherLockIcon(activity));
        root.addView(icon, new LinearLayout.LayoutParams(dp(activity, 76), dp(activity, 96)));

        TextView title = new TextView(activity);
        title.setText("设置页面密码");
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(activity, 22);
        root.addView(title, titleLp);

        TextView prompt = new TextView(activity);
        prompt.setText(firstPassword == null ? "输入密码" : "再次输入密码");
        prompt.setTextColor(0xff9d9d9d);
        prompt.setGravity(Gravity.CENTER);
        prompt.setTextSize(19);
        LinearLayout.LayoutParams promptLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        promptLp.topMargin = dp(activity, 22);
        root.addView(prompt, promptLp);

        final LinearLayout dots = makePasswordDotsView(activity, true);
        LinearLayout.LayoutParams dotsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 34));
        dotsLp.topMargin = dp(activity, 18);
        root.addView(dots, dotsLp);

        Space spacer = new Space(activity);
        root.addView(spacer, new LinearLayout.LayoutParams(1, 0, 1f));

        final StringBuilder input = new StringBuilder(6);
        addPasswordKeypad(activity, root, true, true, input, dots, new PasswordPadCallback() {
            @Override
            public void onComplete(String value, Runnable reset) {
                if (firstPassword == null) {
                    showLauncherPasswordSetStep(activity, value);
                    return;
                }
                if (!firstPassword.equals(value)) {
                    SmartisanToast.show(activity, "两次输入的密码不一致", Toast.LENGTH_SHORT);
                    reset.run();
                    return;
                }
                activity.getSharedPreferences("launcher_page_lock", Context.MODE_PRIVATE)
                        .edit().putString("password_hash", launcherPagePasswordHash(value)).commit();
                activity.setResult(Activity.RESULT_OK, new Intent());
                activity.finish();
                activity.overridePendingTransition(0, 0);
            }
        });
        activity.setContentView(root);
    }

    private static void addPasswordKeypad(final Activity activity, LinearLayout parent, final boolean dark,
            final boolean includeCancel, final StringBuilder input, final LinearLayout dots,
            final PasswordPadCallback callback) {
        int height = activity.getResources().getDisplayMetrics().heightPixels;
        boolean largeKeys = includeCancel && dark;
        int keyHeight = Math.max(dp(activity, largeKeys ? 78 : 72),
                Math.min(dp(activity, largeKeys ? 104 : 98), height / (largeKeys ? 10 : 11)));
        LinearLayout keypad = new LinearLayout(activity);
        keypad.setOrientation(LinearLayout.VERTICAL);
        if (includeCancel) keypad.setBackgroundColor(dark ? Color.rgb(8, 8, 8) : 0xffe9e9e9);
        else bindSurfaceColor(keypad, 0xffe9e9e9, Color.rgb(8, 8, 8));
        String[] keys = includeCancel
                ? new String[]{"1", "2\nABC", "3\nDEF", "4\nGHI", "5\nJKL", "6\nMNO",
                "7\nPQRS", "8\nTUV", "9\nWXYZ", "取消", "0", "⌫"}
                : new String[]{"1", "2\nABC", "3\nDEF", "4\nGHI", "5\nJKL", "6\nMNO",
                "7\nPQRS", "8\nTUV", "9\nWXYZ", "", "0", "⌫"};
        final Runnable reset = new Runnable() {
            @Override
            public void run() {
                input.setLength(0);
                updatePasswordDots(dots, 0, includeCancel ? dark : isSettingsDarkMode(activity));
            }
        };
        for (int rowIndex = 0; rowIndex < 4; rowIndex++) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            keypad.addView(row, new LinearLayout.LayoutParams(-1, keyHeight));
            for (int colIndex = 0; colIndex < 3; colIndex++) {
                final String key = keys[rowIndex * 3 + colIndex];
                TextView cell = new TextView(activity);
                cell.setGravity(Gravity.CENTER);
                SettingsAppearance.Palette keyPalette = new SettingsAppearance.Palette() {
                    @Override
                    public void apply(View view, boolean useDark) {
                        Drawable keyDrawable = launcherKeyboardDrawable(activity, key, useDark);
                        TextView label = (TextView) view;
                        label.setText(keyDrawable == null ? keyLabel(key) : "");
                        SettingsAppearance.background(label,
                                keyDrawable == null ? keyBackground(useDark) : keyDrawable);
                        label.setTextColor(useDark ? Color.WHITE : 0xff666666);
                    }
                };
                if (includeCancel) keyPalette.apply(cell, dark);
                else SettingsAppearance.bind(cell, keyPalette, dark);
                cell.setTextSize(key.indexOf('\n') >= 0 ? 18 : ("取消".equals(key) ? 20 : 31));
                cell.setIncludeFontPadding(false);
                cell.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
                cell.setSoundEffectsEnabled(true);
                cell.setHapticFeedbackEnabled(true);
                cell.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        if (event == null) return true;
                        int action = event.getActionMasked();
                        if (action == MotionEvent.ACTION_UP
                                || action == MotionEvent.ACTION_CANCEL) {
                            v.setPressed(false);
                            return true;
                        }
                        if (action != MotionEvent.ACTION_DOWN) return true;
                        if (TextUtils.isEmpty(key)) return true;
                        v.setPressed(true);
                        v.playSoundEffect(android.view.SoundEffectConstants.CLICK);
                        v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                        if ("取消".equals(key)) {
                            finishPasswordPage(activity, Activity.RESULT_CANCELED, new Runnable() {
                                @Override
                                public void run() {
                                    finishLauncherPasswordVerification();
                                }
                            });
                        } else if ("⌫".equals(key)) {
                            if (input.length() > 0) {
                                input.deleteCharAt(input.length() - 1);
                                updatePasswordDots(dots, input.length(),
                                        includeCancel ? dark : isSettingsDarkMode(activity));
                            }
                        } else if (input.length() < 6) {
                            input.append(key.charAt(0));
                            updatePasswordDots(dots, input.length(),
                                    includeCancel ? dark : isSettingsDarkMode(activity));
                            if (input.length() == 6 && callback != null) {
                                callback.onComplete(input.toString(), reset);
                            }
                        }
                        return true;
                    }
                });
                row.addView(cell, new LinearLayout.LayoutParams(0, -1, 1f));
            }
        }
        parent.addView(keypad, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, keyHeight * 4));
    }

    private static Drawable launcherKeyboardDrawable(Context context, String key, boolean dark) {
        if (context == null || key == null) return null;
        String name = null;
        if (key.length() > 0 && key.charAt(0) >= '0' && key.charAt(0) <= '9') {
            name = "btn_" + key.charAt(0) + (dark ? "_classic_dark" : "_classic_normal");
        } else if ("⌫".equals(key)) {
            name = dark ? "btn_delete_classic_dark" : "btn_delete_classic_normal";
        } else if (TextUtils.isEmpty(key)) {
            name = dark ? "btn_down_classic_dark" : "btn_down_classic_normal";
        }
        if (name == null) return null;
        try {
            Resources resources = settingsResources(context);
            int id = resources.getIdentifier(name, "drawable", SETTINGS_PKG);
            if (id != 0) {
                Drawable normal = resources.getDrawable(id);
                return keyboardButtonState(resources, normal);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Drawable keyboardButtonState(Resources resources, Drawable normal) {
        if (normal == null) return null;
        StateListDrawable state = new StateListDrawable();
        Drawable defaultDrawable = normal.getConstantState() == null ? normal
                : normal.getConstantState().newDrawable(resources);
        try {
            int pressedId = resources.getIdentifier("btn_pressed", "drawable", SETTINGS_PKG);
            if (pressedId != 0) {
                state.addState(new int[]{android.R.attr.state_pressed},
                        new android.graphics.drawable.LayerDrawable(new Drawable[]{
                                normal, resources.getDrawable(pressedId)}));
            }
        } catch (Throwable ignored) {
        }
        state.addState(new int[]{}, defaultDrawable);
        return state;
    }

    private static Drawable keyBackground(boolean dark) {
        StateListDrawable state = new StateListDrawable();
        state.addState(new int[]{android.R.attr.state_pressed},
                colorDrawable(dark ? 0xff3b3b3b : 0xffd5d5d5,
                        dark ? 0xff202020 : 0xffe6e6e6));
        state.addState(new int[]{}, colorDrawable(dark ? Color.rgb(12, 12, 12) : Color.WHITE,
                dark ? 0xff202020 : 0xffe6e6e6));
        return state;
    }

    private static Drawable colorDrawable(int color, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        if (strokeColor != 0) drawable.setStroke(1, strokeColor);
        return drawable;
    }

    private static CharSequence keyLabel(String key) {
        if (key == null || key.length() <= 1 || "取消".equals(key) || "⌫".equals(key)) {
            return key == null ? "" : key;
        }
        SpannableString text = new SpannableString(key);
        int split = key.indexOf('\n');
        if (split >= 0) {
            text.setSpan(new RelativeSizeSpan(1.65f), 0, split, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new RelativeSizeSpan(0.78f), split + 1, key.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return text;
    }

    private static int originalPasswordDimen(Context context, String name, int fallback) {
        if (context == null) return fallback;
        int id = context.getResources().getIdentifier(name, "dimen", context.getPackageName());
        return id == 0 ? fallback : context.getResources().getDimensionPixelSize(id);
    }

    private static LinearLayout makePasswordDotsView(Context context, boolean dark) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int dotSize = originalPasswordDimen(context, "unlocker_pin_dot_size", dp(context, 15));
        int dotSpace = originalPasswordDimen(context, "unlocker_pin_space", dp(context, 12));
        for (int i = 0; i < 6; i++) {
            View dot = new View(context);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dotSize, dotSize);
            if (i > 0) lp.leftMargin = dotSpace * 2;
            row.addView(dot, lp);
        }
        updatePasswordDots(row, 0, dark);
        return row;
    }

    private static void updatePasswordDots(LinearLayout row, int filled, boolean dark) {
        if (row == null) return;
        row.setTag(filled);
        int empty = dark ? Color.rgb(38, 38, 38) : 0xffe4e4e4;
        int active = dark ? Color.rgb(220, 220, 220) : 0xffffffff;
        int activeStroke = dark ? Color.rgb(220, 220, 220) : 0xffd8d8d8;
        int emptyId = dark ? row.getResources().getIdentifier(
                "pin_dot_empty", "drawable", row.getContext().getPackageName()) : 0;
        int fullId = dark ? row.getResources().getIdentifier(
                "pin_dot_full", "drawable", row.getContext().getPackageName()) : 0;
        for (int i = 0; i < row.getChildCount(); i++) {
            View dot = row.getChildAt(i);
            boolean on = i < filled;
            int originalId = on ? fullId : emptyId;
            if (originalId != 0) {
                dot.setBackgroundResource(originalId);
                continue;
            }
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(on ? active : empty);
            if (on && !dark) drawable.setStroke(1, activeStroke);
            dot.setBackgroundDrawable(drawable);
        }
    }

    private static Drawable createLauncherLockIcon(Context context) {
        try {
            java.io.InputStream in = context.getAssets().open(
                    "Textures/1080p/12/lock-anim/lock_icon_0016.png");
            Bitmap source = BitmapFactory.decodeStream(in);
            in.close();
            if (source != null) return new BitmapDrawable(context.getResources(), source);
        } catch (Throwable ignored) {
        }
        int w = dp(context, 92);
        int h = dp(context, 116);
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.rgb(160, 160, 160));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(context, 6));
        RectF board = new RectF(dp(context, 14), dp(context, 4), w - dp(context, 14), h - dp(context, 4));
        canvas.drawRoundRect(board, dp(context, 5), dp(context, 5), paint);
        canvas.drawLine(board.left, dp(context, 34), board.right, dp(context, 34), paint);
        paint.setStyle(Paint.Style.FILL);
        RectF body = new RectF(dp(context, 28), dp(context, 63), w - dp(context, 28), dp(context, 94));
        canvas.drawRoundRect(body, dp(context, 4), dp(context, 4), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(context, 5));
        RectF shackle = new RectF(dp(context, 36), dp(context, 50), w - dp(context, 36), dp(context, 75));
        canvas.drawArc(shackle, 180, -180, false, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.BLACK);
        canvas.drawCircle(w / 2f, dp(context, 78), dp(context, 4), paint);
        Path path = new Path();
        path.moveTo(w / 2f, dp(context, 80));
        path.lineTo(w / 2f - dp(context, 6), dp(context, 91));
        path.lineTo(w / 2f + dp(context, 6), dp(context, 91));
        path.close();
        canvas.drawPath(path, paint);
        return new BitmapDrawable(context.getResources(), bitmap);
    }
}
