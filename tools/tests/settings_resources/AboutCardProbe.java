import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Looper;
import android.util.DisplayMetrics;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

/** Shell-only check against the candidate APK classes and its extracted settings resources. */
public final class AboutCardProbe {
    private static final String PKG = "com.smartisanos.home";

    private static Object get(Object card, String key) throws Exception {
        Field field = card.getClass().getDeclaredField(key);
        field.setAccessible(true);
        return field.get(card);
    }

    public static void main(String[] args) throws Exception {
        Looper.prepareMainLooper();
        AssetManager assets = AssetManager.class.newInstance();
        if ((int) AssetManager.class.getMethod("addAssetPath", String.class).invoke(assets, args[0]) == 0)
            throw new AssertionError("resource path");
        Class<?> host = Class.forName("com.smartisanos.launcher.theme.AboutReadOnlyCards");
        Field flag = host.getDeclaredField("ENABLED");
        flag.setAccessible(true);
        String presentation = flag.getBoolean(null) ? "trial" : "legacy";
        if (args.length != 2 || !presentation.equals(args[1]))
            throw new AssertionError("Unexpected compiled About presentation: " + presentation);
        Method card = host.getDeclaredMethod("card", Resources.class, int.class, int.class);
        card.setAccessible(true);
        Method darken = Class.forName("com.smartisanos.launcher.theme.SettingsAppearance")
                .getDeclaredMethod("darken", Drawable.class);
        darken.setAccessible(true);
        int cases = 0;
        for (int dpi : new int[] {160, 320, 480, 525}) {
            for (String language : new String[] {"zh-CN", "zh-TW", "en-US"}) {
                for (float scale : new float[] {1f, 1.5f}) {
                    Configuration config = new Configuration();
                    config.setToDefaults();
                    config.setLocale(Locale.forLanguageTag(language));
                    config.fontScale = scale;
                    config.densityDpi = dpi;
                    DisplayMetrics metrics = new DisplayMetrics();
                    metrics.setToDefaults();
                    metrics.densityDpi = dpi;
                    metrics.density = dpi / 160f;
                    metrics.scaledDensity = metrics.density * scale;
                    Resources res = new Resources(assets, metrics, config);
                    for (String name : new String[] {"setting_about_us", "sponsor_title", "sponsor_thanks"}) {
                        String text = res.getString(res.getIdentifier(name, "string", PKG));
                        if (text.trim().length() == 0) throw new AssertionError(name);
                    }
                    int faceId = res.getIdentifier("zz_pro3_about_surface", "drawable", PKG);
                    int shadowId = res.getIdentifier("zz_pro3_about_shadow", "drawable", PKG);
                    int side = Math.round(12 * metrics.density);
                    Object c = card.invoke(null, res, faceId, shadowId);
                    if (c == null) throw new AssertionError("missing NinePatch");
                    LayerDrawable layers = (LayerDrawable) get(c, "layers");
                    Drawable face = (Drawable) get(c, "face");
                    int width = Math.round(360 * metrics.density);
                    int height = Math.round(140 * metrics.density);
                    layers.setBounds(0, 0, width, height);
                    Rect bounds = face.getBounds();
                    if (bounds.left != side || width - bounds.right != side || bounds.top <= 0
                            || bounds.bottom >= height) throw new AssertionError(bounds);
                    Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(image);
                    for (boolean dark : new boolean[] {false, true, false}) {
                        if (dark) darken.invoke(null, face);
                        else face.clearColorFilter();
                        image.eraseColor(0);
                        layers.draw(canvas);
                        int center = image.getPixel(width / 2, height / 2);
                        if (Color.alpha(center) != 255 || (Color.red(center) < 128) != dark)
                            throw new AssertionError(Integer.toHexString(center));
                        if (Color.alpha(image.getPixel(width / 2, bounds.bottom + 1)) == 0)
                            throw new AssertionError("shadow clipped");
                        cases++;
                    }
                    image.recycle();
                }
            }
        }
        System.out.println("PASS AboutCardProbe draws=" + cases + " presentation=" + presentation);
    }
}
