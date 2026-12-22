package com.smartisanos.launcher.theme;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Unified bottom floating pill toast matching Smartisan-OneStep's crisp floating
 * reminder style (pure white / dark slate capsule, app icon, soft ambient shadow,
 * 220ms OvershootInterpolator spring entrance, and smooth 170ms exit).
 *
 * <p>Displays as a non-touchable PopupWindow anchored to the active foreground Activity
 * for silky 120Hz frame-accurate motion regardless of targetSdk=28, and gracefully falls
 * back to a identically styled Toast for cross-app transitions or background callers.</p>
 */
public final class SmartisanToast {
    private static final long DURATION_SHORT_MS = 2200L;
    private static final long DURATION_LONG_MS = 3400L;
    private static final long ENTER_ANIM_MS = 220L;
    private static final long EXIT_ANIM_MS = 170L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean LIFECYCLE_REGISTERED = new AtomicBoolean(false);

    private static WeakReference<Activity> sResumedActivity = new WeakReference<Activity>(null);
    private static WeakReference<Activity> sPopupHostActivity = new WeakReference<Activity>(null);
    private static PopupWindow sActivePopup;
    private static View sActivePill;
    private static Toast sActiveSystemToast;
    private static Runnable sDismissTask;
    private static long sGeneration;
    private static WeakReference<Drawable> sCachedAppIcon = new WeakReference<Drawable>(null);

    private SmartisanToast() {}

    /** Registers one-time Application lifecycle tracking for safe PopupWindow anchoring and cleanup. */
    public static void trackActivity(Activity activity) {
        if (activity == null) return;
        if (!isActivityInvalid(activity)) {
            sResumedActivity = new WeakReference<Activity>(activity);
        }
        ensureLifecycleRegistered(activity);
    }

    public static void showShort(Context context, CharSequence message) {
        show(context, message, Toast.LENGTH_SHORT);
    }

    public static void showLong(Context context, CharSequence message) {
        show(context, message, Toast.LENGTH_LONG);
    }

    public static void show(Context context, int resId, int duration) {
        if (context == null || resId == 0) return;
        CharSequence text;
        try {
            text = context.getText(resId);
        } catch (Throwable ignored) {
            return;
        }
        show(context, text, duration);
    }

    /** Shows the crisp floating pill toast on the foreground Activity, or styled Toast fallback. */
    public static void show(final Context context, final CharSequence message, final int duration) {
        showInternal(context, message, duration, false);
    }

    /**
     * Shows the crisp floating pill across an immediate external Activity launch
     * (e.g. jumping into System Refresh Rate Settings or Package Installer).
     */
    public static void showCrossApp(final Context context, final CharSequence message, final int duration) {
        showInternal(context, message, duration, true);
    }

    public static void dismiss() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            dismissImmediateLocked();
        } else {
            MAIN.post(new Runnable() {
                @Override public void run() {
                    dismissImmediateLocked();
                }
            });
        }
    }

    private static void showInternal(final Context context, final CharSequence message,
                                     final int duration, final boolean crossApp) {
        if (context == null || TextUtils.isEmpty(message)) return;
        ensureLifecycleRegistered(context);
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(new Runnable() {
                @Override public void run() {
                    showOnMain(context, message, duration, crossApp);
                }
            });
            return;
        }
        showOnMain(context, message, duration, crossApp);
    }

    private static void showOnMain(Context context, CharSequence message, int duration, boolean crossApp) {
        if (context == null || TextUtils.isEmpty(message)) return;
        final long gen = ++sGeneration;
        dismissImmediateLocked();

        final boolean crossAppLaunch = crossApp;
        Activity host = resolveLiveActivity(context);
        if (!crossAppLaunch && host != null && showInActivityPopup(host, message, duration, gen)) {
            return;
        }
        showStyledSystemToast(context, message, duration, host != null);
    }

    private static boolean showInActivityPopup(final Activity activity, CharSequence message,
                                               int duration, final long gen) {
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decor == null || !decor.isAttachedToWindow() || decor.getWindowToken() == null) {
            return false;
        }

        final boolean dark = isDarkMode(activity);
        final float density = activity.getResources().getDisplayMetrics().density;
        final int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        final int screenH = activity.getResources().getDisplayMetrics().heightPixels;
        final int winW = decor.getWidth() > 0 ? decor.getWidth() : screenW;
        final int winH = decor.getHeight() > 0 ? decor.getHeight() : screenH;
        if (winW <= 0 || winH <= 0) return false;

        final PillViews views = buildPillView(activity, message, dark, winW);
        views.wrap.measure(
                View.MeasureSpec.makeMeasureSpec(winW, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int popW = views.wrap.getMeasuredWidth();
        int popH = views.wrap.getMeasuredHeight();
        if (popW <= 0 || popH <= 0) return false;

        final PopupWindow popup = new PopupWindow(views.wrap, popW, popH, false);
        popup.setBackgroundDrawable(new ColorDrawable(0x00000000));
        popup.setTouchable(false);
        popup.setOutsideTouchable(false);
        popup.setClippingEnabled(false);
        popup.setAnimationStyle(0);

        int[] decorLoc = new int[2];
        decor.getLocationOnScreen(decorLoc);
        Rect visibleFrame = new Rect();
        decor.getWindowVisibleDisplayFrame(visibleFrame);
        int bottomInset = readBottomInset(decor);
        int topInset = readTopInset(decor);
        int safeBottom = decorLoc[1] + winH - bottomInset;
        if (visibleFrame.bottom > decorLoc[1] && visibleFrame.bottom < safeBottom) {
            safeBottom = visibleFrame.bottom;
        }
        int x = decorLoc[0] + Math.max(0, (winW - popW) / 2);
        int floatGap = dp(density, 38);
        int minY = decorLoc[1] + topInset + dp(density, 20);
        int y = Math.max(minY, safeBottom - popH - floatGap);

        try {
            popup.showAtLocation(decor, Gravity.TOP | Gravity.LEFT, x, y);
        } catch (Throwable ignored) {
            return false;
        }

        sActivePopup = popup;
        sActivePill = views.pill;
        sPopupHostActivity = new WeakReference<Activity>(activity);

        playEntranceAnimation(views.pill, density);

        long holdMs = duration == Toast.LENGTH_LONG ? DURATION_LONG_MS : DURATION_SHORT_MS;
        Runnable dismissTask = new Runnable() {
            @Override public void run() {
                if (sGeneration != gen || sActivePopup != popup) return;
                animateOutAndDismiss(popup, views.pill, density, gen);
            }
        };
        sDismissTask = dismissTask;
        MAIN.postDelayed(dismissTask, holdMs);
        return true;
    }

    private static void animateOutAndDismiss(final PopupWindow popup, final View pill,
                                             float density, final long gen) {
        if (pill == null || !areAnimationsEnabled()) {
            if (sGeneration == gen) dismissImmediateLocked();
            else dismissPopupSafe(popup);
            return;
        }
        pill.animate().cancel();
        pill.animate()
                .alpha(0f)
                .scaleX(0.94f)
                .scaleY(0.94f)
                .translationY(dp(density, 8))
                .setDuration(EXIT_ANIM_MS)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override public void run() {
                        if (sGeneration == gen && sActivePopup == popup) {
                            sActivePopup = null;
                            sActivePill = null;
                            sDismissTask = null;
                            sPopupHostActivity = new WeakReference<Activity>(null);
                        }
                        dismissPopupSafe(popup);
                    }
                })
                .start();
    }

    @SuppressWarnings("deprecation")
    private static void showStyledSystemToast(Context context, CharSequence message,
                                              int duration, boolean allowCustomView) {
        Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
        int toastDuration = duration == Toast.LENGTH_LONG ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT;
        if (allowCustomView) {
            try {
                boolean dark = isDarkMode(context);
                final float density = app.getResources().getDisplayMetrics().density;
                int screenW = app.getResources().getDisplayMetrics().widthPixels;
                final PillViews views = buildPillView(app, message, dark, screenW);
                views.pill.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View v) {
                        v.removeOnAttachStateChangeListener(this);
                        playEntranceAnimation(v, density);
                    }
                    @Override public void onViewDetachedFromWindow(View v) {}
                });
                Toast toast = new Toast(app);
                toast.setDuration(toastDuration);
                toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, dp(density, 52));
                toast.setView(views.wrap);
                toast.show();
                sActiveSystemToast = toast;
                return;
            } catch (Throwable ignored) {
            }
        }
        try {
            Toast fallback = Toast.makeText(app, message, toastDuration);
            fallback.show();
            sActiveSystemToast = fallback;
        } catch (Throwable ignored) {
        }
    }

    private static void playEntranceAnimation(View pill, float density) {
        if (pill == null) return;
        pill.animate().cancel();
        if (!areAnimationsEnabled()) {
            pill.setAlpha(1f);
            pill.setScaleX(1f);
            pill.setScaleY(1f);
            pill.setTranslationY(0f);
            return;
        }
        pill.setAlpha(0f);
        pill.setScaleX(0.88f);
        pill.setScaleY(0.88f);
        pill.setTranslationY(dp(density, 14));
        pill.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setDuration(ENTER_ANIM_MS)
                .setInterpolator(new OvershootInterpolator(1.08f))
                .start();
    }

    private static PillViews buildPillView(Context context, CharSequence message,
                                           boolean dark, int screenW) {
        float d = context.getResources().getDisplayMetrics().density;

        LinearLayout pill = new LinearLayout(context);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setMinimumHeight(dp(d, 40));

        Drawable appIcon = loadLauncherIcon(context);
        int leftPad = appIcon != null ? dp(d, 14) : dp(d, 18);
        pill.setPadding(leftPad, dp(d, 10), dp(d, 18), dp(d, 10));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(dark ? 0xF22B2E33 : 0xFAFFFFFF);
        bg.setCornerRadius(dp(d, 22));
        bg.setStroke(Math.max(1, Math.round(d * 0.5f)), dark ? 0x26FFFFFF : 0x16000000);
        pill.setBackground(bg);
        pill.setElevation(dp(d, 10));
        if (Build.VERSION.SDK_INT >= 28) {
            pill.setOutlineAmbientShadowColor(0x36000000);
            pill.setOutlineSpotShadowColor(0x24000000);
        }

        if (appIcon != null) {
            ImageView iconView = new ImageView(context);
            iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iconView.setImageDrawable(appIcon);
            iconView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(d, 18), dp(d, 18));
            iconLp.rightMargin = dp(d, 8);
            pill.addView(iconView, iconLp);
        }

        TextView tv = new TextView(context);
        tv.setText(message);
        tv.setTextSize(13.5f);
        tv.setTextColor(dark ? 0xFFF1F1F2 : 0xFF222222);
        tv.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        tv.setIncludeFontPadding(false);
        tv.setLineSpacing(0f, 1.18f);
        int maxTextWidth = Math.max(dp(d, 140), screenW - dp(d, 96));
        tv.setMaxWidth(maxTextWidth);
        pill.addView(tv, new LinearLayout.LayoutParams(-2, -2));

        FrameLayout wrap = new FrameLayout(context);
        wrap.setClipChildren(false);
        wrap.setClipToPadding(false);
        wrap.setPadding(dp(d, 16), dp(d, 12), dp(d, 16), dp(d, 18));
        wrap.addView(pill, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        return new PillViews(wrap, pill);
    }

    private static Drawable loadLauncherIcon(Context context) {
        Drawable cached = sCachedAppIcon.get();
        if (cached != null) {
            Drawable.ConstantState state = cached.getConstantState();
            return state != null ? state.newDrawable(context.getResources()).mutate() : cached;
        }
        try {
            Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
            if (app.getApplicationInfo() != null && app.getApplicationInfo().icon != 0) {
                try {
                    Drawable raw = Build.VERSION.SDK_INT >= 21
                            ? app.getResources().getDrawableForDensity(
                                    app.getApplicationInfo().icon,
                                    android.util.DisplayMetrics.DENSITY_XXXHIGH,
                                    app.getTheme())
                            : app.getResources().getDrawableForDensity(
                                    app.getApplicationInfo().icon,
                                    android.util.DisplayMetrics.DENSITY_XXXHIGH);
                    if (raw != null) {
                        sCachedAppIcon = new WeakReference<Drawable>(raw);
                        return raw.mutate();
                    }
                } catch (Throwable ignored) {
                }
            }
            PackageManager pm = app.getPackageManager();
            if (pm != null && app.getApplicationInfo() != null) {
                Drawable loaded = pm.getApplicationIcon(app.getApplicationInfo());
                if (loaded != null) {
                    sCachedAppIcon = new WeakReference<Drawable>(loaded);
                    return loaded.mutate();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int readBottomInset(View decor) {
        try {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets != null) {
                if (Build.VERSION.SDK_INT >= 30) {
                    int nav = insets.getInsets(WindowInsets.Type.navigationBars()
                            | WindowInsets.Type.displayCutout()).bottom;
                    int ime = insets.getInsets(WindowInsets.Type.ime()).bottom;
                    return Math.max(nav, ime);
                }
                return Math.max(0, insets.getSystemWindowInsetBottom());
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static int readTopInset(View decor) {
        try {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets != null) {
                if (Build.VERSION.SDK_INT >= 30) {
                    return insets.getInsets(WindowInsets.Type.statusBars()
                            | WindowInsets.Type.displayCutout()).top;
                }
                return Math.max(0, insets.getSystemWindowInsetTop());
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static boolean isDarkMode(Context context) {
        try {
            Activity activity = unwrapActivity(context);
            Context owner = activity != null ? activity : context;
            return (owner.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean areAnimationsEnabled() {
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                return ValueAnimator.areAnimatorsEnabled();
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    private static Activity resolveLiveActivity(Context context) {
        Activity direct = unwrapActivity(context);
        if (direct != null && !isActivityInvalid(direct)) {
            return direct;
        }
        Activity resumed = sResumedActivity.get();
        if (resumed != null && !isActivityInvalid(resumed)) {
            return resumed;
        }
        return null;
    }

    private static Activity unwrapActivity(Context context) {
        Context current = context;
        for (int depth = 0; depth < 8 && current != null; depth++) {
            if (current instanceof Activity) return (Activity) current;
            if (current instanceof ContextWrapper) {
                Context next = ((ContextWrapper) current).getBaseContext();
                if (next == current) break;
                current = next;
            } else {
                break;
            }
        }
        return null;
    }

    private static boolean isActivityInvalid(Activity activity) {
        if (activity == null || activity.isFinishing()) return true;
        if (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed()) return true;
        return false;
    }

    private static void dismissImmediateLocked() {
        if (sDismissTask != null) {
            MAIN.removeCallbacks(sDismissTask);
            sDismissTask = null;
        }
        if (sActivePill != null) {
            try { sActivePill.animate().cancel(); } catch (Throwable ignored) {}
            sActivePill = null;
        }
        PopupWindow popup = sActivePopup;
        sActivePopup = null;
        sPopupHostActivity = new WeakReference<Activity>(null);
        dismissPopupSafe(popup);

        Toast toast = sActiveSystemToast;
        sActiveSystemToast = null;
        if (toast != null) {
            try { toast.cancel(); } catch (Throwable ignored) {}
        }
    }

    private static void dismissPopupSafe(PopupWindow popup) {
        if (popup == null) return;
        try {
            if (popup.isShowing()) popup.dismiss();
        } catch (Throwable ignored) {
        }
    }

    private static void ensureLifecycleRegistered(Context context) {
        if (LIFECYCLE_REGISTERED.get() || context == null) return;
        Context app = context.getApplicationContext();
        if (!(app instanceof Application)) return;
        if (!LIFECYCLE_REGISTERED.compareAndSet(false, true)) return;
        ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityResumed(Activity activity) {
                sResumedActivity = new WeakReference<Activity>(activity);
            }
            @Override public void onActivityPaused(Activity activity) {
                if (sResumedActivity.get() == activity) {
                    sResumedActivity = new WeakReference<Activity>(null);
                }
                if (sPopupHostActivity.get() == activity) {
                    dismissImmediateLocked();
                }
            }
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {
                if (sPopupHostActivity.get() == activity) {
                    dismissImmediateLocked();
                }
            }
        });
    }

    private static int dp(float density, int value) {
        return Math.round(value * density);
    }

    private static final class PillViews {
        final FrameLayout wrap;
        final LinearLayout pill;
        PillViews(FrameLayout wrap, LinearLayout pill) {
            this.wrap = wrap;
            this.pill = pill;
        }
    }
}
