package test.about;

import android.app.Activity;
import android.app.Application;
import android.app.UiModeManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.io.PrintStream;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

/** Exercise the actual settings Activity in the disposable package only. API 31+. */
public final class HostProbe extends Application implements Application.ActivityLifecycleCallbacks {
    private Activity activity;
    private String stage;
    private final StringBuilder report = new StringBuilder();

    private final Handler main = new Handler(Looper.getMainLooper());
    private final String[] languages = {"zh-CN", "zh-TW", "en"};
    private int language;
    private boolean started;
    private boolean largeOnRecreate;

    @Override public void onCreate() {
        super.onCreate();
        if (!getPackageName().startsWith("test.about.p")) throw new SecurityException("not a test package");
        registerActivityLifecycleCallbacks(this);
    }

    @Override public void onActivityPreCreated(Activity a, Bundle state) {
        if (!a.getClass().getName().equals("com.smartisanos.launcher.theme.ThemeChooserActivity")) return;
        activity = a;
        if (largeOnRecreate) {
            // Only the disposable package's resources, never Settings.System.
            android.content.res.Resources res = a.getResources();
            Configuration config = new Configuration(res.getConfiguration());
            config.fontScale = 1.5f;
            res.updateConfiguration(config, res.getDisplayMetrics());
        }
        language = a.getIntent().getIntExtra("case", 0);
    }

    @Override public void onActivityResumed(Activity a) {
        if (activity != a || started) return;
        started = true;
        new Thread(this::runScenario, "AboutHost").start();
    }

    @Override public void onActivityCreated(Activity a, Bundle state) {}
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {}
    @Override public void onActivityDestroyed(Activity a) {}

    private <T> T ui(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        main.post(task);
        return task.get();
    }

    private View root() {
        ViewGroup content = activity.findViewById(android.R.id.content);
        return content.getChildCount() == 1 ? content.getChildAt(0) : null;
    }

    private View find(String name) {
        View page = root();
        return page.findViewById(page.getResources().getIdentifier(name, "id", "com.smartisanos.home"));
    }

    private void await(String tag, int night) throws Exception {
        stage = tag + "/" + night;
        long end = SystemClock.uptimeMillis() + 4000;
        do {
            if (ui(() -> {
                View page = root();
                return page != null && page.findViewWithTag(tag) != null && page.getWidth() > 0
                        && page.getTranslationX() == 0 && activity.hasWindowFocus()
                        && (night == 0 || (activity.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == night);
            })) {
                ui(() -> null);
                return;
            }
            SystemClock.sleep(32);
        } while (SystemClock.uptimeMillis() < end);
        throw new AssertionError("missing page or mode");
    }

    private void click(String name, String next) throws Exception {
        stage = name;
        if (!ui(() -> find(name).performClick())) throw new AssertionError("click not bound");
        await(next, 0);
    }

    private ScrollView mainScroll() {
        View parent = find("setting_about_us");
        while (!(parent instanceof ScrollView)) parent = (View) parent.getParent();
        return (ScrollView) parent;
    }

    private Map<String, Object> snapshot() {
        Context c = getApplicationContext();
        Map<String, Object> state = new HashMap<>();
        File[] files = new File(c.getDataDir(), "shared_prefs").listFiles();
        if (files != null) for (File f : files) {
            String name = f.getName();
            if (name.endsWith(".xml")) state.put(name, c.getSharedPreferences(
                    name.substring(0, name.length() - 4), 0).getAll());
        }
        return state;
    }

    private boolean contains(View v, String title) {
        if (v instanceof TextView && title.contentEquals(((TextView) v).getText())) return true;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++)
                if (contains(g.getChildAt(i), title)) return true;
        }
        return false;
    }

    private int card(int mode, String title) throws Exception {
        getApplicationContext().getSystemService(UiModeManager.class).setApplicationNightMode(mode);
        await("ABOUT", mode == UiModeManager.MODE_NIGHT_YES
                ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO);
        return ui(() -> {
            if (!contains(find("view_title"), title)) throw new AssertionError("wrong title");
            View logo = find("about_logo_image");
            Bitmap b = Bitmap.createBitmap(logo.getWidth(), logo.getHeight(), Bitmap.Config.ARGB_8888);
            logo.draw(new Canvas(b));
            int color = b.getPixel(b.getWidth() / 6, b.getHeight() / 2);
            b.recycle();
            return android.graphics.Color.green(color);
        });
    }

    private void checkMainLinks() throws Exception {
        ui(() -> {
            for (String id : new String[]{
                    "item_id_themes", "item_id_launcher_wallpaper", "item_page_flip_anims",
                    "item_id_icons", "item_id_profile_apps", "item_id_privacy_password",
                    "setting_ocd_options", "setting_one_hand_mode",
                    "item_id_status_bar_compat", "item_id_search_vertical_gestures",
                    "setting_switch_launcher", "item_id_desktop_backup", "setting_battery_optimization",
                    "setting_about_us", "setting_language_bar", "setting_high_refresh_rate",
                    "more_check_upgradation"}) {
                View row = find(id);
                if (row == null || !row.hasOnClickListeners())
                    throw new AssertionError("missing main action " + id);
            }
            for (String id : new String[]{"setting_share", "setting_feedback", "setting_user_experience",
                    "item_id_hide_lable", "item_id_hide_badge", "item_id_unlock_anim"}) {
                if (find(id).getVisibility() != View.GONE)
                    throw new AssertionError("visible legacy row " + id);
            }
            return null;
        });
    }

    private void scenario(String lang, String title) throws Exception {
        await("MAIN", 0);
        checkMainLinks();
        if (language == 0 && activity.getIntent().getBooleanExtra("pages", false))
            capturePage("home", ui(() -> mainScroll().getChildAt(0)));
        ui(() -> {
            ScrollView scroll = mainScroll();
            scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
            return null;
        });
        SystemClock.sleep(150);
        click("setting_language_bar", "LANGUAGE");
        ui(() -> {
            if (contains(root(), "✓")) throw new AssertionError("legacy text checkmark on LANGUAGE");
            if (!hasVisibleCheckIcon(root())) throw new AssertionError("missing Pro 3 check icon on LANGUAGE");
            return null;
        });
        stage = "choose " + lang;
        ui(() -> {
            String label = new String[]{"中文（简体）", "中文（繁體）", "English"}[language];
            if (!choose(root(), label)) throw new AssertionError("language row missing label=" + label + " root=" + root() + " texts=" + collectTexts(root()));
            return null;
        });
        await("LANGUAGE", 0);
        if (!lang.equals(getSharedPreferences("launcher_settings", 0)
                .getString("settings_language_override", ""))) throw new AssertionError("language not applied");
        ui(() -> { activity.onBackPressed(); return null; });
        await("MAIN", 0);
        ui(() -> {
            ScrollView scroll = mainScroll();
            scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
            return null;
        });
        SystemClock.sleep(150);
        int y = ui(() -> mainScroll().getScrollY());
        if (!ui(() -> find("setting_about_us").getGlobalVisibleRect(new android.graphics.Rect())))
            throw new AssertionError("About row outside viewport");
        Map<String, Object> before = snapshot();
        long bindNs = ui(() -> {
            long start = SystemClock.elapsedRealtimeNanos();
            if (!find("setting_about_us").performClick()) throw new AssertionError("About click");
            return SystemClock.elapsedRealtimeNanos() - start;
        });
        await("ABOUT", 0);
        report.append("clickHandlerUs=" + bindNs / 1000 + " ");
        int light = card(UiModeManager.MODE_NIGHT_NO, title);
        int dark = card(UiModeManager.MODE_NIGHT_YES, title);
        int restored = card(UiModeManager.MODE_NIGHT_NO, title);
        report.append(lang + " light/dark/restored=" + light + "/" + dark + "/" + restored);
        if (light <= dark || light != restored) throw new AssertionError("card palette");
        click("setting_developer_support", "SUPPORT_DEVELOPER");
        ui(() -> { activity.onBackPressed(); return null; });
        await("ABOUT", 0);
        ui(() -> { activity.onBackPressed(); return null; });
        await("MAIN", 0);
        ui(() -> null);
        int after = ui(() -> mainScroll().getScrollY());
        report.append(" scroll=" + y + "/" + after);
        if (y != after) throw new AssertionError("scroll changed");
        SystemClock.sleep(150);
        if (!ui(() -> find("setting_about_us").performClick())) throw new AssertionError("reopen");
        SystemClock.sleep(120);
        ui(() -> { activity.onBackPressed(); return null; });
        await("MAIN", 0);
        if (ui(() -> mainScroll().getScrollY()) != y) throw new AssertionError("rapid return scroll");
        checkMainLinks();
        Map<String, Object> state = snapshot();
        if (!before.equals(state)) {
            state.entrySet().removeAll(before.entrySet());
            throw new AssertionError("preference change " + state.keySet());
        }
        report.append(" prefs=" + before.size() + " unchanged\n");
        if (language == 0) {
            stage = "large font recreation";
            Activity previous = ui(() -> {
                largeOnRecreate = true;
                activity.recreate();
                return activity;
            });
            long end = SystemClock.uptimeMillis() + 4000;
            while (ui(() -> previous == activity) && SystemClock.uptimeMillis() < end)
                SystemClock.sleep(32);
            if (ui(() -> previous == activity)) throw new AssertionError("not recreated");
            await("MAIN", 0);
            ui(() -> {
                ScrollView scroll = mainScroll();
                scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
                return null;
            });
            // show() arms a 90 ms guard on every new Activity, including recreation.
            SystemClock.sleep(150);
            click("setting_about_us", "ABOUT");
            ui(() -> {
                if (root().getResources().getConfiguration().fontScale != 1.5f
                        || !contains(find("view_title"), title)
                        || find("setting_more_product").getVisibility() != View.GONE
                        || !find("setting_follow_weixin").hasOnClickListeners()
                        || !find("setting_developer_support").hasOnClickListeners())
                    throw new AssertionError("large font or About bindings");
                return null;
            });
            click("btn_back", "MAIN");
            if (!before.equals(snapshot())) throw new AssertionError("recreation prefs");
            report.append("PASS recreated 1.5x and title back\n");
        }
    }

    private boolean hasVisibleCheckIcon(View v) {
        if (v instanceof android.widget.ImageView
                && v.getVisibility() == View.VISIBLE
                && ((android.widget.ImageView) v).getDrawable() != null
                && v.getParent() instanceof ViewGroup
                && ((ViewGroup) v.getParent()).isSelected()) {
            return true;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++)
                if (hasVisibleCheckIcon(g.getChildAt(i))) return true;
        }
        return false;
    }

    private String collectTexts(View v) {
        if (v == null) return "null";
        StringBuilder sb = new StringBuilder();
        collectTextsInto(v, sb);
        return sb.toString();
    }

    private void collectTextsInto(View v, StringBuilder sb) {
        if (v instanceof TextView) {
            CharSequence t = ((TextView) v).getText();
            if (t != null && t.length() > 0) sb.append('[').append(t).append(']');
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collectTextsInto(g.getChildAt(i), sb);
        }
    }

    private boolean choose(View v, String label) {
        if (v instanceof TextView && label.contentEquals(((TextView) v).getText()))
            return ((View) v.getParent()).performClick();
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); ++i)
                if (choose(group.getChildAt(i), label)) return true;
        }
        return false;
    }

    // Exercise only pages that do not require granting access or starting external work.
    private boolean hasLeadingDrawable(View view) {
        if (view instanceof android.widget.ImageView)
            return ((android.widget.ImageView) view).getDrawable() != null;
        if (view instanceof TextView)
            return ((TextView) view).getCompoundDrawables()[0] != null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++)
                if (hasLeadingDrawable(group.getChildAt(i))) return true;
        }
        return false;
    }

    private void checkNavigationIcons() throws Exception {
        ui(() -> {
            for (String id : new String[]{"item_id_themes", "item_id_launcher_wallpaper",
                    "item_page_flip_anims", "item_id_icons", "item_id_profile_apps",
                    "item_id_privacy_password", "item_id_quick_desktop_enabled",
                    "setting_dynamic_weather", "multi_block_fast_launch_app",
                    "id_launcher_mode_frame", "smartisan_launcher_9_grids", "smartisan_launcher_16_grids",
                    "smartisan_launcher_theme_classic", "smartisan_launcher_theme_transparent"}) {
                if (!hasLeadingDrawable(find(id))) throw new AssertionError("missing icon " + id);
            }
            for (String id : new String[]{"setting_ocd_options", "setting_one_hand_mode",
                    "setting_onestep_entry",
                    "item_id_status_bar_compat", "item_id_search_vertical_gestures",
                    "more_check_upgradation", "setting_battery_optimization", "setting_high_refresh_rate",
                    "setting_switch_launcher", "setting_open_recents", "item_id_desktop_backup",
                    "setting_about_us"}) {
                ViewGroup row = (ViewGroup) find(id);
                TextView title = (TextView) row.getChildAt(0);
                float density = title.getResources().getDisplayMetrics().density;
                if (!hasLeadingDrawable(title)
                        || Math.abs(title.getCompoundPaddingLeft() - 72 * density) > 2)
                    throw new AssertionError("leading icon " + id + " " + title.getCompoundPaddingLeft());
                // Compare the rendered text guide and title center in row coordinates.
                // NinePatch borders can round differently on opposite sides.
                float guide = title.getLeft() + title.getCompoundPaddingLeft();
                float center = (title.getTop() + title.getBottom()) / 2f;
                if (row.getVisibility() == View.VISIBLE && (Math.abs(guide - 72 * density) > density
                        || Math.abs(center - row.getHeight() / 2f) > density))
                    throw new AssertionError("misaligned " + id + " " + title.getLeft()
                            + "/" + title.getTop() + "/" + title.getBottom() + "/" + row.getHeight());
                if (row.getVisibility() == View.VISIBLE && row.getChildCount() == 3
                        && row.getChildAt(2).getVisibility() == View.VISIBLE
                        && title.getRight() > row.getChildAt(2).getLeft())
                    throw new AssertionError("status overlap " + id);
            }
            // Verify original Pro 3 6-flag language bar
            ViewGroup langRow = (ViewGroup) find("setting_language_bar");
            if (langRow == null || langRow.getChildCount() < 2
                    || !(langRow.getChildAt(0) instanceof ViewGroup)
                    || ((ViewGroup) langRow.getChildAt(0)).getChildCount() != 6) {
                throw new AssertionError("missing 6-flag language bar");
            }
            ViewGroup flags = (ViewGroup) langRow.getChildAt(0);
            for (int i = 0; i < 6; i++) {
                if (!hasLeadingDrawable(flags.getChildAt(i))) {
                    throw new AssertionError("missing flag " + i);
                }
            }
            return null;
        });
        report.append("PASS navigation icons and text inset\n");
    }

    // Inflate the real preview detached. No picker, backup controller or file writes.
    private void checkPreparingPreview() throws Exception {
        ui(() -> {
            String pkg = "com.smartisanos.launcher.theme.";
            Class<?> host = Class.forName(pkg + "MaintainedLauncherSettingsHost");
            java.lang.reflect.Method create = host.getDeclaredMethod("createSettingsContext",
                    android.content.Context.class);
            create.setAccessible(true);
            android.content.Context context = (android.content.Context) create.invoke(null, activity);
            android.content.res.Resources res = context.getResources();
            java.lang.reflect.Method inflate = host.getDeclaredMethod("inflate", Activity.class,
                    context.getClass(), String.class);
            inflate.setAccessible(true);
            View page = (View) inflate.invoke(null, activity, context, "setting_backup_restore_preview");
            String backup = "com.smartisanos.launcher.backup.";
            java.lang.reflect.Method bind = Class.forName(pkg + "BackupPreviewPage").getDeclaredMethod(
                    "bind", Activity.class, android.content.res.Resources.class, View.class,
                    Class.forName(backup + "BackupArchiveReader$ValidatedBackup"),
                    Class.forName(backup + "RestoreMergePlanner$Plan"), boolean.class);
            bind.setAccessible(true);
            bind.invoke(null, activity, res, page, null, null, true);
            String home = "com.smartisanos.home";
            TextView tips = page.findViewById(res.getIdentifier("restore_preview_tips", "id", home));
            if (!res.getString(res.getIdentifier("backup_preview_preparing", "string", home))
                    .contentEquals(tips.getText())) throw new AssertionError("preparing text");
            for (String id : new String[]{"preview_preserved_count", "preview_preserved_shortcut_count",
                    "preview_missing_app_count", "preview_missing_icon_pack_count", "preview_missing_theme_count"})
                if (page.findViewById(res.getIdentifier(id, "id", home)).getVisibility() != View.GONE)
                    throw new AssertionError("restore row visible " + id);
            return null;
        });
        report.append("PASS detached backup preview\n");
    }

    private void capturePage(String name, View page) throws Exception {
        android.graphics.Bitmap bitmap = ui(() -> {
            float scale = 420f / page.getWidth();
            android.graphics.Bitmap image = android.graphics.Bitmap.createBitmap(420,
                    Math.max(1, Math.round(page.getHeight() * scale)), android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(image);
            canvas.drawColor(0xffefefef);
            canvas.scale(scale, scale);
            page.draw(canvas);
            return image;
        });
        try (java.io.FileOutputStream output = openFileOutput(name + ".png", MODE_PRIVATE)) {
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output);
        } finally {
            bitmap.recycle();
        }
    }

    private void checkPages() throws Exception {
        checkNavigationIcons();
        if (language == 0) capturePage("home-large", ui(() -> mainScroll().getChildAt(0)));
        checkPreparingPreview();
        boolean checkedNight = false;
        for (String[] route : new String[][] {
                {"setting_one_hand_mode", "ONE_HAND_MODE"},
                {"item_id_status_bar_compat", "STATUS_BAR_COMPAT"},
                {"item_id_search_vertical_gestures", "SEARCH_VERTICAL_GESTURES"},
                {"setting_battery_optimization", "BACKGROUND_RUNTIME"},
                {"setting_switch_launcher", "DEFAULT_HOME"},
                {"more_check_upgradation", "UPDATE_CHECK"},
                {"item_id_desktop_backup", "DESKTOP_BACKUP"},
                {"item_page_flip_anims", "PAGE_FLIP"},
                {"item_id_launcher_wallpaper", "WALLPAPER"},
                {"setting_ocd_options", "OCD_OPTIONS"},
                {"setting_ocd_options", "OCD_OPTIONS"}}) {
            if (!ui(() -> find(route[0]).getVisibility() == View.VISIBLE)) {
                report.append("hidden ").append(route[0]).append('\n');
                continue;
            }
            int y = ui(() -> mainScroll().getScrollY());
            float initialScale = ui(() -> root().getResources().getConfiguration().fontScale);
            SystemClock.sleep(150);
            click(route[0], route[1]);
            if (language == 0) capturePage(route[1], ui(this::root));
            if ("STATUS_BAR_COMPAT".equals(route[1])) {
                click("item_id_status_bar_extra", "STATUS_BAR_EXTRA_CHOICE");
                ui(() -> {
                    if (!hasVisibleCheckIcon(root())) throw new AssertionError("missing check on STATUS_BAR_EXTRA_CHOICE");
                    View ok = find("btn_ok");
                    if (ok != null && ok.getVisibility() == View.VISIBLE)
                        throw new AssertionError("redundant confirm button on STATUS_BAR_EXTRA_CHOICE");
                    return null;
                });
                ui(() -> { activity.onBackPressed(); return null; });
                await("STATUS_BAR_COMPAT", 0);
                click("item_id_dock_extra", "DOCK_EXTRA_CHOICE");
                ui(() -> {
                    if (!hasVisibleCheckIcon(root())) throw new AssertionError("missing check on DOCK_EXTRA_CHOICE");
                    View ok = find("btn_ok");
                    if (ok != null && ok.getVisibility() == View.VISIBLE)
                        throw new AssertionError("redundant confirm button on DOCK_EXTRA_CHOICE");
                    return null;
                });
                ui(() -> { activity.onBackPressed(); return null; });
                await("STATUS_BAR_COMPAT", 0);
            }
            if ("OCD_OPTIONS".equals(route[1])) {
                if (language == 0 && !checkedNight) {
                    checkedNight = true;
                    UiModeManager mode = getApplicationContext().getSystemService(UiModeManager.class);
                    mode.setApplicationNightMode(UiModeManager.MODE_NIGHT_YES);
                    await("OCD_OPTIONS", Configuration.UI_MODE_NIGHT_YES);
                    capturePage("ocd-night", ui(this::root));
                    mode.setApplicationNightMode(UiModeManager.MODE_NIGHT_NO);
                    await("OCD_OPTIONS", Configuration.UI_MODE_NIGHT_NO);
                }
                toggleLocal("item_id_theme_auto_fallback", "launcher_theme_auto_fallback", true);
                toggleLocal("item_id_unlock_wait_for_focus", "launcher_unlock_wait_for_focus", false);
            }
            ui(() -> { activity.onBackPressed(); return null; });
            await("MAIN", 0);
            checkMainLinks();
            ui(() -> {
                ScrollView scroll = mainScroll();
                View child = scroll.getChildAt(0);
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
                int limit = Math.max(0, child.getHeight() + lp.topMargin + lp.bottomMargin
                        + scroll.getPaddingTop() + scroll.getPaddingBottom() - scroll.getHeight());
                float scale = root().getResources().getConfiguration().fontScale;
                int expected = initialScale == scale ? y : Math.min(y, limit);
                report.append("scroll ").append(y).append(" -> ").append(scroll.getScrollY())
                        .append(" max=").append(limit).append(" scale=").append(initialScale)
                        .append(" -> ").append(scale).append("\n");
                if (scroll.getScrollY() != expected) throw new AssertionError("scroll " + route[0]);
                return null;
            });
            report.append("PASS ").append(route[1]).append('\n');
        }
    }

    private void toggleLocal(String id, String key, boolean fallback) throws Exception {
        ui(() -> {
            android.content.SharedPreferences prefs = getSharedPreferences("launcher_settings", 0);
            boolean before = prefs.getBoolean(key, fallback);
            View row = find(id);
            View button = (View) row.getClass().getMethod("getSwitch").invoke(row);
            android.widget.Checkable checked = (android.widget.Checkable) button;
            if (checked.isChecked() != before) throw new AssertionError("initial state " + id);
            int[] changes = {0};
            android.content.SharedPreferences.OnSharedPreferenceChangeListener observer =
                    (p, name) -> { if (key.equals(name)) changes[0]++; };
            prefs.registerOnSharedPreferenceChangeListener(observer);
            try {
                long at = SystemClock.uptimeMillis();
                if (!row.getBackground().getClass().getName().endsWith("$StockCard"))
                    throw new AssertionError("missing stock card " + id);
                float density = button.getResources().getDisplayMetrics().density;
                if (Math.abs(button.getMeasuredWidth() - 66 * density) > 2)
                    throw new AssertionError("switch width " + button.getMeasuredWidth());
                for (int action : new int[]{0, 3, 0, 1}) {
                    android.view.MotionEvent event = android.view.MotionEvent.obtain(at, at, action, 1, 1, 0);
                    try { button.dispatchTouchEvent(event); } finally { event.recycle(); }
                    if (button.isPressed() != (action == 0)) throw new AssertionError("press " + action);
                    if (action == 3 && (changes[0] != 0 || checked.isChecked() != before))
                        throw new AssertionError("cancel changed " + id);
                }
                if (changes[0] != 1 || prefs.getBoolean(key, fallback) == before || checked.isChecked() == before)
                    throw new AssertionError("toggle " + id + " changes=" + changes[0]);
            } finally {
                prefs.unregisterOnSharedPreferenceChangeListener(observer);
            }
            return null;
        });
    }

    private void runScenario() {
        try {
            scenario(languages[language], new String[]{"关于我们", "關於我們", "About"}[language]);
            if (activity.getIntent().getBooleanExtra("pages", false)) checkPages();
            report.append("PASS About host");
        } catch (Throwable error) {
            android.util.Log.e("AboutHostProbe", "Failure at " + stage, error);
            report.append("FAILED " + stage + " " + error);
        }
        try (PrintStream out = new PrintStream(openFileOutput("host" + language + ".txt", MODE_PRIVATE))) {
            out.println(report);
        } catch (java.io.IOException e) { throw new IllegalStateException(e); }
        main.post(activity::finish);
    }
}
