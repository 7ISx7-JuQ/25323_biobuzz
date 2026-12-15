package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.RobotMechanism_new.Move;

import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;

public class MoveTestRobot implements NextRobot {
    Move move = new Move();
    @Override
    public Set<Mechanism> getMechanisms(){
        return Set.of(move);
    }
}
