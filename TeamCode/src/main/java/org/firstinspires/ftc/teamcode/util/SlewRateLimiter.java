package org.firstinspires.ftc.teamcode.util;

/** 값이 1초에 바뀔 수 있는 양을 제한한다 (급출발·급정거 방지). 빨라질 때와 느려질 때를 따로 정한다. */
public class SlewRateLimiter {
    private double value;

    public double calculate(double target, double accelPerSec, double decelPerSec, double dt) {
        boolean speedingUp = target * value >= 0 && Math.abs(target) > Math.abs(value);
        double maxStep = (speedingUp ? accelPerSec : decelPerSec) * dt;
        value += MathUtil.clamp(target - value, -maxStep, maxStep);
        return value;
    }

    public void reset() { value = 0; }
}
