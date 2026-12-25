package org.firstinspires.ftc.teamcode.RobotMechanism_new;
import com.pedropathing.ivy.Command;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;
import dev.nextftc.hardware.actuators.NextServo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.hardware.sensors.NextIMU;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.drive.DriveCommands;

public class Intake implements Mechanism {


    NextMotor intake = new NextMotor("intake");

    ElapsedTime time = new ElapsedTime();

    public void init(){

        intake.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);

    }

    public Command intake(Gamepad gamepad2) {
        return infinite(() ->
        {
            boolean intakebutton = gamepad2.a;
            double power = intakebutton ? 0.7 : 0;

            intake.setThrottle(power);


        });
    }

    public Command unintake(Gamepad gamepad2) {
        return infinite(() ->
        {
            boolean unintakebutton = gamepad2.y;
            double power = unintakebutton ? -0.7 : 0;

            intake.setThrottle(power);


        });
    }
}
