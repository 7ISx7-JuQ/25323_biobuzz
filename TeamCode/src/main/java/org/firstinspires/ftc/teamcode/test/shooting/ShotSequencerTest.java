package org.firstinspires.ftc.teamcode.test.shooting;

import static org.junit.Assert.*;

import org.firstinspires.ftc.teamcode.shooting.ShotSequencer;
import org.firstinspires.ftc.teamcode.shooting.ShotSequencer.Feed;
import org.firstinspires.ftc.teamcode.shooting.ShotSequencer.State;
import org.junit.Before;
import org.junit.Test;

public class ShotSequencerTest {
    private final ShotSequencer s = new ShotSequencer();
    private final ShotSequencer.Inputs in = new ShotSequencer.Inputs();

    @Before public void ready() {
        in.aimReady = in.speedReady = in.speedOk = in.frontPresent = in.anyBall = in.ballAllowed = true;
    }

    private void reachFeeding() {
        s.update(in);
        assertEquals(State.OPENING, s.state());
        assertEquals("블로커가 열리기 전에는 급탄하지 않는다", Feed.STOP, s.feed(in));
        in.gateOpened = true;
        s.update(in);
        assertEquals(State.FEEDING, s.state());
        assertEquals(Feed.FIRE, s.feed(in));
    }

    @Test public void staysClosedUntilSpeedReady() {
        in.speedReady = false;
        s.update(in);
        assertFalse(s.gateOpen());
        assertEquals(Feed.STOP, s.feed(in));
    }

    @Test public void pausesFeedWhileSpeedRecovers() {
        reachFeeding();
        in.speedReady = in.speedOk = false;
        s.update(in);
        assertEquals(State.RECOVERING, s.state());
        assertTrue(s.gateOpen());
        assertEquals(Feed.STOP, s.feed(in));
        in.speedReady = in.speedOk = true;
        s.update(in);
        assertEquals(State.FEEDING, s.state());
    }

    @Test public void closesGateWhenAimIsLostOrOpponentBallIsNext() {
        reachFeeding();
        in.aimReady = false;
        s.update(in);
        assertFalse(s.gateOpen());
        in.aimReady = true;
        reachFeeding();
        in.ballAllowed = false;
        s.update(in);
        assertFalse(s.gateOpen());
    }

    @Test public void mixedLoadClosesGateBetweenShotsAndIndexesNextBall() {
        in.mixed = true;
        reachFeeding();
        in.frontPresent = false;
        s.update(in);
        assertFalse(s.gateOpen());
        assertEquals(Feed.INDEX, s.feed(in));
    }

    @Test public void sameTypeKeepsFeedingAcrossGap() {
        reachFeeding();
        in.frontPresent = false;
        s.update(in);
        assertEquals(Feed.FIRE, s.feed(in));
    }

    @Test public void stopsWhenEmpty() {
        reachFeeding();
        in.frontPresent = in.anyBall = false;
        s.update(in);
        assertFalse(s.gateOpen());
        assertEquals(Feed.STOP, s.feed(in));
    }
}
