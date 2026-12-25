package org.firstinspires.ftc.teamcode.util;

/** 위치 피드백이 없는 서보가 지금쯤 어디 있는지 속도로 추정한다. 단위 = 서보 위치(0~1). */
public class MotionEstimate {
    private final double unknownTravel;
    private double target = Double.NaN, remaining, lastTime;

    /** @param unknownTravel 처음에는 실제 위치를 모르므로, 첫 명령 때 이만큼 움직인다고 본다. */
    public MotionEstimate(double unknownTravel) { this.unknownTravel = unknownTravel; }

    public void reset() { target = Double.NaN; }

    public void command(double newTarget, double rate, double now) {
        advance(rate, now);
        // 남은 이동량은 부호가 있다: 목표 − 추정 위치
        remaining = Double.isNaN(target) ? unknownTravel : remaining + newTarget - target;
        target = newTarget;
    }

    public double distanceToTarget(double rate, double now) {
        if (Double.isNaN(target)) return Double.POSITIVE_INFINITY;
        advance(rate, now);
        return Math.abs(remaining);
    }

    private void advance(double rate, double now) {
        double step = Math.max(0, now - lastTime) * rate;
        remaining = Math.abs(remaining) <= step ? 0 : remaining - Math.signum(remaining) * step;
        lastTime = now;
    }
}
