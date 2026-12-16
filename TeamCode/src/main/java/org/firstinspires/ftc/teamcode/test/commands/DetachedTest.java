package org.firstinspires.ftc.teamcode.test.commands;

import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static org.firstinspires.ftc.teamcode.commands.Detached.detached;
import static org.junit.Assert.*;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.commands.Commands;

import org.junit.Before;
import org.junit.Test;

public class DetachedTest {
    private final Object mechanism = new Object();
    private boolean innerDone, innerEnded, afterRan, stop;
    private final Command inner = Command.build().requiring(mechanism)
            .setDone(() -> innerDone).setEnd(c -> innerEnded = true);

    @Before public void reset() { Scheduler.reset(); }

    private static void loop(int n) { for (int i = 0; i < n; i++) Scheduler.execute(); }

    @Test public void waitsForInnerCommandAndDoesNotHoldItsMechanism() {
        Command group = sequential(detached(inner), Commands.instant(() -> afterRan = true));
        assertTrue(group.requirements().isEmpty());
        group.schedule();
        loop(5);
        assertTrue(inner.isScheduled());
        assertFalse("안쪽 명령이 끝나기 전에 넘어가면 안 된다", afterRan);
        innerDone = true;
        loop(5);
        assertTrue(afterRan);
    }

    @Test public void cancelsInnerCommandWhenGroupIsCutOff() {
        race(sequential(detached(inner)), Commands.waitUntil(() -> stop)).schedule();
        loop(3);
        assertTrue(inner.isScheduled());
        stop = true;
        loop(3);
        assertTrue(innerEnded);
        assertFalse(inner.isScheduled());
    }
}
