package test.about;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.Map;

/** Runs inside a disposable, unprivileged test APK. Never use the Launcher data directory. */
public final class Page extends Activity {
    private static final String HOST = "com.smartisanos.launcher.theme.";
    private static final String[] LANG = {"zh-CN", "zh-TW", "en"};
    private static int index;
    private int count, overflow;
    private String title;
    private boolean found;

    @Override protected void attachBaseContext(Context base) {
        Configuration c = new Configuration(base.getResources().getConfiguration());
        c.fontScale = (index & 2) == 0 ? 1f : 1.5f;
        c.uiMode = (c.uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                | ((index & 1) == 0 ? Configuration.UI_MODE_NIGHT_NO : Configuration.UI_MODE_NIGHT_YES);
        super.attachBaseContext(base.createConfigurationContext(c));
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) { return true; }

    private void inspect(View v) {
        if (v.getVisibility() != View.VISIBLE) return;
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            if (t.getText().length() > 0) {
                count++;
                if (title.contentEquals(t.getText())) found = true;
                if (t.getWidth() == 0 || t.getHeight() == 0 || t.getLayout() == null
                        || t.getLayout().getHeight() > t.getHeight() - t.getCompoundPaddingTop()
                        - t.getCompoundPaddingBottom() + 1) overflow++;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            if (g instanceof android.widget.RelativeLayout && g.getChildCount() == 2
                    && g.getChildAt(0) instanceof TextView && g.getChildAt(1) instanceof TextView) {
                View left = g.getChildAt(0), right = g.getChildAt(1);
                if (left.getBottom() > right.getTop() && right.getBottom() > left.getTop()
                        && left.getRight() > right.getLeft() && right.getRight() > left.getLeft())
                    throw new AssertionError("overlapping labels in " + v.getResources().getResourceEntryName(v.getId()));
            }
            for (int i = 0; i < g.getChildCount(); i++) inspect(g.getChildAt(i));
        }
    }

    private void fail(Throwable t) {
        android.util.Log.e("AboutMatrix", "failed case " + index, t);
        finish();
    }

    private static int labelStart(View page, String name) {
        int id = page.getResources().getIdentifier(name, "id", "com.smartisanos.home");
        ViewGroup row = page.findViewById(id);
        TextView label = (TextView) row.getChildAt(0);
        return row.getLeft() + label.getLeft() + label.getCompoundPaddingLeft();
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        try {
            if (index >= 12) throw new AssertionError("unexpected recreation");
            String lang = LANG[index / 4];
            android.content.SharedPreferences prefs = getSharedPreferences("launcher_settings", MODE_PRIVATE);
            prefs.edit().putString("settings_language_override", lang).commit();
            Map<String, ?> before = prefs.getAll();
            Class<?> host = Class.forName(HOST + "MaintainedLauncherSettingsHost");
            Method show = host.getDeclaredMethod("showAboutPage", Activity.class, boolean.class);
            show.setAccessible(true);
            show.invoke(null, this, true);
            ViewGroup content = findViewById(android.R.id.content);
            View page = content.getChildAt(0);
            if (page == null) throw new AssertionError("fallback dialog");
            page.post(() -> {
                try {
                    android.content.res.Resources res = page.getResources();
                    String pkg = "com.smartisanos.home";
                    title = res.getString(res.getIdentifier("setting_about_us", "string", pkg));
                    ScrollView scroll = page.findViewById(res.getIdentifier("about_us_scrollview", "id", pkg));
                    View header = page.findViewById(res.getIdentifier("view_title", "id", pkg));
                    if (header == null || header.getBottom() > scroll.getTop())
                        throw new AssertionError("title overlaps scroll area");
                    View body = scroll.getChildAt(0);
                    inspect(page);
                    int start = labelStart(page, "setting_follow_website");
                    if (labelStart(page, "setting_follow_weixin") != start
                            || labelStart(page, "setting_follow_weibo") != start)
                        throw new AssertionError("unaligned row labels");
                    Configuration c = res.getConfiguration();
                    boolean night = (c.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                    String expected = new String[]{"关于我们", "關於我們", "About"}[index / 4];
                    if (!expected.equals(title) || !found || count < 6 || overflow != 0 || !prefs.getAll().equals(before)
                            || !c.locale.toLanguageTag().startsWith(lang)
                            || night != ((index & 1) != 0) || c.fontScale != ((index & 2) == 0 ? 1f : 1.5f))
                        throw new AssertionError("configuration, title or prefs " + c.locale + " " + night
                                + " " + c.fontScale + " " + found + " " + count + " " + prefs.getAll().equals(before));
                    Bitmap bmp = Bitmap.createBitmap(page.getWidth(), scroll.getTop() + body.getHeight(),
                            Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(bmp);
                    canvas.save();
                    canvas.clipRect(0, 0, page.getWidth(), scroll.getTop());
                    page.draw(canvas);
                    canvas.restore();
                    canvas.save();
                    canvas.clipRect(0, scroll.getTop(), bmp.getWidth(), bmp.getHeight());
                    android.graphics.drawable.Drawable background = page.getBackground();
                    if (background != null) {
                        android.graphics.Rect bounds = background.copyBounds();
                        background.setBounds(0, 0, bmp.getWidth(), bmp.getHeight());
                        background.draw(canvas);
                        background.setBounds(bounds);
                    }
                    canvas.restore();
                    canvas.translate(scroll.getLeft(), scroll.getTop());
                    body.draw(canvas);
                    try (FileOutputStream out = openFileOutput(index + ".png", MODE_PRIVATE)) {
                        bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
                    }
                    bmp.recycle();
                    String result = index + " " + lang + " night=" + night + " scale="
                            + c.fontScale + " titlePx=" + header.getHeight() + " height=" + body.getHeight()
                            + " text=" + count + " overflow=" + overflow;
                    try (PrintStream out = new PrintStream(openFileOutput("results.txt",
                            index == 0 ? MODE_PRIVATE : MODE_APPEND))) {
                        out.println(result);
                    }
                    android.util.Log.i("AboutMatrix", result);
                    if (++index < 12) recreate();
                    else { android.util.Log.i("AboutMatrix", "DONE"); finish(); }
                } catch (Throwable t) { fail(t); }
            });
        } catch (Throwable t) { fail(t); }
    }
}
