package org.firstinspires.ftc.teamcode;


import org.firstinspires.ftc.teamcode.RobotMechanism_new.Intake;
import org.firstinspires.ftc.teamcode.RobotMechanism_new.Move;
import org.firstinspires.ftc.teamcode.RobotMechanism_new.Shooter;
import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.robot.opmode.NextTeleop;

public class Robot implements NextRobot {
    Intake Intake = new Intake();
    Move Move = new Move();
    Shooter Shooter = new Shooter();

    @Override
    public Set<Mechanism> getMechanisms() {return Set.of(
            Move,
            Intake,
            Shooter
    );}
}
