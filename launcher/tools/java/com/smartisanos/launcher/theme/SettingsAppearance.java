package com.smartisanos.launcher.theme;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.widget.AbsListView;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ScrollView;
import com.smartisanos.home.settings.SettingItemTextVertical;
import com.smartisanos.launcher.quicksearch.ui.OriginalSearchBarCompat;
import com.smartisanos.home.widget.sys.Title;
import smartisanos.widget.SwitchEx;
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
import android.graphics.drawable.NinePatchDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.StateSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

/**
 * Retains the original widget styles so color changes never replace a settings
 * view.
 */
final class SettingsAppearance {
    // Presentation-only rollback. The original views, IDs and back actions stay in
    // place.
    static final boolean PRO3_PREVIEW = true;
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
    private static final ColorFilter DARK_ICON_FRAME = new ColorMatrixColorFilter(new float[] {
            0, 0, 0, 0, 228,
            0, 0, 0, 0, 228,
            0, 0, 0, 0, 236,
            0, 0, 0, 1.8f, 0
    });
    private static final int[][] LABEL_STATES = {
            { -android.R.attr.state_enabled }, { android.R.attr.state_pressed },
            { android.R.attr.state_checked }, { android.R.attr.state_selected },
            { android.R.attr.state_activated }, { android.R.attr.state_focused }, {}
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
                case "sub_item_back_ground_single":
                    return SINGLE;
                case "setting_item_up":
                case "sub_item_back_ground_top":
                case "selector_setting_sub_item_bg_top":
                    return TOP;
                case "more_item_middle":
                case "sub_item_back_ground_middle":
                case "selector_setting_sub_item_bg_middle":
                    return MIDDLE;
                case "setting_item_down":
                case "sub_item_back_ground_bottom":
                case "selector_setting_sub_item_bg_bottom":
                    return BOTTOM;
                default:
                    return null;
            }
        }

        static Card grid(int position, int count) {
            boolean left = (position & 1) == 0;
            boolean top = position < 2;
            boolean bottom = position / 2 == (count - 1) / 2;
            if (top && bottom)
                return left ? GRID_SINGLE_LEFT : GRID_SINGLE_RIGHT;
            if (top)
                return left ? GRID_TOP_LEFT : GRID_TOP_RIGHT;
            if (bottom)
                return left ? GRID_BOTTOM_LEFT : GRID_BOTTOM_RIGHT;
            return left ? GRID_MIDDLE_LEFT : GRID_MIDDLE_RIGHT;
        }
    }

    private static final String CARD_TAG_PREFIX = "settings_card:";
    private static final int[] PRESSED = { android.R.attr.state_pressed };

    static float cornerRadius(Context context) {
        return cornerRadius(context.getResources().getDisplayMetrics().density);
    }

    private static float cornerRadius(float density) {
        return 12f * density;
    }

    static boolean applyCard(View view, boolean dark) {
        return applyCard(view, null, dark);
    }

    static boolean applyCard(View view, Resources resources, boolean dark) {
        if (view.getBackground() instanceof StockCard) {
            ((StockCard) view.getBackground()).setDark(dark);
            return true;
        }
        if (view.getBackground() instanceof CardSurface) {
            Card existing = ((CardSurface) view.getBackground()).card;
            if (PRO3_PREVIEW) {
                setCard(view, resources, existing, dark);
                return true;
            }
            ((CardSurface) view.getBackground()).setDark(dark);
            return true;
        }
        Object tag = view.getTag();
        if (!(tag instanceof String) || !((String) tag).startsWith(CARD_TAG_PREFIX))
            return false;
        setCard(view, resources, Card.valueOf(((String) tag).substring(CARD_TAG_PREFIX.length())), dark);
        return true;
    }

    static void setCard(View view, Card card, boolean dark) {
        setCard(view, null, card, dark);
    }

    static void setCard(View view, Resources resources, Card card, boolean dark) {
        Drawable previous = view.getBackground();
        if (previous instanceof StockCard && ((StockCard) previous).card == card) {
            ((StockCard) previous).setDark(dark);
            return;
        }
        if (PRO3_PREVIEW) {
            Resources cardRes = resources != null ? resources : view.getResources();
            StockCard stock = StockCard.create(cardRes, card, dark);
            if (stock == null && view.getContext() != null) {
                try {
                    Resources fallbackRes = MaintainedLauncherSettingsHost.settingsResources(view.getContext());
                    if (fallbackRes != null && fallbackRes != cardRes) {
                        stock = StockCard.create(fallbackRes, card, dark);
                    }
                } catch (Throwable ignored) {
                }
            }
            if (stock != null) {
                background(view, stock);
                ensureShadowUnclipped(view);
                // The old selector's intrinsic size was the only height on wrap-content rows.
                ViewGroup.LayoutParams lp = view.getLayoutParams();
                if (lp != null && lp.height == ViewGroup.LayoutParams.WRAP_CONTENT
                        && (view instanceof com.smartisanos.home.settings.SettingItemSwitch
                                || (view instanceof android.widget.RelativeLayout
                                        && view.getTag() instanceof String
                                        && ((String) view.getTag()).startsWith(CARD_TAG_PREFIX)))) {
                    int height = view instanceof com.smartisanos.home.settings.SettingItemTextVertical ? 68 : 60;
                    view.setMinimumHeight(Math.round(height * view.getResources().getDisplayMetrics().density));
                }
                return;
            }
        }
        if (previous instanceof CardSurface && ((CardSurface) previous).card == card) {
            ((CardSurface) previous).setDark(dark);
            return;
        }
        // Non-settings contexts and old embedded archives lack the stock assets.
        CardSurface surface = new CardSurface(card, view.getResources().getDisplayMetrics().density, dark);
        background(view, surface);
    }

    private static void ensureShadowUnclipped(View view) {
        android.view.ViewParent p = view.getParent();
        if (p instanceof ViewGroup
                && !(p instanceof AbsListView)
                && !(p instanceof ScrollView)
                && !(p instanceof android.widget.HorizontalScrollView)) {
            ViewGroup parent = (ViewGroup) p;
            if (parent.getFitsSystemWindows()) {
                return;
            }
            parent.setClipChildren(false);
            parent.setClipToPadding(false);
        }
    }

    private static final class StockCard extends LayerDrawable {
        final Card card;
        private final Drawable face;
        private final Drawable pressed;
        private final Drawable shadow;

        static StockCard create(Resources res, Card card, boolean dark) {
            boolean grid = card.name().startsWith("GRID_");
            String shape = card == Card.PANEL ? "single"
                    : card.name().toLowerCase(java.util.Locale.ROOT)
                            .replace("grid_", "").replace("middle", "mid");
            String stem = "zz_pro3_group_list_" + shape;
            Drawable face = patch(res, "single".equals(shape) ? "zz_pro3_about_surface" : stem);
            if (face == null)
                return null;
            Drawable pressed = patch(res, stem + "_pressed");
            if (pressed == null)
                return null;
            Drawable shadow = grid ? null
                    : patch(res, "single".equals(shape) ? "zz_pro3_about_shadow"
                            : "zz_pro3_list_content_item_" + (card == Card.MIDDLE ? "middle" : shape) + "_shadow");
            if (!grid && shadow == null)
                return null;
            return new StockCard(card, face, pressed, shadow, res.getDisplayMetrics().density, dark);
        }

        private static Drawable patch(Resources res, String name) {
            Drawable d = resource(res, MaintainedLauncherSettingsHost.drawable(res, name));
            return d instanceof NinePatchDrawable ? d.mutate() : null;
        }

        private static StateListDrawable states(Drawable face, Drawable pressed) {
            StateListDrawable result = new StateListDrawable();
            result.addState(PRESSED, pressed);
            result.addState(StateSet.WILD_CARD, face);
            return result;
        }

        StockCard(Card card, Drawable face, Drawable pressed, Drawable shadow, float density, boolean dark) {
            super(shadow == null ? new Drawable[] { states(face, pressed) }
                    : new Drawable[] { shadow, states(face, pressed) });
            this.card = card;
            this.face = face;
            this.pressed = pressed;
            this.shadow = shadow;
            setPaddingMode(PADDING_MODE_STACK);
            if (shadow != null) {
                int side = Math.round(12 * density);
                // Keep card face flush with view top/bottom (exact 60dp row height and 14dp
                // group gap).
                // Let the Pro 3 shadow NinePatch extend outside the face unclipped (parent
                // clipChildren=false).
                Rect pad = new Rect();
                shadow.getPadding(pad);
                setLayerInset(0, side - pad.left, -pad.top, side - pad.right, -pad.bottom);
                setLayerInset(1, side, 0, side, 0);
            }
            setDark(dark);
        }

        void setDark(boolean dark) {
            face.setColorFilter(dark ? DARK_SURFACE : null);
            pressed.setColorFilter(dark ? DARK_SURFACE : null);
            if (shadow != null) {
                shadow.setAlpha(dark ? 0 : 255);
            }
        }
    }

    private static final class CardSurface extends Drawable {
        private static final int[] SHADOW_ALPHAS = { 12, 10, 8, 6, 5, 4, 3, 2, 1 };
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
            if (this.dark == dark)
                return;
            this.dark = dark;
            onBoundsChange(getBounds());
            invalidateSelf();
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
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
                // Keep the original 1.5.8-style clean bottom-only drop shadow along lower
                // contour.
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
            if (box.isEmpty())
                return;
            float tl = top && left ? r : 0, tr = top && right ? r : 0;
            float br = bottom && right ? r : 0, bl = bottom && left ? r : 0;
            path.addRoundRect(box, new float[] { tl, tl, tr, tr, br, br, bl, bl }, Path.Direction.CW);
        }

        @Override
        public void draw(Canvas canvas) {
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

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            invalidateSelf();
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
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
        if (style == null)
            return;
        if (style.backgroundTinted)
            style.background.setColorFilter(style.backgroundFilter);
        if (view.getBackground() != style.background) {
            view.setBackground(style.background);
            view.setPadding(style.left, style.top, style.right, style.bottom);
            view.setMinimumWidth(style.minimumWidth);
            view.setMinimumHeight(style.minimumHeight);
        }
        if (view instanceof TextView) {
            TextView label = (TextView) view;
            if (style.text != null)
                label.setTextColor(style.text);
            if (style.hint != null)
                label.setHintTextColor(style.hint);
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
        if (palette == null)
            return false;
        palette.apply(view, dark);
        return true;
    }

    static void darkenSurface(View view) {
        filterSurface(view, DARK_SURFACE);
    }

    static void applyBackupButtonColor(View view, boolean dark) {
        if (dark)
            filterSurface(view, DARK_BACKUP_ACTION);
        else
            restore(view);
    }

    private static void filterSurface(View view, ColorFilter filter) {
        Drawable drawable = view.getBackground();
        if (drawable == null)
            return;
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
        if (drawable != null)
            drawable.mutate().setColorFilter(DARK_SURFACE);
    }

    static void darkenLabel(TextView label) {
        SettingsAppearance style = (SettingsAppearance) label.getTag(STYLE_TAG);
        if (style == null || style.text == null)
            return;
        label.setTextColor(darkLabelColors(style.text, false));
        if (style.hint != null && label.getHint() != null) {
            label.setHintTextColor(darkLabelColors(style.hint, true));
        }
    }

    private static ColorStateList darkLabelColors(ColorStateList source, boolean hint) {
        if (!source.isStateful())
            return ColorStateList.valueOf(darkLabel(source.getDefaultColor(), hint, false));
        int[] colors = new int[LABEL_STATES.length];
        for (int i = 0; i < colors.length; i++) {
            int[] spec = LABEL_STATES[i];
            int color = i == 0 ? source.getColorForState(spec, source.getDefaultColor())
                    : spec.length == 0 ? source.getDefaultColor()
                            : source.getColorForState(new int[] { android.R.attr.state_enabled, spec[0] },
                                    source.getDefaultColor());
            colors[i] = darkLabel(color, hint, i == 0);
        }
        return new ColorStateList(LABEL_STATES, colors);
    }

    private static int darkLabel(int color, boolean hint, boolean disabled) {
        int red = Color.red(color), green = Color.green(color), blue = Color.blue(color);
        int shade = (red * 299 + green * 587 + blue * 114) / 1000;
        int rgb;
        if (hint)
            rgb = 0x9a9aa4;
        else if (blue - red > 28 && blue > 100)
            rgb = 0x92b1ff;
        else if (Math.max(red, Math.max(green, blue)) - Math.min(red, Math.min(green, blue)) > 40) {
            rgb = color & 0x00ffffff;
        } else if (shade >= 235) {
            rgb = 0xeaeaf0;
        } else {
            int level = Math.max(153, 245 - shade / 2);
            rgb = Color.rgb(level, level, Math.min(255, level + 5)) & 0x00ffffff;
        }
        int alpha = Color.alpha(color);
        if (!disabled && alpha > 0)
            alpha = Math.max(176, alpha);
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

    static void bindPageChrome(Resources res, View root) {
        bindSettingsBackArrow(res, root, "btn_back");
        bindSettingsBackArrow(res, root, "feedback_btn_back");
        if (!PRO3_PREVIEW)
            return;
        // Keep the existing Title, back button and shadow. Replace only the inner bar.
        View label = MaintainedLauncherSettingsHost.find(res, root, "tv_title");
        int barId = MaintainedLauncherSettingsHost.drawable(res, "zz_pro3_about_title");
        Drawable bar = barId == 0 ? null : SettingsAppearance.resource(res, barId);
        if (!(bar instanceof NinePatchDrawable) || label == null
                || !(label.getParent() instanceof android.widget.RelativeLayout))
            return;
        View strip = (View) label.getParent();
        strip.setBackground(bar.mutate());
        int minH = Math.round(48 * res.getDisplayMetrics().density);
        strip.setMinimumHeight(minH);
        if (label instanceof TextView) {
            TextView tv = (TextView) label;
            tv.setTextSize(18f);
            tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        }
    }

    private static void bindSettingsBackArrow(Resources resources, View root, String idName) {
        View candidate = MaintainedLauncherSettingsHost.find(resources, root, idName);
        if (!(candidate instanceof TextView))
            return;
        TextView button = (TextView) candidate;
        Drawable arrow = SettingsAppearance.resource(resources,
                MaintainedLauncherSettingsHost.drawable(resources, "settings_back_arrow"));
        if (arrow == null)
            return;
        button.setContentDescription(button.getText());
        button.setText(null);
        button.setPadding(0, 0, 0, 0);
        ViewGroup.LayoutParams params = button.getLayoutParams();
        params.width = arrow.getIntrinsicWidth();
        if (params.height == ViewGroup.LayoutParams.WRAP_CONTENT)
            params.height = arrow.getIntrinsicHeight();
        button.setLayoutParams(params);
        button.setBackground(arrow.mutate());
        SettingsAppearance.bind(button, new SettingsAppearance.Palette() {
            @Override
            public void apply(View view, boolean dark) {
                int[][] states = { { -android.R.attr.state_enabled }, { android.R.attr.state_pressed }, {} };
                int[] colors = dark ? new int[] { 0xff71717b, 0xff9a9aa4, 0xffe3e3e9 }
                        : new int[] { 0xffb0b0b0, 0xff373737, 0xff666666 };
                view.getBackground().setTintList(new android.content.res.ColorStateList(states, colors));
            }
        }, MaintainedLauncherSettingsHost.isSettingsDarkMode(root.getContext()));
    }

    static Drawable resource(Resources resources, int id) {
        return id == 0 ? null : resources.getDrawable(id);
    }

    private static final int ICON_LIST_APPEARANCE = 0x7e010103;

    static void applyDarkThemeRecursive(
            Context context, Resources resources, View view, boolean isRoot) {
        if (view == null || context == null)
            return;
        if (SettingsAppearance.applyBound(view, true)) {
            applyChildAppearance(context, resources, view, true);
            return;
        }
        boolean settingsCard = applySettingsCard(view, resources, true);
        SettingsAppearance.remember(view);
        String className = view.getClass().getName();
        String idName = "";
        int id = view.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                if (resources != null)
                    idName = resources.getResourceEntryName(id);
            } catch (Throwable ignored) {
                try {
                    idName = context.getResources().getResourceEntryName(id);
                } catch (Throwable ignored2) {
                }
            }
        }

        if (className.endsWith(".Title") || "view_title".equals(idName)
                || "title_bar".equals(idName) || "title".equals(idName)) {
            SettingsAppearance.darkenSurface(view);
        } else if ("btn_ok".equals(idName)) {
            return;
        } else if ("official_icon_bg".equals(idName) || "unofficial_icon_bg".equals(idName)) {
            if (view instanceof android.widget.ImageView) {
                ((android.widget.ImageView) view).setColorFilter(DARK_ICON_FRAME);
            }
            return;
        } else if ("id_launcher_grid_divider".equals(idName) || "id_launcher_theme_divider".equals(idName)) {
            view.setAlpha(0.22f);
        } else if (!isRoot && (view instanceof ScrollView || view instanceof ListView || view instanceof GridView)) {
            SettingsAppearance.background(view, new android.graphics.drawable.ColorDrawable(0xff141416));
            if (view instanceof ScrollView) {
                ScrollView sv = (ScrollView) view;
                if (sv.getChildCount() > 0 && sv.getChildAt(0) instanceof ViewGroup) {
                    final Context ctxRef = context;
                    final Resources resRef = resources;
                    ((ViewGroup) sv.getChildAt(0)).setOnHierarchyChangeListener(
                            new ViewGroup.OnHierarchyChangeListener() {
                                @Override
                                public void onChildViewAdded(View parent, View child) {
                                    updateAttachedAppearance(ctxRef, resRef, child);
                                }

                                @Override
                                public void onChildViewRemoved(View parent, View child) {
                                }
                            });
                }
            }
            if (view instanceof ListView) {
                ListView list = (ListView) view;
                updateIconListAppearance(list, resources, true);
                int dividerHeight = list.getDividerHeight();
                list.setDivider(new android.graphics.drawable.ColorDrawable(0xff2a2a30));
                list.setDividerHeight(dividerHeight);
            }
            if (view instanceof android.widget.AdapterView) {
                final Context ctxRef = context;
                final Resources resRef = resources;
                ((ViewGroup) view).setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                    @Override
                    public void onChildViewAdded(View parent, View child) {
                        updateAttachedAppearance(ctxRef, resRef, parent, child);
                    }

                    @Override
                    public void onChildViewRemoved(View parent, View child) {
                    }
                });
            }
        } else if (!isRoot && !settingsCard && isLightCardDrawable(view.getBackground())) {
            SettingsAppearance.darkenSurface(view);
        } else if (!isRoot && !settingsCard
                && view.getBackground() instanceof android.graphics.drawable.ColorDrawable) {
            android.graphics.drawable.ColorDrawable background = (android.graphics.drawable.ColorDrawable) view
                    .getBackground();
            if (Color.alpha(background.getColor()) > 0 && isLightNeutralColor(background.getColor())) {
                SettingsAppearance.darkenSurface(view);
            }
        }

        if (view instanceof TextView) {
            SettingsAppearance.darkenLabel((TextView) view);
        }
        applyChildAppearance(context, resources, view, true);
        if (view instanceof com.smartisanos.home.settings.icons.IconChoiceCell) {
            com.smartisanos.home.settings.icons.IconChoiceCell cell = (com.smartisanos.home.settings.icons.IconChoiceCell) view;
            if (cell.frameBackground != null) {
                cell.frameBackground.setColorFilter(DARK_ICON_FRAME);
            }
        }
        if (view instanceof OriginalSearchBarCompat) {
            ((OriginalSearchBarCompat) view).setDarkMode(true);
        } else if (view instanceof smartisanos.widget.SwitchEx) {
            ((smartisanos.widget.SwitchEx) view).setSettingsDarkMode(true);
        } else if (view instanceof com.smartisanos.home.settings.SponsorNoteTextView) {
            ((com.smartisanos.home.settings.SponsorNoteTextView) view).setSettingsDarkMode(true);
        }
        view.invalidate();
    }

    static void updateAttachedAppearance(Context context, Resources resources, View child) {
        updateAttachedAppearance(context, resources, null, child);
    }

    static void updateAttachedAppearance(Context context, Resources resources, View parent, View child) {
        if (child == null)
            return;
        Object mode = parent == null ? null : parent.getTag(ICON_LIST_APPEARANCE);
        boolean dark = mode instanceof Boolean ? (Boolean) mode
                : MaintainedLauncherSettingsHost.isSettingsDarkMode(context);
        if (dark)
            applyDarkThemeRecursive(context, resources, child, false);
        else
            restoreLightTheme(context, resources, child);
    }

    private static void updateIconListAppearance(ListView list, Resources resources, boolean dark) {
        if (!(list.getTag() instanceof EditText) || Boolean.valueOf(dark).equals(list.getTag(ICON_LIST_APPEARANCE))) {
            return;
        }
        list.setTag(ICON_LIST_APPEARANCE, dark);
        // AbsListView can reattach active rows while applying its new divider.
        list.post(new Runnable() {
            @Override
            public void run() {
                if (!list.isAttachedToWindow()
                        || !Boolean.valueOf(dark).equals(list.getTag(ICON_LIST_APPEARANCE)))
                    return;
                for (int i = 0; i < list.getChildCount(); i++) {
                    updateAttachedAppearance(list.getContext(), resources, list, list.getChildAt(i));
                }
            }
        });
    }

    private static void applyChildAppearance(
            Context context, Resources resources, View view, boolean dark) {
        if (!(view instanceof ViewGroup))
            return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (dark)
                applyDarkThemeRecursive(context, resources, child, false);
            else
                restoreLightTheme(context, resources, child);
        }
    }

    static void restoreLightTheme(Context context, Resources resources, View view) {
        if (view instanceof ListView)
            updateIconListAppearance((ListView) view, resources, false);
        SettingsAppearance.restore(view);
        if (view != null && view.getAlpha() < 1f) {
            int id = view.getId();
            if (id != View.NO_ID && id != 0 && resources != null) {
                try {
                    String name = resources.getResourceEntryName(id);
                    if ("id_launcher_grid_divider".equals(name) || "id_launcher_theme_divider".equals(name)) {
                        view.setAlpha(1f);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        applySettingsCard(view, resources, false);
        SettingsAppearance.applyBound(view, false);
        applyChildAppearance(context, resources, view, false);
        if (view instanceof android.widget.ImageView) {
            int id = view.getId();
            if (id != View.NO_ID && id != 0 && resources != null) {
                try {
                    String name = resources.getResourceEntryName(id);
                    if ("official_icon_bg".equals(name) || "unofficial_icon_bg".equals(name)) {
                        ((android.widget.ImageView) view).clearColorFilter();
                    }
                } catch (Throwable ignored) {
                }
            }
        } else if (view instanceof com.smartisanos.home.settings.icons.IconChoiceCell) {
            com.smartisanos.home.settings.icons.IconChoiceCell cell = (com.smartisanos.home.settings.icons.IconChoiceCell) view;
            if (cell.frameBackground != null) {
                cell.frameBackground.clearColorFilter();
            }
        }
        if (view instanceof com.smartisanos.launcher.quicksearch.ui.OriginalSearchBarCompat) {
            ((com.smartisanos.launcher.quicksearch.ui.OriginalSearchBarCompat) view).setDarkMode(false);
        } else if (view instanceof smartisanos.widget.SwitchEx) {
            ((smartisanos.widget.SwitchEx) view).setSettingsDarkMode(false);
        } else if (view instanceof com.smartisanos.home.settings.SponsorNoteTextView) {
            ((com.smartisanos.home.settings.SponsorNoteTextView) view).setSettingsDarkMode(false);
        }
        view.invalidate();
    }

    private static boolean applySettingsCard(View view, Resources resources, boolean dark) {
        if (view instanceof OriginalSearchBarCompat
                && ((OriginalSearchBarCompat) view).usesSettingsPresentation()) {
            SettingsAppearance.setCard(view, resources, SettingsAppearance.Card.SINGLE, dark);
            return true;
        }
        if (view instanceof com.smartisanos.home.settings.SettingItemTextVertical) {
            com.smartisanos.home.settings.SettingItemTextVertical row = (com.smartisanos.home.settings.SettingItemTextVertical) view;
            row.alignSettingsIcon();
        }
        return SettingsAppearance.applyCard(view, resources, dark);
    }

    private static boolean isLightCardDrawable(Drawable d) {
        if (d == null)
            return false;
        if (d instanceof android.graphics.drawable.StateListDrawable) {
            d = d.getCurrent();
        }
        if (d instanceof android.graphics.drawable.GradientDrawable && Build.VERSION.SDK_INT >= 24) {
            try {
                android.graphics.drawable.GradientDrawable gd = (android.graphics.drawable.GradientDrawable) d;
                android.content.res.ColorStateList csl = gd.getColor();
                if (csl != null) {
                    int c = csl.getDefaultColor();
                    return Color.alpha(c) > 200 && isLightNeutralColor(c);
                }
                int[] colors = gd.getColors();
                if (colors != null && colors.length > 0) {
                    int c = colors[0];
                    return Color.alpha(c) > 200 && isLightNeutralColor(c);
                }
            } catch (Throwable ignored) {
            }
        }
        if (d instanceof android.graphics.drawable.NinePatchDrawable) {
            return true;
        }
        return false;
    }

    private static Drawable createDarkAboutLogoDrawable(Context context, Drawable source) {
        if (context == null || source == null)
            return source;
        try {
            int w = source.getIntrinsicWidth();
            int h = source.getIntrinsicHeight();
            if (w <= 0 || h <= 0)
                return source;
            Bitmap src = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(src);
            source.setBounds(0, 0, w, h);
            source.draw(c);
            int[] pixels = new int[w * h];
            src.getPixels(pixels, 0, w, 0, 0, w, h);
            for (int i = 0; i < pixels.length; i++) {
                int p = pixels[i];
                int a = (p >>> 24) & 0xff;
                if (a == 0)
                    continue;
                int r = (p >>> 16) & 0xff;
                int g = (p >>> 8) & 0xff;
                int b = p & 0xff;
                int max = Math.max(r, Math.max(g, b));
                int min = Math.min(r, Math.min(g, b));
                int sat = max - min;
                if (sat <= 26 && min >= 232) {
                    pixels[i] = 0x00000000;
                } else if (sat <= 26 && min >= 185) {
                    int newA = (int) (a * ((232 - min) / 47f));
                    pixels[i] = (Math.max(0, Math.min(255, newA)) << 24) | (0x00a8a8b2);
                } else if (sat <= 26 && min < 185) {
                    int lum = (r * 299 + g * 587 + b * 114) / 1000;
                    int lift = Math.min(210, 255 - lum + 55);
                    pixels[i] = (a << 24) | (lift << 16) | (lift << 8) | Math.min(220, lift + 6);
                }
            }
            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            out.setPixels(pixels, 0, w, 0, 0, w, h);
            src.recycle();
            return new BitmapDrawable(context.getResources(), out);
        } catch (Throwable ignored) {
            return source;
        }
    }

    private static boolean isLightNeutralColor(int color) {
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        return min >= 210 && (max - min) <= 24;
    }
}
