package com.smartisanos.launcher.theme;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.Context;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.StateSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

/** Retains the original widget styles so color changes never replace a settings view. */
final class SettingsAppearance {
    private static final int STYLE_TAG = 0x7e010101;
    private static final int PALETTE_TAG = 0x7e010102;
    private static final ColorFilter DARK_SURFACE = new ColorMatrixColorFilter(new float[] {
            -.17f, 0, 0, 0, 75,
            0, -.17f, 0, 0, 75,
            0, 0, -.17f, 0, 79,
            0, 0, 0, 1, 0
    });
    private static final ColorFilter DARK_BACKUP_ACTION = new ColorMatrixColorFilter(new float[] {
            .096f, .188f, .036f, 0, 5,
            .096f, .188f, .036f, 0, 11,
            .096f, .188f, .036f, 0, 24,
            0, 0, 0, 1, 0
    });
    private static final int[][] LABEL_STATES = {
            {-android.R.attr.state_enabled}, {android.R.attr.state_pressed},
            {android.R.attr.state_checked}, {android.R.attr.state_selected},
            {android.R.attr.state_activated}, {android.R.attr.state_focused}, {}
    };

    interface Palette {
        void apply(View view, boolean dark);
    }

    enum Card {
        SINGLE, TOP, MIDDLE, BOTTOM, GRID_TOP_LEFT, GRID_TOP_RIGHT,
        GRID_MIDDLE_LEFT, GRID_MIDDLE_RIGHT, GRID_BOTTOM_LEFT, GRID_BOTTOM_RIGHT,
        GRID_SINGLE_LEFT, GRID_SINGLE_RIGHT, PANEL;

        static Card fromBackground(String name) {
            switch (name) {
                case "selector_setting_sub_item_bg_single":
                case "sub_item_back_ground_single": return SINGLE;
                case "setting_item_up":
                case "sub_item_back_ground_top":
                case "selector_setting_sub_item_bg_top": return TOP;
                case "more_item_middle":
                case "sub_item_back_ground_middle":
                case "selector_setting_sub_item_bg_middle": return MIDDLE;
                case "setting_item_down":
                case "sub_item_back_ground_bottom":
                case "selector_setting_sub_item_bg_bottom": return BOTTOM;
                default: return null;
            }
        }

        static Card grid(int position, int count) {
            boolean left = (position & 1) == 0;
            boolean top = position < 2;
            boolean bottom = position / 2 == (count - 1) / 2;
            if (top && bottom) return left ? GRID_SINGLE_LEFT : GRID_SINGLE_RIGHT;
            if (top) return left ? GRID_TOP_LEFT : GRID_TOP_RIGHT;
            if (bottom) return left ? GRID_BOTTOM_LEFT : GRID_BOTTOM_RIGHT;
            return left ? GRID_MIDDLE_LEFT : GRID_MIDDLE_RIGHT;
        }
    }

    private static final String CARD_TAG_PREFIX = "settings_card:";
    private static final int[] PRESSED = {android.R.attr.state_pressed};

    static float cornerRadius(Context context) {
        return cornerRadius(context.getResources().getDisplayMetrics().density);
    }

    private static float cornerRadius(float density) {
        return 12f * density;
    }

    static boolean applyCard(View view, boolean dark) {
        if (view.getBackground() instanceof CardSurface) {
            ((CardSurface) view.getBackground()).setDark(dark);
            return true;
        }
        Object tag = view.getTag();
        if (!(tag instanceof String) || !((String) tag).startsWith(CARD_TAG_PREFIX)) return false;
        setCard(view, Card.valueOf(((String) tag).substring(CARD_TAG_PREFIX.length())), dark);
        return true;
    }

    static void setCard(View view, Card card, boolean dark) {
        Drawable previous = view.getBackground();
        if (previous instanceof CardSurface && ((CardSurface) previous).card == card) {
            ((CardSurface) previous).setDark(dark);
            return;
        }
        CardSurface surface = new CardSurface(card, view.getResources().getDisplayMetrics().density, dark);
        background(view, surface);
    }

    private static final class CardSurface extends Drawable {
        private static final int[] SHADOW_ALPHAS = {12, 10, 8, 6, 5, 4, 3, 2, 1};
        final Card card;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path outer = new Path();
        private final Path inner = new Path();
        private final Path shadow = new Path();
        private final float radius;
        private final int inset;
        private final float stroke;
        private final float shadowDepth;
        private final boolean grid;
        private boolean dark;

        CardSurface(Card card, float density, boolean dark) {
            this.card = card;
            this.dark = dark;
            grid = card.name().startsWith("GRID_");
            radius = cornerRadius(density);
            inset = grid ? 0 : Math.round(12 * density);
            stroke = Math.max(1, Math.round(.5f * density));
            shadowDepth = 2.75f * density;
        }

        void setDark(boolean dark) {
            if (this.dark == dark) return;
            this.dark = dark;
            onBoundsChange(getBounds());
            invalidateSelf();
        }

        @Override protected void onBoundsChange(Rect bounds) {
            boolean top = card != Card.MIDDLE && card != Card.BOTTOM
                    && (!grid || card.name().contains("_TOP_") || card.name().contains("_SINGLE_"));
            boolean bottom = card != Card.MIDDLE && card != Card.TOP
                    && (!grid || card.name().contains("_BOTTOM_") || card.name().contains("_SINGLE_"));
            boolean left = !grid || card.name().endsWith("_LEFT");
            boolean right = !grid || card.name().endsWith("_RIGHT");
            RectF box = new RectF(bounds.left + inset, bounds.top, bounds.right - inset, bounds.bottom);
            shadow.reset();
            if (!dark && bottom && box.height() > shadowDepth + stroke) {
                box.bottom -= shadowDepth;
                // Keep the original 1.5.8-style clean bottom-only drop shadow along lower contour.
                RectF lowerEdge = new RectF(box.left, Math.max(box.top, box.bottom - radius - 1),
                        box.right, box.bottom);
                addShape(shadow, lowerEdge, radius, false, true, left, right);
            }
            outer.reset();
            addShape(outer, box, radius, top, bottom, left, right);
            box.set(box.left + stroke, box.top + (top ? stroke : 0),
                    box.right - (grid && left ? 0 : stroke), box.bottom - stroke);
            inner.reset();
            addShape(inner, box, Math.max(0, radius - stroke), top, bottom, left, right);
        }

        private static void addShape(Path path, RectF box, float r, boolean top, boolean bottom,
                                     boolean left, boolean right) {
            if (box.isEmpty()) return;
            float tl = top && left ? r : 0, tr = top && right ? r : 0;
            float br = bottom && right ? r : 0, bl = bottom && left ? r : 0;
            path.addRoundRect(box, new float[]{tl, tl, tr, tr, br, br, bl, bl}, Path.Direction.CW);
        }

        @Override public void draw(Canvas canvas) {
            boolean pressed = StateSet.stateSetMatches(PRESSED, getState());
            if (!shadow.isEmpty()) {
                int save = canvas.save();
                float step = shadowDepth / SHADOW_ALPHAS.length;
                for (int alpha : SHADOW_ALPHAS) {
                    canvas.translate(0, step);
                    paint.setColor(alpha << 24);
                    canvas.drawPath(shadow, paint);
                }
                canvas.restoreToCount(save);
            }
            int border = dark ? 0xff333338 : 0xffdedee1;
            int fill = dark ? (pressed ? 0xff2a2a30 : 0xff202024)
                    : (pressed ? 0xffedf1fa : grid ? 0xfffafafa : Color.WHITE);
            paint.setColor(border);
            canvas.drawPath(outer, paint);
            paint.setColor(fill);
            canvas.drawPath(inner, paint);
        }

        @Override public boolean isStateful() { return true; }
        @Override protected boolean onStateChange(int[] state) { invalidateSelf(); return true; }
        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter filter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private final Drawable background;
    private final int left, top, right, bottom;
    private final int minimumWidth, minimumHeight;
    private final ColorStateList text, hint;
    private final Drawable divider;
    private final int dividerHeight;
    private ColorFilter backgroundFilter;
    private boolean backgroundTinted;

    private SettingsAppearance(View view) {
        background = view.getBackground();
        left = view.getPaddingLeft();
        top = view.getPaddingTop();
        right = view.getPaddingRight();
        bottom = view.getPaddingBottom();
        minimumWidth = view.getMinimumWidth();
        minimumHeight = view.getMinimumHeight();
        TextView label = view instanceof TextView ? (TextView) view : null;
        text = label == null ? null : label.getTextColors();
        hint = label == null ? null : label.getHintTextColors();
        ListView list = view instanceof ListView ? (ListView) view : null;
        divider = list == null ? null : list.getDivider();
        dividerHeight = list == null ? 0 : list.getDividerHeight();
    }

    static void remember(View view) {
        if (view != null && view.getTag(STYLE_TAG) == null) {
            view.setTag(STYLE_TAG, new SettingsAppearance(view));
        }
    }

    static void restore(View view) {
        SettingsAppearance style = (SettingsAppearance) view.getTag(STYLE_TAG);
        if (style == null) return;
        if (style.backgroundTinted) style.background.setColorFilter(style.backgroundFilter);
        if (view.getBackground() != style.background) {
            view.setBackground(style.background);
            view.setPadding(style.left, style.top, style.right, style.bottom);
            view.setMinimumWidth(style.minimumWidth);
            view.setMinimumHeight(style.minimumHeight);
        }
        if (view instanceof TextView) {
            TextView label = (TextView) view;
            if (style.text != null) label.setTextColor(style.text);
            if (style.hint != null) label.setHintTextColor(style.hint);
        }
        if (view instanceof ListView) {
            ListView list = (ListView) view;
            list.setDivider(style.divider);
            list.setDividerHeight(style.dividerHeight);
        }
        view.setTag(STYLE_TAG, null);
    }

    static void bind(View view, Palette palette, boolean dark) {
        view.setTag(PALETTE_TAG, palette);
        palette.apply(view, dark);
    }

    static boolean applyBound(View view, boolean dark) {
        Palette palette = (Palette) view.getTag(PALETTE_TAG);
        if (palette == null) return false;
        palette.apply(view, dark);
        return true;
    }

    static void darkenSurface(View view) {
        filterSurface(view, DARK_SURFACE);
    }

    static void applyBackupButtonColor(View view, boolean dark) {
        if (dark) filterSurface(view, DARK_BACKUP_ACTION);
        else restore(view);
    }

    private static void filterSurface(View view, ColorFilter filter) {
        Drawable drawable = view.getBackground();
        if (drawable == null) return;
        remember(view);
        SettingsAppearance style = (SettingsAppearance) view.getTag(STYLE_TAG);
        if (drawable == style.background && !style.backgroundTinted) {
            style.backgroundFilter = drawable.getColorFilter();
            style.backgroundTinted = true;
        }
        drawable.mutate().setColorFilter(filter);
        view.invalidate();
    }

    static void darken(Drawable drawable) {
        if (drawable != null) drawable.mutate().setColorFilter(DARK_SURFACE);
    }

    static void darkenLabel(TextView label) {
        SettingsAppearance style = (SettingsAppearance) label.getTag(STYLE_TAG);
        if (style == null || style.text == null) return;
        label.setTextColor(darkLabelColors(style.text, false));
        if (style.hint != null && label.getHint() != null) {
            label.setHintTextColor(darkLabelColors(style.hint, true));
        }
    }

    private static ColorStateList darkLabelColors(ColorStateList source, boolean hint) {
        if (!source.isStateful()) return ColorStateList.valueOf(darkLabel(source.getDefaultColor(), hint, false));
        int[] colors = new int[LABEL_STATES.length];
        for (int i = 0; i < colors.length; i++) {
            int[] spec = LABEL_STATES[i];
            int color = i == 0 ? source.getColorForState(spec, source.getDefaultColor())
                    : spec.length == 0 ? source.getDefaultColor()
                    : source.getColorForState(new int[]{android.R.attr.state_enabled, spec[0]},
                            source.getDefaultColor());
            colors[i] = darkLabel(color, hint, i == 0);
        }
        return new ColorStateList(LABEL_STATES, colors);
    }

    private static int darkLabel(int color, boolean hint, boolean disabled) {
        int red = Color.red(color), green = Color.green(color), blue = Color.blue(color);
        int shade = (red * 299 + green * 587 + blue * 114) / 1000;
        int rgb;
        if (hint) rgb = 0x9a9aa4;
        else if (blue - red > 28 && blue > 100) rgb = 0x92b1ff;
        else if (Math.max(red, Math.max(green, blue)) - Math.min(red, Math.min(green, blue)) > 40) {
            rgb = color & 0x00ffffff;
        } else if (shade >= 235) {
            rgb = 0xeaeaf0;
        } else {
            int level = Math.max(153, 245 - shade / 2);
            rgb = Color.rgb(level, level, Math.min(255, level + 5)) & 0x00ffffff;
        }
        int alpha = Color.alpha(color);
        if (!disabled && alpha > 0) alpha = Math.max(176, alpha);
        return (alpha << 24) | rgb;
    }

    static void background(View view, Drawable drawable) {
        int left = view.getPaddingLeft(), top = view.getPaddingTop(),
                right = view.getPaddingRight(), bottom = view.getPaddingBottom();
        Drawable previous = view.getBackground();
        if (previous != null) {
            view.setMinimumWidth(Math.max(view.getMinimumWidth(), previous.getMinimumWidth()));
            view.setMinimumHeight(Math.max(view.getMinimumHeight(), previous.getMinimumHeight()));
        }
        view.setBackground(drawable);
        view.setPadding(left, top, right, bottom);
    }

    static Drawable resource(Resources resources, int id) {
        return id == 0 ? null : resources.getDrawable(id);
    }
}
