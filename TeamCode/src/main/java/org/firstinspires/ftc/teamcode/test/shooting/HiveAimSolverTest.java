package org.firstinspires.ftc.teamcode.test.shooting;

import static org.junit.Assert.*;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;

import org.firstinspires.ftc.teamcode.config.FieldConstants;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.game.HiveCell;
import org.firstinspires.ftc.teamcode.shooting.HiveAimSolver;
import org.firstinspires.ftc.teamcode.shooting.ShotPlan;
import org.firstinspires.ftc.teamcode.shooting.ShotTable;
import org.junit.Test;

public class HiveAimSolverTest {
    private static final Velocity STILL = Velocity.zero();
    private final ShotTable table = new ShotTable().add(30, 2800, 0.4, 0.5).add(90, 3400, 0.6, 0.9);
    private final Pose redCell = FieldConstants.cellOpening(Alliance.RED, HiveCell.AUDIENCE);

    @Test public void aimsStraightAheadWhenFacingCell() {
        ShotPlan p = HiveAimSolver.solve(new Pose(redCell.x(), 10, Math.PI / 2), STILL, redCell, table);
        assertEquals(0, p.turretAngle, 1e-9);
        assertEquals(redCell.y() - 10, p.distance, 1e-9);
        assertTrue(p.allowed());
    }

    @Test public void turretAngleCompensatesRobotHeading() {
        ShotPlan p = HiveAimSolver.solve(new Pose(redCell.x(), 10, Math.PI), STILL, redCell, table);
        assertEquals(-Math.PI / 2, p.turretAngle, 1e-9);
    }

    @Test public void blueIsRotatedCopyOfRed() {
        Pose red = new Pose(40, 14, 1.0), blue = FieldConstants.forAlliance(red, Alliance.BLUE);
        ShotPlan a = HiveAimSolver.solve(red, STILL, redCell, table);
        ShotPlan b = HiveAimSolver.solve(blue, STILL,
                FieldConstants.cellOpening(Alliance.BLUE, Alliance.BLUE.initialUpCell()), table);
        assertEquals(a.turretAngle, b.turretAngle, 1e-9);
        assertEquals(a.distance, b.distance, 1e-9);
    }

    @Test public void blocksShotsFromWrongSideAndOutOfRange() {
        assertFalse(HiveAimSolver.solve(new Pose(redCell.x(), 120, 0), STILL, redCell, table).allowed());
        assertFalse(HiveAimSolver.solve(new Pose(redCell.x(), 40, 0), STILL, redCell, table).allowed());
        assertFalse(HiveAimSolver.solve(new Pose(redCell.x(), 10, 0), new Velocity(0, 60, 0), redCell, table).allowed());
    }

    /** 보정이 맞다면: 발사 위치 + (공의 수평 속도 + 로봇 속도) × 비행 시간 = CELL. */
    @Test public void movingShotLandsOnTarget() {
        double vx = 25, vy = -10;
        Pose robot = new Pose(50, 12, 0.7);
        ShotPlan p = HiveAimSolver.solve(robot, new Velocity(vx, vy, 0), redCell, table);
        assertTrue(p.allowed());
        double x0 = robot.x() + vx * ShooterConfig.LATENCY_S, y0 = robot.y() + vy * ShooterConfig.LATENCY_S;
        // 계획한 RPM 으로부터 정지 상태 사거리와 비행 시간을 되찾는다
        double range = 30 + (p.rpm - 2800) / 10, t = 0.5 + (range - 30) / 60 * 0.4;
        double dir = robot.heading() + p.turretAngle;
        assertEquals(redCell.x(), x0 + Math.cos(dir) * range + vx * t, 0.2);
        assertEquals(redCell.y(), y0 + Math.sin(dir) * range + vy * t, 0.2);
    }

    @Test public void tableInterpolatesAndClamps() {
        assertEquals(3100, table.get(60).rpm, 1e-9);
        assertEquals(2800, table.get(5).rpm, 1e-9);
        assertEquals(3400, table.get(500).rpm, 1e-9);
    }
}
