package org.firstinspires.ftc.teamcode.legacy;

import static  com.pedropathing.ivy.groups.Groups.*;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Edu", group = "TeleOp")
public class Edu extends LinearOpMode {

    DcMotor fl,fr,rl,rr;
    double speed = 0.7;
    @Override
    public void runOpMode() throws InterruptedException {
        // TODO: pull your hardware out of the hardwareMap here

        telemetry.addLine("Initialized - waiting for start");
        telemetry.update();

        waitForStart();

        fl = hardwareMap.get(DcMotor.class,"fl");
        fr = hardwareMap.get(DcMotor.class,"fr");
        rl = hardwareMap.get(DcMotor.class,"rl");
        rr = hardwareMap.get(DcMotor.class,"rr");
        fr.setDirection(DcMotorSimple.Direction.REVERSE);
        rr.setDirection(DcMotorSimple.Direction.REVERSE);

        fl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        while (opModeIsActive()) {
            double drive = -gamepad1.left_stick_y;
            double strafe = gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            double deno = Math.max(Math.hypot(drive,strafe) + Math.abs(turn),1);
            fl.setPower((drive+strafe+turn)/deno*speed);
            fr.setPower((drive-strafe-turn)/deno*speed);
            rl.setPower((drive-strafe+turn)/deno*speed);
            rr.setPower((drive+strafe-turn)/deno*speed);
        }
    }


    public Command testCommand(){
        return sequential(
                parallel(
                        sequential(),
                        sequential()
                )
        );
    }
}
