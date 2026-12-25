package org.firstinspires.ftc.teamcode.opmodes.auto;

import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.robot.BiobuzzRobot;

import dev.nextftc.robot.opmode.NextAutonomous;

@NextAutonomous(name = "BLUE 발사-수거-발사-주차", group = "Competition", preselectTeleop = CompetitionAuto.TELEOP)
public class BlueAuto extends CompetitionAuto {
    public BlueAuto(BiobuzzRobot robot) { super(robot, Alliance.BLUE); }
}
