package com.smartisanos.launcher.theme;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class SmartisanChoiceDot extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean checked;

    SmartisanChoiceDot(Context context) {
        super(context);
        setClickable(false);
    }

    void setChecked(boolean value) {
        checked = value;
        invalidate();
    }

    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float radius = 11f * density;
        float cx = getWidth() * 0.5f;
        float cy = getHeight() * 0.5f;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3f * density);
        paint.setColor(0xffeeeeee);
        canvas.drawCircle(cx, cy, radius, paint);
        if (checked) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xffa98270);
            canvas.drawCircle(cx, cy, radius * 0.52f, paint);
        }
    }
}
