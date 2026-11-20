package com.futureplus.client;

/**
 * Glyph edge softening for the Font+ engine.
 *
 * The Arial based glyphs are rasterized with a very crisp edge (contrast curve + whole-pixel snapping). This applies a
 * small separable Gaussian blur to the glyph coverage so strokes get a softer, rounder look while the font itself
 * (shapes, metrics) stays Arial based. sigma is in screen pixels (the glyph bitmaps are 1:1 with screen pixels).
 */
final class TextSoften {
    private TextSoften() {}

    /** Extra bitmap margin (pixels) the blur needs on each side. */
    static int padFor(float sigma) {
        return sigma <= 0f ? 0 : (int) Math.ceil(sigma * 2.0);
    }

    /**
     * Gaussian blur of a coverage map (0..1). A small gain compensates the peak loss of thin strokes,
     * so the text gets softer without turning pale.
     */
    static float[] blur(float[] a, int w, int h, float sigma) {
        if (sigma <= 0f) return a;
        int r = Math.max(1, (int) Math.ceil(sigma * 2.0));
        float[] k = new float[r * 2 + 1];
        float sum = 0f;
        for (int i = -r; i <= r; i++) {
            k[i + r] = (float) Math.exp(-(i * i) / (2.0 * sigma * sigma));
            sum += k[i + r];
        }
        for (int i = 0; i < k.length; i++) k[i] /= sum;

        float[] t = new float[a.length], o = new float[a.length];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float v = 0f;
                for (int i = -r; i <= r; i++) {
                    int xx = x + i;
                    if (xx >= 0 && xx < w) v += a[y * w + xx] * k[i + r];
                }
                t[y * w + x] = v;
            }
        }
        float gain = 1f + 0.6f * sigma;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float v = 0f;
                for (int i = -r; i <= r; i++) {
                    int yy = y + i;
                    if (yy >= 0 && yy < h) v += t[yy * w + x] * k[i + r];
                }
                o[y * w + x] = Math.min(1f, v * gain);
            }
        }
        return o;
    }
}
