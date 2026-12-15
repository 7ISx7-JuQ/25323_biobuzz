package org.firstinspires.ftc.teamcode.legacy;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name = "Education", group = "TeleOp")
public class Education extends LinearOpMode {

    DcMotor fl,fr,rl,rr;
    IMU imu;

    @Override
    public void runOpMode() throws InterruptedException {
        // TODO: pull your hardware out of the hardwareMap here

        telemetry.addLine("Initialized - waiting for start");
        telemetry.update();

        fl = hardwareMap.get(DcMotor.class,"fl");
        fr = hardwareMap.get(DcMotor.class,"fr");
        rl = hardwareMap.get(DcMotor.class,"rl");
        rr = hardwareMap.get(DcMotor.class,"rr");
        imu = hardwareMap.get(IMU.class,"imu");

        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.RIGHT, RevHubOrientationOnRobot.UsbFacingDirection.UP)));


        fl.setDirection(DcMotorSimple.Direction.REVERSE);
        rl.setDirection(DcMotorSimple.Direction.REVERSE);

        fl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        waitForStart();
        double deno;     //속도 보정값
        imu.resetYaw();  //로봇 앞방향 초기화
        while (opModeIsActive()) {
            double drive = -gamepad1.left_stick_y;//x
            double strafe = gamepad1.left_stick_x;//y


            double turn = getMoveAngle(); //회전할 각도


            double x = strafe*Math.cos(-yaw)-drive*Math.sin(-yaw);  //조종하는 사람기준방향으로 바꾼 x
            double y = strafe*Math.sin(-yaw)+drive*Math.cos(-yaw);  //조종하는 사람기준방향으로 바꾼 y
            deno = Math.max(Math.hypot(x,y)+Math.abs(turn),1);      //속도 보정값

            boolean slowbutton = gamepad1.left_bumper;
            double power =  slowbutton? 0.35 : 0.7;


            fl.setPower((y+x+turn)/deno*power);
            fr.setPower((y-x-turn)/deno*power);
            rl.setPower((y-x+turn)/deno*power);
            rr.setPower((y+x-turn)/deno*power);
        }
    }

    double yaw;  //로봇이 설정한 앞방향
    double slowZone = 20;  //목표각도에 정해진 값(20)만큼 남았을때 속도를 줄이는 구간
    double deadZone = 0.05;  //목표지점에서 정해진값(+-0.05)만큼 차이날때 오차범위 지정구간
    double getMoveAngle(){
        yaw = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES); // 보고있는 방향을 각도로 변환하고 가져옴
        double targetDirection = Math.toDegrees(targetDirection = Math.atan2(-gamepad1.right_stick_y,gamepad1.right_stick_x)); // 목표 방향을 각도로 가져옴
        double moveAngle = targetDirection-yaw;  //움직일 각도 정함
        if(Math.abs(moveAngle) > 180){
            moveAngle -= 360;  //효율적으로 움직이기 위해 180도 초과로 돌경우 -360을 더해 반대반향으로 움직임
        }

        if(Math.abs(moveAngle) > slowZone){
            return Math.signum(moveAngle);   //슬로우존에 안왔으면 회전하는 비율을 moveangle에서 부호를 따와 저장 (+1 or -1)
        }
        else {
            return Math.abs(moveAngle) > deadZone? moveAngle/slowZone : 0; //데드존에 아직 안들어오면 회전하는 비율을 슬로우 존에 들어온 만큼 줄이고 데드존에 들어오면 비율을 0으로 만듬
        }


    }


}
