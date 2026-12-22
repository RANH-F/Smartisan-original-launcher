package com.smartisanos.home.settings;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.util.DisplayMetrics;
import android.widget.TextView;

/** Shared artwork size for the three Settings home row types. */
public final class HomeRowIcon {
    private HomeRowIcon() {}

    static int size(DisplayMetrics metrics) {
        // Pro 3: a 60 px canvas on a 1080 px display, including the PNG's own margins.
        int width = Math.min(metrics.widthPixels, metrics.heightPixels);
        return Math.round(Math.min(24f * metrics.density,
                Math.max(20f * metrics.density, width / 18f)));
    }

    public static void fit(TextView title) {
        Drawable[] icons = title.getCompoundDrawables();
        Drawable left = icons[0];
        if (left == null || left instanceof InsetDrawable) return;
        int slot = left.getBounds().width();
        int extra = slot - size(title.getResources().getDisplayMetrics());
        if (extra <= 0) return;
        // Keep the original bounds so the title, row height and touch area stay fixed.
        int start = extra / 2;
        Drawable fitted = new InsetDrawable(left, start, start, extra - start, extra - start);
        fitted.setBounds(0, 0, slot, slot);
        title.setCompoundDrawables(fitted, icons[1], icons[2], icons[3]);
    }
}
