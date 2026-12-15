package org.firstinspires.ftc.teamcode.regressionTest;

import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;

public class RegressionRobot implements NextRobot {
    RegressionMechanism regMechanism = new RegressionMechanism();

    @Override
    public Set<Mechanism> getMechanisms(){
        return Set.of(regMechanism);
    }
}
