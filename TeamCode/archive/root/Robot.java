package org.firstinspires.ftc.teamcode;


import org.firstinspires.ftc.teamcode.RobotMechanism_new.Intake;
import org.firstinspires.ftc.teamcode.RobotMechanism_new.Move;
import org.firstinspires.ftc.teamcode.RobotMechanism_new.Shooter;
import org.firstinspires.ftc.teamcode.RobotMechanism_new.Wedge;

import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;

public class Robot implements NextRobot {
    Intake intake = new Intake();
    Move move = new Move();
    Shooter shooter = new Shooter();
    Wedge wedge = new Wedge();

    @Override
    public Set<Mechanism> getMechanisms() {return Set.of(
            move,
            intake,
            shooter,
            wedge
    );}
}
