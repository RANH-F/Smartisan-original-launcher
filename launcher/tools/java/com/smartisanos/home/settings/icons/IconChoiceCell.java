package com.smartisanos.home.settings.icons;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/** Shared chooser artwork/frame/selection presentation; no source or loader ownership. */
public final class IconChoiceCell extends FrameLayout {
    public final ImageView frameBackground;
    public final ImageView icon, check;
    public final ProgressBar progress;
    public final TextView label;
    private final boolean fullOverlay;

    public IconChoiceCell(Context context, Drawable background, Drawable marker) {
        this(context, background, marker, isFullFrameOverlay(context, marker));
    }

    public IconChoiceCell(Context context, Drawable background, Drawable marker, boolean fullOverlay) {
        super(context);
        this.fullOverlay = fullOverlay;
        if (fullOverlay) {
            setPadding(0, 0, 0, 0);
            FrameLayout box = new FrameLayout(context);
            addView(box, new LayoutParams(-1, -1));

            frameBackground = new ImageView(context);
            frameBackground.setScaleType(ImageView.ScaleType.FIT_CENTER);
            frameBackground.setImageDrawable(background);
            frameBackground.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            box.addView(frameBackground, new LayoutParams(-1, -1, Gravity.CENTER));

            // Keep both artwork and optional bottom label strictly inside the frame's inner border.
            LinearLayout content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setGravity(Gravity.CENTER_HORIZONTAL);
            LayoutParams contentLp = new LayoutParams(-1, -2, Gravity.CENTER);
            contentLp.leftMargin = dp(13);
            contentLp.rightMargin = dp(13);
            box.addView(content, contentLp);

            icon = new ImageView(context);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(48), dp(48));
            iconLp.gravity = Gravity.CENTER_HORIZONTAL;
            content.addView(icon, iconLp);

            label = new TextView(context);
            label.setTextSize(9.5f);
            label.setTextColor(0xff808080);
            label.setGravity(Gravity.CENTER);
            label.setIncludeFontPadding(false);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            label.setVisibility(View.GONE);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(-1, -2);
            labelParams.topMargin = dp(4);
            content.addView(label, labelParams);

            progress = new ProgressBar(context);
            progress.setVisibility(View.GONE);
            box.addView(progress, new LayoutParams(dp(24), dp(24), Gravity.CENTER));

            check = new ImageView(context);
            check.setScaleType(ImageView.ScaleType.FIT_CENTER);
            check.setImageDrawable(marker);
            check.setVisibility(View.GONE);
            check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            box.addView(check, new LayoutParams(-1, -1, Gravity.CENTER));

            label.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    updateOverlayContentMetrics(s != null && s.length() > 0);
                }
            });
        } else {
            setPadding(dp(5), dp(5), dp(5), dp(5));
            FrameLayout box = new FrameLayout(context);
            box.setBackground(background);
            addView(box, new LayoutParams(-1, -1));
            frameBackground = null;
            FrameLayout holder = new FrameLayout(context);
            box.addView(holder, new LayoutParams(dp(62), dp(62), Gravity.CENTER));
            icon = new ImageView(context);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            holder.addView(icon, new LayoutParams(dp(48), dp(48), Gravity.CENTER));
            progress = new ProgressBar(context);
            progress.setVisibility(View.GONE);
            holder.addView(progress, new LayoutParams(dp(24), dp(24), Gravity.CENTER));
            check = new ImageView(context);
            check.setScaleType(ImageView.ScaleType.FIT_CENTER);
            check.setImageDrawable(marker);
            check.setVisibility(View.GONE);
            holder.addView(check, new LayoutParams(dp(24), dp(24), Gravity.RIGHT | Gravity.TOP));
            label = new TextView(context);
            label.setTextSize(10);
            label.setTextColor(0xff9d9fa6);
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            LayoutParams labelParams = new LayoutParams(-1, dp(18), Gravity.BOTTOM);
            labelParams.bottomMargin = dp(4);
            box.addView(label, labelParams);
        }
    }

    private void updateOverlayContentMetrics(boolean hasLabel) {
        if (!fullOverlay) return;
        label.setVisibility(hasLabel ? View.VISIBLE : View.GONE);
        int side = dp(hasLabel ? 38 : 48);
        ViewGroup.LayoutParams lp = icon.getLayoutParams();
        if (lp != null && (lp.width != side || lp.height != side)) {
            lp.width = side;
            lp.height = side;
            icon.setLayoutParams(lp);
        }
    }

    private static boolean isFullFrameOverlay(Context context, Drawable marker) {
        if (marker == null) return false;
        float density = context.getResources().getDisplayMetrics().density;
        return marker.getIntrinsicWidth() > Math.round(56f * density);
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    @Override protected void onMeasure(int width, int height) {
        int side = View.MeasureSpec.getSize(width);
        super.onMeasure(width, View.MeasureSpec.makeMeasureSpec(side, View.MeasureSpec.EXACTLY));
    }
}
