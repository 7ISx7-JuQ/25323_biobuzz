package org.firstinspires.ftc.teamcode.regressionTest;

import com.pedropathing.math.Pose;
import com.sun.tools.javac.util.List;

import dev.nextftc.robot.Telemetry;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;

@NextTeleop(name = "Regression-Test")
public class RegressionTest extends NextOpMode {
    RegressionRobot robot;
    public static int targetRPM = 1100;
    public static double targetHood = 0;
    public static Pose robotPos = new Pose(0,0);
    public static int targetIndex = 0;

    boolean isControllingRPM = true;
    //blueR,blueL,redR,redL
    List<Pose> targetPoses = List.of(new Pose(3.5,3.5), new Pose(3.5,2.5), new Pose(2.5,2.5), new Pose(2.5,3.5));

    public RegressionTest(RegressionRobot robot){
        super(robot);
        this.robot = robot;
    }

    void input(){
        if(isControllingRPM){
            if(gamepad1.dpad_up && !gamepad1.dpadUpWasPressed()) targetRPM += 10;
            if(gamepad1.dpad_down && !gamepad1.dpadDownWasPressed()) targetRPM -= 10;
            if(gamepad1.dpad_right && !gamepad1.dpadRightWasPressed()) targetRPM += 1;
            if(gamepad1.dpad_left && !gamepad1.dpadLeftWasPressed()) targetRPM -= 1;
        }
        else{
            if(gamepad1.dpad_up && !gamepad1.dpadUpWasPressed()) targetHood += 0.1;
            if(gamepad1.dpad_down && !gamepad1.dpadDownWasPressed()) targetHood -= 0.1;
            if(gamepad1.dpad_right && !gamepad1.dpadRightWasPressed()) targetHood += 0.01;
            if(gamepad1.dpad_left && !gamepad1.dpadLeftWasPressed()) targetHood -= 0.01;
        }
        if(gamepad1.y && !gamepad1.yWasPressed()){
            isControllingRPM = !isControllingRPM;
        }

    }

    @Override
    public void start(){
        robot.regMechanism.shot(()-> targetRPM).schedule();
        robot.regMechanism.setHood(()-> targetHood);
        robot.regMechanism.align(targetPoses.get(targetIndex),()->robotPos).schedule();
    }
    @Override
    public void periodic(){
        input();
        Telemetry.log("RPM",robot.regMechanism.getRPM());
    }
}
