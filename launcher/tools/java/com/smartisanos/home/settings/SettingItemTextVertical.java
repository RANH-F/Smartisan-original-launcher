package com.smartisanos.home.settings;

import android.content.Context;
import android.graphics.Bitmap;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class SettingItemTextVertical extends RelativeLayout {
    private final FrameLayout frameLayout;
    private final ImageView icon;
    private final ImageView iconFrame;
    private final ImageView arrow;
    private final float settingsIconScale;
    private TextView subTitle;
    private boolean settingsFrame;

    public SettingItemTextVertical(Context context) {
        this(context, null);
    }

    public SettingItemTextVertical(Context context, AttributeSet attrs) {
        super(context, attrs);
        setClickable(true);
        settingsIconScale = attrs == null ? 1f : attrs.getAttributeFloatValue(
                "http://schemas.android.com/apk/res-auto", "settingsIconScale",
                attrs.getAttributeFloatValue("http://schemas.android.com/apk/res/com.smartisanos.home",
                        "settingsIconScale", 1f));

        frameLayout = new FrameLayout(context);
        frameLayout.setId(0x5f100001);
        LayoutParams frameLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        // Keep the preview artwork on the same left guide as the text-only
        // setting rows below this group.
        frameLp.leftMargin = dp(12);
        frameLp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        frameLp.addRule(RelativeLayout.CENTER_VERTICAL);
        addView(frameLayout, frameLp);

        iconFrame = new ImageView(context);
        iconFrame.setDuplicateParentStateEnabled(true);
        iconFrame.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int defaultFrame = getResources().getIdentifier("wallpaper_setting_icon_frame", "drawable",
                "com.smartisanos.home");
        if (defaultFrame != 0) {
            iconFrame.setImageResource(defaultFrame);
        }
        iconFrame.setVisibility(INVISIBLE);
        frameLayout.addView(iconFrame, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));

        icon = new ImageView(context);
        icon.setDuplicateParentStateEnabled(true);
        icon.setAdjustViewBounds(true);
        icon.setMaxWidth(dp(53));
        icon.setMaxHeight(dp(63));
        icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frameLayout.addView(icon, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));

        int iconRes = attrRes(attrs, "setting_item_text_vertical_icon");
        if (iconRes != 0) {
            icon.setImageResource(iconRes);
        }
        int iconFrame = attrRes(attrs, "iconFrame");
        if (iconFrame != 0) {
            setIconFrameResource(iconFrame);
        }

        arrow = new ImageView(context);
        arrow.setId(0x5f100003);
        arrow.setDuplicateParentStateEnabled(true);
        int arrowRes = attrRes(attrs, "arrow");
        if (arrowRes != 0) {
            arrow.setImageResource(arrowRes);
        } else {
            arrow.setVisibility(INVISIBLE);
        }
        LayoutParams arrowLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        arrowLp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        arrowLp.addRule(RelativeLayout.CENTER_VERTICAL);
        // Pro 3 right guide: 12dp card edge + 6dp right container margin = 18dp.
        arrow.setPadding(0, 0, dp(18), 0);
        addView(arrow, arrowLp);

        LinearLayout texts = new LinearLayout(context);
        texts.setId(0x5f100002);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setGravity(Gravity.CENTER_VERTICAL);
        LayoutParams textLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        textLp.rightMargin = dp(8);
        textLp.addRule(RelativeLayout.LEFT_OF, arrow.getId());
        textLp.addRule(RelativeLayout.RIGHT_OF, frameLayout.getId());
        textLp.addRule(RelativeLayout.CENTER_VERTICAL);
        texts.setPadding(0, dp(10), 0, dp(10));
        TextView title = new TextView(context);
        title.setTextSize(17);
        title.setTextColor(0xcc000000);
        title.setSingleLine(true);
        int titleRes = attrRes(attrs, "setting_item_text_vertical_title");
        if (titleRes != 0) title.setText(getResources().getText(titleRes));
        texts.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView sub = new TextView(context);
        sub.setTextSize(12.5f);
        sub.setTextColor(0x80000000);
        sub.setMaxLines(2);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        int subRes = attrRes(attrs, "setting_item_text_vertical_subTitle");
        if (subRes != 0) sub.setText(getResources().getText(subRes));
        subTitle = sub;
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.topMargin = dp(2);
        texts.addView(sub, subLp);
        addView(texts, textLp);
    }

    public void setIconBitmap(Bitmap bitmap) {
        if (bitmap != null) {
            icon.setScaleType(settingsFrame ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.CENTER_CROP);
            icon.setImageBitmap(bitmap);
        }
    }

    public void setIconResource(int resId) {
        if (resId != 0) {
            icon.setScaleType(settingsFrame ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.CENTER_CROP);
            icon.setImageResource(resId);
        }
    }

    public void setPreviewIconBitmap(Bitmap bitmap) {
        if (bitmap != null) {
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setImageBitmap(bitmap);
        }
    }

    public void setPreviewIconResource(int resId) {
        if (resId != 0) {
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setImageResource(resId);
        }
    }

    public void setIconFrameResource(int resId) {
        if (resId != 0) {
            iconFrame.setImageResource(resId);
            if (!settingsFrame) iconFrame.setVisibility(VISIBLE);
        }
    }

    public void setIconFrameVisible(boolean visible) {
        iconFrame.setVisibility(settingsFrame ? GONE : visible ? VISIBLE : INVISIBLE);
    }

    public void alignSettingsIcon() {
        if (!settingsFrame) {
            settingsFrame = true;
            iconFrame.setVisibility(GONE);
            LayoutParams frameParams = (LayoutParams) frameLayout.getLayoutParams();
            frameParams.width = dp(60);
            frameParams.height = dp(56);
            frameParams.leftMargin = dp(12);
            frameParams.rightMargin = 0;
            frameLayout.setLayoutParams(frameParams);
            int size = HomeRowIcon.size(getResources().getDisplayMetrics());
            FrameLayout.LayoutParams iconParams =
                    new FrameLayout.LayoutParams(size, size, Gravity.CENTER);
            icon.setLayoutParams(iconParams);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setScaleX(settingsIconScale);
            icon.setScaleY(settingsIconScale);
        }
    }

    public void setIconScale(int width, int height) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(width, height, Gravity.CENTER);
        icon.setLayoutParams(lp);
        icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
    }

    public void setImageResource(int resId) {
        setIconResource(resId);
    }

    public void setSubTitle(CharSequence text) {
        if (subTitle != null) {
            subTitle.setText(text == null ? "" : text);
        }
    }

    private int attrRes(AttributeSet attrs, String name) {
        if (attrs == null) return 0;
        int value = attrs.getAttributeResourceValue("http://schemas.android.com/apk/res-auto", name, 0);
        if (value == 0) {
            value = attrs.getAttributeResourceValue("http://schemas.android.com/apk/res/com.smartisanos.home", name, 0);
        }
        return value;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
