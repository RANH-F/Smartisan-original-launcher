package com.smartisanos.launcher.theme;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.NinePatchDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.smartisanos.home.settings.SponsorNoteTextView;
import com.smartisanos.home.settings.icons.IconBitmapDecoder;

import java.lang.ref.WeakReference;

/** Both presentations share one binding point. The host still owns navigation. */
final class AboutReadOnlyCards {
    static final boolean ENABLED = SettingsAppearance.PRO3_PREVIEW;
    private static WeakReference<Bitmap> sCachedLogoBitmap;
    private static int sCachedLogoArtId;
    private static int sCachedLogoDensityDpi;

    private AboutReadOnlyCards() {}

    static void bind(Resources res, View root, View logo, boolean dark) {
        if (!(logo instanceof ImageView)) return;
        ImageView image = (ImageView) logo;
        int artId = MaintainedLauncherSettingsHost.drawable(res, "about_logo_dark");
        Drawable art = loadAboutLogo(res, artId);
        if (artId != 0) image.setImageDrawable(art);
        if (ENABLED && art != null && bindTrial(res, root, image, dark)) return;

        SettingsAppearance.bind(image, new SettingsAppearance.Palette() {
            @Override public void apply(View view, boolean night) {
                SettingsAppearance.setCard(view, SettingsAppearance.Card.SINGLE, night);
            }
        }, dark);
    }

    private static Drawable loadAboutLogo(Resources res, int artId) {
        if (artId == 0) return null;
        int dpi = res.getDisplayMetrics().densityDpi;
        if (artId == sCachedLogoArtId && dpi == sCachedLogoDensityDpi && sCachedLogoBitmap != null) {
            Bitmap cached = sCachedLogoBitmap.get();
            if (cached != null && !cached.isRecycled()) {
                return new BitmapDrawable(res, cached);
            }
        }
        Drawable loaded = IconBitmapDecoder.loadResourceDrawablePreservingPixels(res, artId);
        if (loaded instanceof BitmapDrawable) {
            Bitmap bmp = ((BitmapDrawable) loaded).getBitmap();
            if (bmp != null && !bmp.isRecycled()) {
                sCachedLogoArtId = artId;
                sCachedLogoDensityDpi = dpi;
                sCachedLogoBitmap = new WeakReference<Bitmap>(bmp);
            }
        }
        return loaded;
    }

    private static boolean bindTrial(Resources res, View root, ImageView image, boolean dark) {
        if (!(image.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return false;
        View note = root.findViewWithTag("about_sponsor_note");
        if (!(note instanceof SponsorNoteTextView) || !(note.getParent() instanceof ViewGroup)) return false;
        View credits = (View) note.getParent();
        int faceId = MaintainedLauncherSettingsHost.drawable(res, "zz_pro3_about_surface");
        int shadowId = MaintainedLauncherSettingsHost.drawable(res, "zz_pro3_about_shadow");
        if (faceId == 0 || shadowId == 0) return false;

        // Check all assets before touching the old layout. A stale archive can still use it.
        Card header = card(res, faceId, shadowId);
        Card footer = card(res, faceId, shadowId);
        if (header == null || footer == null) return false;

        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) image.getLayoutParams();
        margins.topMargin = 0;
        // The next child is the existing empty group spacer. Let it contain the shadow.
        margins.bottomMargin = -header.padding.bottom;
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setPadding(header.side, header.padding.top, header.side, header.padding.bottom);
        SettingsAppearance.bind(image, header, dark);

        // Preserve the original ruled text, including its font scaling and wrapping.
        credits.setPadding(credits.getPaddingLeft(), footer.side + footer.padding.top,
                credits.getPaddingRight(), footer.side + footer.padding.bottom);
        SettingsAppearance.bind(credits, footer, dark);
        return true;
    }

    private static Card card(Resources res, int faceId, int shadowId) {
        Drawable face = SettingsAppearance.resource(res, faceId);
        Drawable shadow = SettingsAppearance.resource(res, shadowId);
        if (!(face instanceof NinePatchDrawable) || !(shadow instanceof NinePatchDrawable)) return null;
        return new Card(face.mutate(), shadow.mutate(), Math.round(12 * res.getDisplayMetrics().density));
    }

    private static final class Card implements SettingsAppearance.Palette {
        final Rect padding = new Rect();
        final int side;
        final Drawable face;
        final LayerDrawable layers;

        Card(Drawable face, Drawable shadow, int side) {
            this.face = face;
            this.side = side;
            shadow.getPadding(padding);
            layers = new LayerDrawable(new Drawable[] {shadow, face});
            // Keep the visible surface at 12 dp while leaving room for the original shadow.
            layers.setPaddingMode(LayerDrawable.PADDING_MODE_STACK);
            layers.setLayerInset(0, side - padding.left, 0, side - padding.right, 0);
            layers.setLayerInset(1, side, padding.top, side, padding.bottom);
        }

        @Override public void apply(View view, boolean dark) {
            if (dark) SettingsAppearance.darken(face);
            else face.clearColorFilter();
            if (view.getBackground() != layers) SettingsAppearance.background(view, layers);
        }
    }
}
