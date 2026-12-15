package org.firstinspires.ftc.teamcode.RobotMechanism_new;

import com.bylazar.gamepad.GamepadBuildMetaData;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.localizers.OTOSLocalizer;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.hardware.sensors.NextIMU;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.units.measuretypes.AngularVelocity;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.commands.Commands.*;
import static dev.nextftc.units.Units.Degrees;
import static dev.nextftc.units.Units.DegreesPerSecond;
import static dev.nextftc.units.Units.Radians;
import static dev.nextftc.units.Units.getDegrees;

import com.qualcomm.hardware.sparkfun.SparkFunOTOS;


public class Shooter implements Mechanism {
    NextMotor shooter = new NextMotor("shooter");
    NextMotor intake = new NextMotor("intake");
    NextServo turretspin= new NextServo("turretspin");
    NextServo shootcover = new NextServo("shootcover");
    SparkFunOTOS otos;
    SparkFunOTOS.Pose2D position = otos.getPosition();
    double RPM;

    ElapsedTime time = new ElapsedTime();


    public void init(){

        shooter.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
        shooter.setAbsolutePositionSetpoint(Degrees.of(0));
    }

    public Command Shoot (Gamepad gamepad2) //누르는 중일때
    {
        return sequential(
                instant(() -> shooter.setVelocitySetpoint(DegreesPerSecond.of(RPM(3000)))),
                waitMs(700),
                instant(() -> shooter.setVelocitySetpoint(DegreesPerSecond.of(RPM(5000)))),
                waitMs(700),
                instant(() -> shooter.setVelocitySetpoint(DegreesPerSecond.of(RPM(6000)))),
                waitMs(200),
                instant(() -> shootcover.setPosition(0.5)),
                instant(() -> intake.setThrottle(0.7))
        );
    }

    public Command StopShoot(Gamepad gamepad2)  //버튼을 그만 누를떄
    {
        return sequential(
        waitMs(2000),
                instant(() -> shooter.setVelocitySetpoint(DegreesPerSecond.of(RPM(0)))),
                instant(() -> shootcover.setPosition(0)),
                instant(() -> intake.setThrottle(0)),
                waitMs(1000),
                instant(() -> shooter.setVelocitySetpoint(DegreesPerSecond.of(RPM(2000))))
        );
    }

    public double RPM(double rpm)
    {
        return rpm*6;
    }

    public Command RedTurretSpin() {
        return infinite(() ->
        {
            double CurrentAngle = 0;
            double RedHubX = -12.75, RedHubY = 0;
            double turretY = position.x, turretX = position.y;

            double targetAngle = Math.atan2(
                    RedHubY - turretY,
                    RedHubX - turretX
            );

            shooter.setAbsolutePositionSetpoint(Radians.of(targetAngle));

        });
    }

    public Command BlueTurretSpin() {
        return infinite(() ->
        {
            double CurrentAngle = 0;
            double BlueHubX = 12.75, BlueHubY = 0;
            double turretY = position.y, turretX = position.x;

            double targetAngle = Math.atan2(
                    BlueHubY - turretY,
                    BlueHubX - turretX
            );

            shooter.setAbsolutePositionSetpoint(Radians.of(targetAngle));

        });
    }
}
