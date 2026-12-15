package org.firstinspires.ftc.teamcode.shooting;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;

import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/**
 * HIVE CELL 조준 계산 (하드웨어 없음, 단위 테스트 대상).
 *
 * 이동 중 발사: 공은 로봇 속도를 그대로 가지고 날아가므로, 비행 시간 동안 밀리는 만큼 목표를 반대로 옮겨서 조준한다.
 *   가상 목표 = 실제 목표 − 터렛 속도 × 비행 시간
 * 비행 시간은 가상 목표까지의 거리로 정해지므로 몇 번 반복해서 맞춘다.
 */
public final class HiveAimSolver {
    private static final int ITERATIONS = 4;

    private HiveAimSolver() { }

    /** @param velocity 필드 좌표 속도 (inch/s, rad/s)
     *  @param opening  CELL 입구 중심. heading = 입구가 바라보는 방향 */
    public static ShotPlan solve(Pose robot, Velocity velocity, Pose opening, ShotTable table) {
        // 지연 시간만큼 앞의 자세로 계산
        double dt = ShooterConfig.LATENCY_S;
        double heading = robot.heading() + velocity.omega * dt;
        double cos = Math.cos(heading), sin = Math.sin(heading);
        double offX = ShooterConfig.TURRET_OFFSET_X * cos - ShooterConfig.TURRET_OFFSET_Y * sin;
        double offY = ShooterConfig.TURRET_OFFSET_X * sin + ShooterConfig.TURRET_OFFSET_Y * cos;
        double turretX = robot.x() + velocity.vx * dt + offX;
        double turretY = robot.y() + velocity.vy * dt + offY;

        // 로봇이 돌면 중심에서 벗어난 터렛도 움직인다 (ω × r)
        double vx = velocity.vx - velocity.omega * offY;
        double vy = velocity.vy + velocity.omega * offX;
        double lead = ShooterConfig.SHOOT_ON_MOVE ? ShooterConfig.LEAD_GAIN : 0;

        double dx = opening.x() - turretX, dy = opening.y() - turretY;
        double distance = Math.hypot(dx, dy);
        double aimX = dx, aimY = dy;
        for (int i = 0; i < ITERATIONS; i++) {
            double t = table.get(Math.hypot(aimX, aimY)).flightTime * lead;
            aimX = dx - vx * t;
            aimY = dy - vy * t;
        }
        double aimDistance = Math.hypot(aimX, aimY);
        ShotParameters shot = table.get(aimDistance);
        double angle = MathUtil.wrapRadians(Math.atan2(aimY, aimX) - heading);

        // 입구 바깥 방향으로 얼마나 떨어져 있는지. 작거나 음수면 CELL 옆·뒤쪽이다.
        double front = -dx * Math.cos(opening.heading()) - dy * Math.sin(opening.heading());
        double maxSpeed = ShooterConfig.SHOOT_ON_MOVE
                ? ShooterConfig.MAX_MOVING_SPEED : ShooterConfig.MAX_STATIONARY_SPEED;
        String blocked = null;
        if (front < ShooterConfig.MIN_FRONT_DISTANCE) blocked = "CELL 입구 앞이 아님";
        else if (!table.inRange(aimDistance)) blocked = "사거리 밖";
        else if (Math.hypot(vx, vy) > maxSpeed) blocked = "너무 빠름";
        return new ShotPlan(angle, shot.rpm, shot.hood, distance, blocked);
    }
}
