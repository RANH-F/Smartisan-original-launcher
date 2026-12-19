package com.smartisanos.launcher.theme;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

/** Encodes a black 256×256 projection as an indexed PNG with full 8-bit alpha. */
public final class ProjectionPng {
    private static final int SIDE = 256;
    private static final byte[] BLACK_PALETTE = new byte[256 * 3];
    private static final byte[] TRANSPARENCY = new byte[256];

    static {
        for (int i = 0; i < TRANSPARENCY.length; i++) TRANSPARENCY[i] = (byte) i;
    }

    private ProjectionPng() {}

    static void write(OutputStream destination, byte[] alpha) throws IOException {
        if (alpha.length != SIDE * SIDE) throw new IOException("Invalid projection dimensions");
        write(destination, alpha, SIDE, SIDE, true);
    }

    // Cell.gj needs the PNG immediately for ItemInfo. Use the same fast
    // deflater as the masks, preserving full RGBA instead of indexing colors.
    public static byte[] encodeActiveIcon(android.graphics.Bitmap bitmap) {
        if (bitmap == null || bitmap.getConfig() != android.graphics.Bitmap.Config.ARGB_8888
                || bitmap.getWidth() > 512 || bitmap.getHeight() > 512
                || (android.os.Build.VERSION.SDK_INT >= 26 && (bitmap.getColorSpace() == null
                    || !bitmap.getColorSpace().isSrgb()))) {
            return null;
        }
        int width = bitmap.getWidth(), height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        byte[] rgba = new byte[pixels.length * 4];
        int i = 0;
        for (int pixel : pixels) {
            rgba[i++] = (byte) (pixel >>> 16);
            rgba[i++] = (byte) (pixel >>> 8);
            rgba[i++] = (byte) pixel;
            rgba[i++] = (byte) (pixel >>> 24);
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            write(bytes, rgba, width, height, false);
            return bytes.toByteArray();
        } catch (IOException error) {
            android.util.Log.w("IconIllumination", "Active icon PNG fallback", error);
            return null;
        }
    }

    private static void write(OutputStream destination, byte[] pixels, int width, int height,
            boolean indexed) throws IOException {
        DataOutputStream output = new DataOutputStream(destination);
        output.writeLong(0x89504e470d0a1a0aL);
        ByteArrayOutputStream header = new ByteArrayOutputStream(13);
        DataOutputStream fields = new DataOutputStream(header);
        fields.writeInt(width);
        fields.writeInt(height);
        fields.write(new byte[] {8, (byte) (indexed ? 3 : 6), 0, 0, 0});
        writeChunk(output, 0x49484452, header.toByteArray()); // IHDR
        if (indexed) {
            writeChunk(output, 0x504c5445, BLACK_PALETTE); // PLTE
            writeChunk(output, 0x74524e53, TRANSPARENCY); // tRNS
        }

        ByteArrayOutputStream payload = new ByteArrayOutputStream();
        Deflater deflater = new Deflater(1);
        try (DeflaterOutputStream compressed = new DeflaterOutputStream(payload, deflater)) {
            int stride = indexed ? width : width * 4;
            for (int row = 0; row < height; row++) {
                compressed.write(0); // PNG filter None.
                compressed.write(pixels, row * stride, stride);
            }
        } finally {
            deflater.end();
        }
        writeChunk(output, 0x49444154, payload.toByteArray()); // IDAT
        writeChunk(output, 0x49454e44, new byte[0]); // IEND
    }

    private static void writeChunk(DataOutputStream output, int type, byte[] bytes) throws IOException {
        CRC32 crc = new CRC32();
        for (int shift = 24; shift >= 0; shift -= 8) crc.update(type >>> shift);
        crc.update(bytes);
        output.writeInt(bytes.length);
        output.writeInt(type);
        output.write(bytes);
        output.writeInt((int) crc.getValue());
    }
}
