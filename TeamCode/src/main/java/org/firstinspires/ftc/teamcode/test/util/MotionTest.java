package org.firstinspires.ftc.teamcode.test.util;

import static org.junit.Assert.*;

import org.firstinspires.ftc.teamcode.config.DriveConfig;
import org.firstinspires.ftc.teamcode.util.HeadingHold;
import org.firstinspires.ftc.teamcode.util.MotionEstimate;
import org.junit.Test;

public class MotionTest {
    @Test public void servoEstimateArrivesAfterTravelTime() {
        MotionEstimate m = new MotionEstimate(1.0);
        assertTrue(Double.isInfinite(m.distanceToTarget(0.5, 10)));
        m.command(0.5, 0.5, 10);                                   // 위치를 모름 → 최대 이동량
        assertEquals(0.5, m.distanceToTarget(0.5, 11), 1e-9);
        assertEquals(0, m.distanceToTarget(0.5, 12.1), 1e-9);
        m.command(0.6, 0.5, 13);
        assertEquals(0.1, m.distanceToTarget(0.5, 13), 1e-9);
        m.command(0.5, 0.5, 13.1);                                 // 가는 도중에 되돌림 (0.55 → 0.5)
        assertEquals(0.05, m.distanceToTarget(0.5, 13.1), 1e-9);
    }

    @Test public void headingHoldTurnsShortestWay() {
        HeadingHold h = new HeadingHold();
        double turn = h.update(1, 0, Math.PI, Math.toRadians(-170), 0, 0.02);  // BLUE 드라이버, 목표 180°
        assertTrue("시계 방향 10° 가 가깝다", turn < 0);
    }

    @Test public void headingHoldKeepsHeadingAfterRelease() {
        HeadingHold h = new HeadingHold();
        h.update(0, 1, 0, 0, 0, 0.02);                             // 왼쪽(90°) 보기
        assertEquals(0, h.update(0, 0, 0, 1.0, 2.0, 0.02), 0);     // 놓음, 아직 도는 중
        assertEquals(0, h.update(0, 0, 0, 1.2, 0.1, 0.02), 0);     // 멈춤 → 1.2 rad 기억
        assertEquals(1.2, h.target(), 1e-9);
        assertTrue(h.update(0, 0, 0, 1.0, 0, 0.02) > 0);           // 밀리면 되돌아감
    }

    @Test public void headingOutputIsLimited() {
        double turn = new HeadingHold().update(-1, 0, 0, 0.1, 0, 0.02);
        assertEquals(DriveConfig.HEADING_MAX_TURN, Math.abs(turn), 1e-9);
    }
}
