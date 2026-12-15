package org.firstinspires.ftc.teamcode.util;

import org.firstinspires.ftc.teamcode.config.DriveConfig;

/**
 * 절대 방위 제어. 스틱을 밀면 그 방향을 바라보고, 놓으면 회전이 멈춘 자리의 방향을 계속 지킨다.
 * 결과는 회전 파워 (반시계 +).
 */
public class HeadingHold {
    /** 스틱을 놓은 뒤 회전이 멈췄다고 보는 속도와, 안 멈춰도 포기하는 시간. */
    private static final double SETTLED_RAD_S = 0.3, MAX_COAST_S = 0.4;

    private double target = Double.NaN;
    private boolean aiming;
    private double coastTime;

    public void reset() {
        target = Double.NaN;
        aiming = false;
        coastTime = 0;
    }

    /**
     * @param stickForward 드라이버 쪽에서 본 앞(+), stickLeft 왼쪽(+)
     * @param driverHeading 드라이버가 보는 방향 (필드 좌표, rad)
     */
    public double update(double stickForward, double stickLeft, double driverHeading,
                         double heading, double omega, double dt) {
        if (Math.hypot(stickForward, stickLeft) >= DriveConfig.AIM_STICK_MIN) {
            target = driverHeading + Math.atan2(stickLeft, stickForward);
            aiming = true;
        } else if (aiming) {
            aiming = false;
            target = Double.NaN;
            coastTime = 0;
        }
        if (Double.isNaN(target)) {
            coastTime += dt;
            if (Math.abs(omega) > SETTLED_RAD_S && coastTime < MAX_COAST_S) return 0;
            target = heading;
        }
        double errorDeg = Math.toDegrees(MathUtil.wrapRadians(target - heading));
        if (Math.abs(errorDeg) <= DriveConfig.HEADING_TOLERANCE_DEG) return 0;
        double turn = DriveConfig.HEADING_KP * errorDeg - DriveConfig.HEADING_KD * Math.toDegrees(omega);
        if (Math.abs(turn) < DriveConfig.HEADING_MIN_TURN) {
            turn = Math.signum(errorDeg) * DriveConfig.HEADING_MIN_TURN;
        }
        return MathUtil.clamp(turn, -DriveConfig.HEADING_MAX_TURN, DriveConfig.HEADING_MAX_TURN);
    }

    /** 목표 방향 (rad). 정해지지 않았으면 NaN. */
    public double target() { return target; }
}
