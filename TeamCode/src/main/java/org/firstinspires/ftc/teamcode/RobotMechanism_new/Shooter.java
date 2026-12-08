package org.firstinspires.ftc.teamcode.RobotMechanism_new;

import com.pedropathing.ivy.Command;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngularVelocity;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.hardware.sensors.NextIMU;
import dev.nextftc.robot.Mechanism;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.commands.Commands.*;


public class Shooter implements Mechanism {
    NextMotor shooter = new NextMotor("shooter");
    NextMotor intake = new NextMotor("intake");
    NextServo turretspin= new NextServo("turretspin");
    NextServo shootcover = new NextServo("shootcover");
    double RPM;

    ElapsedTime time = new ElapsedTime();

    void init(){

        shooter.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
    }

    public Command shoot (Gamepad gamepad2)
    {
        return sequential(
                instant(() -> shooter.setVelocitySetpoint(RPM(3000))),
                waitMs(500),
                instant(() -> shooter.setThrottle(0.66)),
                waitMs(500),
                instant(() -> shooter.setThrottle(0.99)),
                waitMs(200),
                instant(() -> shootcover.setPosition(0.5)),
                instant(() -> intake.setThrottle(0.7)),

                waitMs(2000),
                instant(() -> shooter.setThrottle(0)),
                instant(() -> shootcover.setPosition(0)),
                instant(() -> intake.setThrottle(0))
        );
    }

    public AngularVelocity RPM(AngularVelocity rpm)
    {
        return rpm*6;
    }

    public Command turretspin(Gamepad gamepad1) {
        return infinite(() ->
        {
            double currentangle = 0;

            if (gamepad1.right_stick_x > 0.7) {
                currentangle = currentangle + 0.03;
            }

            if (gamepad1.right_stick_x < -0.7) {
                currentangle = currentangle + -0.03;
            }

            turretspin.setPosition(currentangle);
        });
    }
}
