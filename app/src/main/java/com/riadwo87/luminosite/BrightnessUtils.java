package com.riadwo87.luminosite;

public final class BrightnessUtils {
    private static final int MIN_SYSTEM_VALUE = 1;
    private static final int MAX_SYSTEM_VALUE = 255;
    private static final float R = 0.5f;
    private static final float A = 0.17883277f;
    private static final float B = 0.28466892f;
    private static final float C = 0.55991073f;

    private BrightnessUtils() {
    }

    public static int percentToSystem(int percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100");
        }
        if (percent == 0) {
            return 0;
        }
        float normalized = percent / 100f;
        float linear;
        if (normalized <= R) {
            float scaled = normalized / R;
            linear = scaled * scaled;
        } else {
            linear = (float) Math.exp((normalized - C) / A) + B;
        }
        linear = Math.max(0f, Math.min(12f, linear));
        return Math.round(MIN_SYSTEM_VALUE
                + (MAX_SYSTEM_VALUE - MIN_SYSTEM_VALUE) * linear / 12f);
    }

    public static int systemToPercent(int value) {
        if (value < 0 || value > MAX_SYSTEM_VALUE) {
            throw new IllegalArgumentException("System brightness must be between 0 and 255");
        }
        if (value == 0) {
            return 0;
        }
        float normalized = (value - MIN_SYSTEM_VALUE)
                / (float) (MAX_SYSTEM_VALUE - MIN_SYSTEM_VALUE) * 12f;
        normalized = Math.max(0f, normalized);
        float gamma;
        if (normalized <= 1f) {
            gamma = (float) Math.sqrt(normalized) * R;
        } else {
            gamma = A * (float) Math.log(normalized - B) + C;
        }
        gamma = Math.max(0f, Math.min(1f, gamma));
        return Math.round(gamma * 100f);
    }

    public static int nextPercent(int currentPercent) {
        if (currentPercent < 0 || currentPercent > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100");
        }
        if (currentPercent < 50) {
            return 50;
        }
        if (currentPercent < 75) {
            return 75;
        }
        if (currentPercent < 100) {
            return 100;
        }
        return 50;
    }
}
