package dev.zymekoh.herzium.compat;

/**
 * 26.4 took {@code Mth.clamp} away. These answer as it did, also when the least is over the most, where
 * {@code Math.clamp} throws; the build points Herzium's calls here.
 */
public final class Clamp {
    private Clamp() {
    }

    public static int clamp(int value, int min, int max) {
        return Math.min(Math.max(value, min), max);
    }

    public static long clamp(long value, long min, long max) {
        return Math.min(Math.max(value, min), max);
    }

    public static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }

    public static double clamp(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }
}
