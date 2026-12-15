package org.firstinspires.ftc.teamcode.util;

public final class MathUtil {
    private MathUtil() { }

    public static double clamp(double v, double min, double max) { return Math.max(min, Math.min(max, v)); }

    /** −π ~ π 로 맞춘다. */
    public static double wrapRadians(double rad) { return Math.IEEEremainder(rad, 2 * Math.PI); }

    public static double deadband(double v, double band) { return Math.abs(v) < band ? 0 : v; }

    public static double lerp(double a, double b, double t) { return a + (b - a) * t; }

    /** 초 단위 시계 (항상 증가). */
    public static double now() { return System.nanoTime() / 1e9; }
}
