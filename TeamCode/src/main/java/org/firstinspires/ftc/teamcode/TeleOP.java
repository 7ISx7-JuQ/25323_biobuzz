package org.firstinspires.ftc.teamcode;

import androidx.annotation.NonNull;

import com.qualcomm.hardware.modernrobotics.ModernRoboticsI2cColorSensor;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import java.util.List;

import dev.nextftc.hardware.RobotController;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.opmode.OpModeHook;

@NextTeleop(name = "teleop")
public class TeleOP extends NextOpMode {
    Robot robot;
    public TeleOP(Robot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
    }


    @Override
    public void start(){
        robot.Intake.init();
        robot.Move.init();
        robot.Shooter.init();

        robot.Move.move(gamepad1).schedule();
        robot.Intake.intake(gamepad2).schedule();
        robot.Shooter.Shoot(gamepad2).schedule();
        robot.Shooter.StopShoot(gamepad2).schedule();
    }

    @Override
    public void periodic(){

    }
}
