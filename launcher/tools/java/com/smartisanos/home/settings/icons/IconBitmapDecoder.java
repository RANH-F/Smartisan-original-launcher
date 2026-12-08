package com.smartisanos.home.settings.icons;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.content.res.Resources;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.util.Log;

import java.io.File;

/**
 * Utility for decoding icon bitmaps with sample size matching target render bounds.
 * Preserves ARGB_8888 config and visual clarity by keeping sample short edge >= targetPixelSize * 2.
 */
public final class IconBitmapDecoder {
    private static final String TAG = "SmartisanPerf";

    private IconBitmapDecoder() {
    }

    /** Retains the selected bitmap's pixels while preserving its density-based layout size. */
    public static Drawable loadResourceDrawablePreservingPixels(Resources resources, int resourceId) {
        if (resources == null || resourceId == 0) return null;
        TypedValue value = new TypedValue();
        resources.getValue(resourceId, value, true);
        String path = value.string == null ? "" : value.string.toString();
        if (value.density > resources.getDisplayMetrics().densityDpi
                && value.density != TypedValue.DENSITY_NONE
                && !path.endsWith(".9.png")
                && (path.endsWith(".png") || path.endsWith(".jpg") || path.endsWith(".webp"))) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inScaled = false;
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap bitmap = BitmapFactory.decodeResource(resources, resourceId, options);
            if (bitmap != null) return new BitmapDrawable(resources, bitmap);
        }
        return resources.getDrawable(resourceId);
    }

    /**
     * Decodes a image file down-sampled to near targetPixelSize * 2 bounds.
     */
    public static Bitmap decodeFileNearTarget(File file, int targetPixelSize) {
        if (file == null || !file.exists() || !file.isFile() || file.length() == 0) {
            return null;
        }
        try {
            int outWidth = 0;
            int outHeight = 0;
            int[] pngBounds = readPngBounds(file);
            if (pngBounds != null) {
                outWidth = pngBounds[0];
                outHeight = pngBounds[1];
            } else {
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
                outWidth = bounds.outWidth;
                outHeight = bounds.outHeight;
            }
            if (outWidth <= 0 || outHeight <= 0) {
                return null;
            }

            int sampleSize = calculateInSampleSize(outWidth, outHeight, targetPixelSize);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize;
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;

            long start = android.os.SystemClock.elapsedRealtime();
            Bitmap decoded = BitmapFactory.decodeFile(file.getAbsolutePath(), options);
            long duration = android.os.SystemClock.elapsedRealtime() - start;

            if (decoded != null) {
                logSample("FILE", file.getName(), outWidth, outHeight,
                        targetPixelSize, sampleSize, decoded.getWidth(), decoded.getHeight(), duration);
            }
            return decoded;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Fast 24-byte PNG IHDR bounds read to avoid an extra BitmapFactory decodeFileDescriptor call. */
    private static int[] readPngBounds(File file) {
        byte[] header = new byte[24];
        try (java.io.FileInputStream in = new java.io.FileInputStream(file)) {
            int read = 0;
            while (read < header.length) {
                int n = in.read(header, read, header.length - read);
                if (n < 0) return null;
                read += n;
            }
        } catch (Throwable ignored) {
            return null;
        }
        if ((header[0] & 0xFF) != 0x89 || header[1] != 'P' || header[2] != 'N' || header[3] != 'G'
                || header[4] != 0x0D || header[5] != 0x0A || header[6] != 0x1A || header[7] != 0x0A
                || header[12] != 'I' || header[13] != 'H' || header[14] != 'D' || header[15] != 'R') {
            return null;
        }
        int width = ((header[16] & 0xFF) << 24) | ((header[17] & 0xFF) << 16)
                | ((header[18] & 0xFF) << 8) | (header[19] & 0xFF);
        int height = ((header[20] & 0xFF) << 24) | ((header[21] & 0xFF) << 16)
                | ((header[22] & 0xFF) << 8) | (header[23] & 0xFF);
        if (width <= 0 || height <= 0) return null;
        return new int[] { width, height };
    }

    /**
     * Decodes a byte array down-sampled to near targetPixelSize * 2 bounds.
     */
    public static Bitmap decodeByteArrayNearTarget(byte[] data, int targetPixelSize) {
        if (data == null || data.length == 0) {
            return null;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }

            int sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, targetPixelSize);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize;
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;

            long start = android.os.SystemClock.elapsedRealtime();
            Bitmap decoded = BitmapFactory.decodeByteArray(data, 0, data.length, options);
            long duration = android.os.SystemClock.elapsedRealtime() - start;

            if (decoded != null) {
                logSample("BYTES", "byte[" + data.length + "]", bounds.outWidth, bounds.outHeight,
                        targetPixelSize, sampleSize, decoded.getWidth(), decoded.getHeight(), duration);
            }
            return decoded;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Calculates power-of-2 inSampleSize ensuring short edge >= targetPixelSize * 2.
     */
    public static int calculateInSampleSize(int outWidth, int outHeight, int targetPixelSize) {
        if (outWidth <= 0 || outHeight <= 0) {
            return 1;
        }
        int minTarget = targetPixelSize > 0 ? targetPixelSize * 2 : 384;
        int minEdge = Math.min(outWidth, outHeight);
        int sampleSize = 1;
        while (minEdge / (sampleSize * 2) >= minTarget) {
            sampleSize *= 2;
        }
        return sampleSize;
    }

    private static void logSample(String sourceType, String sourceName, int srcW, int srcH,
                                  int targetPx, int sampleSize, int decW, int decH, long durationMs) {
        Log.d(TAG, "ICON_DECODE_SAMPLE | type=" + sourceType
                + " | name=" + sourceName
                + " | src=" + srcW + "x" + srcH
                + " | targetPx=" + targetPx
                + " | inSampleSize=" + sampleSize
                + " | decoded=" + decW + "x" + decH
                + " | durationMs=" + durationMs
                + " | thread=" + Thread.currentThread().getName());
    }
}
