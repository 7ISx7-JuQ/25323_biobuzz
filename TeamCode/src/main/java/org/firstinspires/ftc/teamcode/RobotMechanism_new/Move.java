package org.firstinspires.ftc.teamcode.RobotMechanism_new;

import com.pedropathing.ivy.Command;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.hardware.sensors.NextIMU;
import dev.nextftc.robot.Mechanism;

public class Move implements Mechanism {

    NextMotor rl = new NextMotor("rl");
    NextMotor rr = new NextMotor("rr");
    NextMotor fl = new NextMotor("fl");
    NextMotor fr = new NextMotor("fr");

    double yaw;

    double deno;

    NextIMU imu = new NextIMU();



    double slowzone = 20;
    double deadzone = 0.05;


    public void init(){

        fl.setDirection(NextMotor.Direction.REVERSE);
        rl.setDirection(NextMotor.Direction.REVERSE);

        rl.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
        rr.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
        fl.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);


        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.RIGHT , RevHubOrientationOnRobot.UsbFacingDirection.UP)));


    }



    double spin(Gamepad gamepad)
    {

        double yaw = imu.getYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
        double target = Math.toDegrees(Math.atan2(-gamepad.left_stick_y,gamepad.left_stick_x));

        double moveAngle = target - yaw;
        if(moveAngle > 180)
        {
            moveAngle = moveAngle -360;
        }

        if(Math.abs(moveAngle) > slowzone)
        {
            return Math.signum(moveAngle);
        }
        else{
            return Math.abs(moveAngle) > deadzone? moveAngle/slowzone : 0;
        }
    }

    public Command move(Gamepad gamepad1){
        return infinite(()->
        {
            double drive = -gamepad1.left_stick_y;
            double strafe = gamepad1.left_stick_x;
            double turn =  spin(gamepad1);


            double x = strafe*Math.cos(-yaw)-drive*Math.sin(-yaw);
            double y = strafe*Math.sin(yaw)+drive*Math.cos(yaw);
            deno = Math.max(Math.hypot(x,y)+Math.abs(turn),1);

            boolean slowbutton = gamepad1.left_bumper;
            double power =  slowbutton? 0.35 : 0.7;

            fl.setThrottle((y+x+turn)/deno*power);
            fr.setThrottle((y-x-turn)/deno*power);
            rl.setThrottle((y-x+turn)/deno*power);
            rr.setThrottle((y+x-turn)/deno*power);
        });
    }
}
