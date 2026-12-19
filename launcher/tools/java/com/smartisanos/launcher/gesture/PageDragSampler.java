package com.smartisanos.launcher.gesture;

/** GL-owned. Interpolate only the latest high-rate horizontal drag sample. */
public final class PageDragSampler {
    private long previous;
    private float remaining;
    private float last;

    public float move(float dx, long time, long now) {
        long interval = time - previous;
        float result = dx + remaining;
        remaining = 0;
        // One sample of history is enough. Never extrapolate past the finger.
        if (interval >= 2 && interval <= 8 && last * dx > 0 && now >= time) {
            long age = now - time;
            if (age < interval) {
                remaining = dx * ((interval - age) / (float) interval);
                result -= remaining;
            }
        }
        previous = time;
        last = dx;
        return result;
    }

    public float finish() {
        float dx = remaining;
        remaining = last = 0;
        previous = 0;
        return dx;
    }
}
