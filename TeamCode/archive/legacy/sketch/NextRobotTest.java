package org.firstinspires.ftc.teamcode.legacy.sketch;

import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;

public class NextRobotTest implements NextRobot{
    TestMechanism test = new TestMechanism();
    @Override
    public Set<Mechanism> getMechanisms() {
        return Set.of(test);
    }
}