package com.cheatprogram.capture;

/** A bounded, reusable light map of the image already presented by the capture uploader. */
public final class ProjectorLightSamples {
    public static final int COLUMNS = 8;
    public static final int ROWS = 6;
    public static final int COUNT = COLUMNS * ROWS;
    public static final int PIXEL_READS = COUNT * 9;
    public static final float LIT_THRESHOLD = .008f;
    private static final float NOISE_FLOOR = .015f;
    private static final float[] LINEAR = new float[256];
    static { for (int i = 0; i < LINEAR.length; i++) LINEAR[i] = linear(i); }

    private final float[] red = new float[COUNT], green = new float[COUNT], blue = new float[COUNT];
    private final float[] u = new float[COUNT], v = new float[COUNT];
    private final float[] energy = new float[COUNT];
    private final int[] colors = new int[COUNT];
    private float activeFraction;
    private boolean initialized, lit, settled;

    @FunctionalInterface public interface Pixels { int rgb(int x, int y); }

    /** Nine stratified taps per cell give colored highlights a local center of light and vivid hue. */
    public void update(int width, int height, Pixels pixels) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Empty projector image");
        float blend = initialized ? .72f : 1f;
        float energySum = 0f, maxDelta = 0f;
        boolean anyLit = false;
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                int index = row * COLUMNS + column;
                float avgEmit = 0f, maxEmit = 0f, weight = 0f, weightedU = 0f, weightedV = 0f;
                float wR = 0f, wG = 0f, wB = 0f;
                for (int sy = 0; sy < 3; sy++) {
                    float py = (row + (sy + .5f) / 3f) / ROWS;
                    int pixelY = Math.min(height - 1, (int)(py * height));
                    for (int sx = 0; sx < 3; sx++) {
                        float px = (column + (sx + .5f) / 3f) / COLUMNS;
                        int pixelX = Math.min(width - 1, (int)(px * width));
                        int rgb = pixels.rgb(pixelX, pixelY);
                        float cr = LINEAR[rgb >> 16 & 255], cg = LINEAR[rgb >> 8 & 255], cb = LINEAR[rgb & 255];
                        float lum = cr * .2126f + cg * .7152f + cb * .0722f;
                        float peak = Math.max(cr, Math.max(cg, cb));
                        // Blend peak channel and luminance so saturated blue/red lights still emit vivid beams.
                        float emit = peak * .6f + lum * .4f;
                        avgEmit += emit;
                        if (emit > maxEmit) maxEmit = emit;
                        if (emit > 1e-5f) {
                            weight += emit;
                            weightedU += px * emit;
                            weightedV += py * emit;
                            wR += cr * emit;
                            wG += cg * emit;
                            wB += cb * emit;
                        }
                    }
                }
                float rawEnergy = (avgEmit / 9f) * .65f + maxEmit * .35f;
                float targetEnergy = rawEnergy <= NOISE_FLOOR ? 0f
                        : Math.min(1f, (rawEnergy - NOISE_FLOOR) / (1f - NOISE_FLOOR));
                float prevEnergy = energy[index];
                float nextEnergy = prevEnergy + (targetEnergy - prevEnergy) * blend;
                if (targetEnergy == 0f && nextEnergy <= LIT_THRESHOLD) nextEnergy = 0f;
                maxDelta = Math.max(maxDelta, Math.abs(targetEnergy - nextEnergy));
                energy[index] = nextEnergy;

                if (weight > 1e-5f && targetEnergy > 0f) {
                    float maxChannel = Math.max(1e-5f, Math.max(wR, Math.max(wG, wB)));
                    float tr = wR / maxChannel, tg = wG / maxChannel, tb = wB / maxChannel;
                    float colorBlend = prevEnergy <= LIT_THRESHOLD ? 1f : blend;
                    red[index] += (tr - red[index]) * colorBlend;
                    green[index] += (tg - green[index]) * colorBlend;
                    blue[index] += (tb - blue[index]) * colorBlend;
                    maxDelta = Math.max(maxDelta, Math.max(Math.abs(tr - red[index]),
                            Math.max(Math.abs(tg - green[index]), Math.abs(tb - blue[index]))));
                    // Position follows the current highlight immediately; only emitted intensity is softened.
                    u[index] = weightedU / weight;
                    v[index] = weightedV / weight;
                } else if (!initialized || nextEnergy == 0f) {
                    u[index] = (column + .5f) / COLUMNS;
                    v[index] = (row + .5f) / ROWS;
                }

                colors[index] = encode(red[index]) << 16 | encode(green[index]) << 8 | encode(blue[index]);
                if (nextEnergy > LIT_THRESHOLD) {
                    anyLit = true;
                    energySum += nextEnergy;
                }
            }
        }
        activeFraction = energySum / COUNT;
        lit = anyLit;
        settled = maxDelta < .004f;
        initialized = true;
    }

    public float u(int index) { return u[index]; }
    public float v(int index) { return v[index]; }
    public float energy(int index) { return energy[index]; }
    public int color(int index) { return colors[index]; }
    public float activeFraction() { return activeFraction; }
    public boolean lit() { return lit; }
    public boolean settled() { return settled; }

    private static float linear(int value) {
        float c = value / 255f;
        return c <= .04045f ? c / 12.92f : (float)Math.pow((c + .055f) / 1.055f, 2.4);
    }

    private static int encode(float value) {
        float c = Math.max(0f, Math.min(1f, value));
        return Math.round(255f * (c <= .0031308f ? c * 12.92f : 1.055f * (float)Math.pow(c, 1.0 / 2.4) - .055f));
    }
}
