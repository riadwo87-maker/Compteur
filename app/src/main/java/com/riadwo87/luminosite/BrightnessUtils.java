package com.riadwo87.luminosite;

public final class BrightnessUtils {
    private BrightnessUtils() {
    }

    public static int percentToSystem(int percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100");
        }
        return Math.round(percent * 255f / 100f);
    }

    public static int systemToPercent(int value) {
        if (value < 0 || value > 255) {
            throw new IllegalArgumentException("System brightness must be between 0 and 255");
        }
        return Math.round(value * 100f / 255f);
    }
}
