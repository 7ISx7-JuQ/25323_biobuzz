package org.firstinspires.ftc.teamcode.subsystems;

import org.firstinspires.ftc.teamcode.util.MathUtil;
import org.firstinspires.ftc.teamcode.util.MotionEstimate;

import dev.nextftc.hardware.actuators.NextServo;

/**
 * 도착했는지 시간으로 추정하는 서보.
 * NextServo 는 기본으로 0.01 보다 작은 변화를 무시하는데(5-turn 서보는 18°), 여기서는 0.0005 로 줄였다.
 */
class TimedServo {
    private static final double CACHE_TOLERANCE = 0.0005;

    final NextServo servo;
    private final MotionEstimate estimate;
    private double position = Double.NaN;

    TimedServo(String name, double unknownTravel) {
        servo = new NextServo(name, CACHE_TOLERANCE);
        estimate = new MotionEstimate(unknownTravel);
    }

    /** OpMode 가 바뀌면 실제 위치를 모르는 상태로 되돌린다. */
    void reset() {
        position = Double.NaN;
        estimate.reset();
    }

    void set(double newPosition, double rate) {
        position = newPosition;
        estimate.command(newPosition, rate, MathUtil.now());
        servo.setPosition(newPosition);
    }

    boolean atTarget(double rate, double tolerance) {
        return estimate.distanceToTarget(rate, MathUtil.now()) <= tolerance;
    }

    /** 마지막으로 보낸 위치. 아직 안 보냈으면 NaN. */
    double position() { return position; }
}
