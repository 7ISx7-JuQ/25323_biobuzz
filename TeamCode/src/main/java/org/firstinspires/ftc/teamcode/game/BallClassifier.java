package org.firstinspires.ftc.teamcode.game;

import org.firstinspires.ftc.teamcode.config.IntakeConfig;

/** 컬러센서 값 → 공 종류. */
public final class BallClassifier {
    private BallClassifier() { }

    /** @param distanceCm 거리 센서 값. NaN(읽기 실패)이면 공이 없는 것으로 본다. */
    public static BallType classify(double r, double g, double b, double distanceCm) {
        if (!(distanceCm <= IntakeConfig.BALL_DISTANCE_CM)) return BallType.EMPTY;
        double hue = hue(r, g, b);
        double pollen = hueDistance(hue, IntakeConfig.HUE_POLLEN);
        double red = hueDistance(hue, IntakeConfig.HUE_RED);
        double blue = hueDistance(hue, IntakeConfig.HUE_BLUE);
        if (pollen <= red && pollen <= blue) return BallType.POLLEN;
        return red <= blue ? BallType.RED_NECTAR : BallType.BLUE_NECTAR;
    }

    /** 0~360°. 센서 값이 작아서(0.01 정도) 정수로 바꾸면 색이 뭉개지므로 실수로 계산한다. */
    public static double hue(double r, double g, double b) {
        double max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        double delta = max - min;
        if (delta <= 0) return 0;
        double h;
        if (max == r) h = (g - b) / delta;
        else if (max == g) h = 2 + (b - r) / delta;
        else h = 4 + (r - g) / delta;
        return (h * 60 + 360) % 360;
    }

    private static double hueDistance(double a, double b) { return Math.abs(Math.IEEEremainder(a - b, 360)); }
}
