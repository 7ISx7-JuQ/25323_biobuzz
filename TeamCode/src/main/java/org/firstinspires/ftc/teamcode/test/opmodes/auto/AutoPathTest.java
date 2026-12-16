package org.firstinspires.ftc.teamcode.test.opmodes.auto;

import static org.junit.Assert.*;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.config.AutoConfig;
import org.firstinspires.ftc.teamcode.config.FieldConstants;
import org.firstinspires.ftc.teamcode.config.ShotTables;
import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.game.BallType;
import org.firstinspires.ftc.teamcode.game.HiveCell;
import org.firstinspires.ftc.teamcode.opmodes.auto.ShootCollectShootPark;
import org.firstinspires.ftc.teamcode.shooting.HiveAimSolver;
import org.firstinspires.ftc.teamcode.shooting.ShotPlan;
import org.junit.Test;

/** 오토 위치를 바꿨을 때 벽·HIVE·상대 진영에 걸리지 않는지 미리 잡는다. 로봇 = 18 in 정사각형. */
public class AutoPathTest {
    private static final double HALF = 9;

    private static final Pose START = AutoConfig.start();
    private static final Pose SHOOT1 =
            AutoConfig.pose(AutoConfig.SHOOT1_X, AutoConfig.SHOOT1_Y, AutoConfig.SHOOT1_HEADING);
    private static final Pose APPROACH =
            AutoConfig.pose(AutoConfig.FLOWER_APPROACH_X, AutoConfig.FLOWER_Y, AutoConfig.FLOWER_HEADING);
    private static final Pose FLOWER =
            AutoConfig.pose(AutoConfig.FLOWER_X, AutoConfig.FLOWER_Y, AutoConfig.FLOWER_HEADING);
    private static final Pose SHOOT2 =
            AutoConfig.pose(AutoConfig.SHOOT2_X, AutoConfig.SHOOT2_Y, AutoConfig.SHOOT2_HEADING);
    private static final Pose SHOOT2_FAR =
            AutoConfig.pose(AutoConfig.SHOOT2_FAR_X, AutoConfig.SHOOT2_FAR_Y, AutoConfig.SHOOT2_HEADING);

    /** 로봇 네 변 위의 점이 모두 자기 진영 안, HIVE 프레임 밖이어야 한다. */
    private static void assertClear(String name, Path path) {
        for (int i = 0; i <= 50; i++) {
            Pose p = path.get(i / 50.0);
            for (double u = -HALF; u <= HALF; u += 1.5) {
                for (double[] c : new double[][]{{u, HALF}, {u, -HALF}, {HALF, u}, {-HALF, u}}) {
                    double cos = Math.cos(p.heading()), sin = Math.sin(p.heading());
                    double x = p.x() + c[0] * cos - c[1] * sin, y = p.y() + c[0] * sin + c[1] * cos;
                    String where = String.format("%s t=%.2f 로봇 중심 %s", name, i / 50.0, p);
                    assertTrue(where + " 벽", x >= 0 && y >= 0 && y <= FieldConstants.SIZE);
                    assertTrue(where + " 상대 진영 (G402)", x < FieldConstants.CENTER);
                    assertFalse(where + " HIVE 프레임",
                            Math.abs(x - FieldConstants.CENTER) < FieldConstants.FRAME_WIDTH / 2
                                    && Math.abs(y - FieldConstants.CENTER) < FieldConstants.FRAME_DEPTH / 2);
                }
            }
        }
    }

    @Test public void drivingPathsAreClear() {
        assertClear("시작→발사1", ShootCollectShootPark.straight(START, SHOOT1));
        assertClear("발사1→플라워 앞", ShootCollectShootPark.straight(SHOOT1, APPROACH));
        assertClear("플라워 진입", ShootCollectShootPark.straight(APPROACH, FLOWER));
        assertClear("플라워→발사2", ShootCollectShootPark.straight(FLOWER, SHOOT2));
        assertClear("플라워→발사2(반대쪽)", ShootCollectShootPark.straight(FLOWER, SHOOT2_FAR));
    }

    /** 주차는 시간이 되면 어디서든 시작될 수 있다. */
    @Test public void parkingIsClearFromEveryStop() {
        for (Pose from : new Pose[]{START, SHOOT1, APPROACH, FLOWER, SHOOT2, SHOOT2_FAR}) {
            assertClear("주차 from " + from, ShootCollectShootPark.park(from, Alliance.RED));
        }
    }

    @Test public void parkedRobotTouchesZoneButNotWall() {
        double left = AutoConfig.PARK_X - HALF;
        assertTrue(left > 0 && left < FieldConstants.LOADING_ZONE_DEPTH);
        assertTrue(AutoConfig.PARK_Y > FieldConstants.LOADING_ZONE_MIN_Y
                && AutoConfig.PARK_Y < FieldConstants.LOADING_ZONE_MAX_Y);
    }

    @Test public void shootingPositionsCanActuallyShoot() {
        assertCanShoot(SHOOT1, HiveCell.AUDIENCE);
        assertCanShoot(SHOOT2, HiveCell.AUDIENCE);
        assertCanShoot(SHOOT2_FAR, HiveCell.FAR);
    }

    private static void assertCanShoot(Pose pose, HiveCell cell) {
        ShotPlan plan = HiveAimSolver.solve(pose, Velocity.zero(),
                FieldConstants.cellOpening(Alliance.RED, cell), ShotTables.of(BallType.POLLEN));
        assertNull(pose + ": " + plan.blockedReason, plan.blockedReason);
    }
}
