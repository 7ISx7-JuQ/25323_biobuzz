package org.firstinspires.ftc.teamcode.legacy.sketch;

import dev.nextftc.robot.Telemetry;
import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;

@NextTeleop(name ="RPM 측정")
public class NextOpModeTest  extends NextOpMode {
    NextRobotTest robot;
    int targetRPM = 1000;
    public NextOpModeTest(NextRobotTest robot){
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
    }

    void setTargetRPM(){
        if(gamepad1.dpad_up && !gamepad1.dpadUpWasPressed()) targetRPM += 10;
        if(gamepad1.dpad_down && !gamepad1.dpadDownWasPressed()) targetRPM -= 10;
        if(gamepad1.dpad_left && !gamepad1.dpadLeftWasPressed()) targetRPM -= 1;
        if(gamepad1.dpad_right && !gamepad1.dpadRightWasPressed()) targetRPM += 1;
    }
    @Override
    public void start(){
        robot.test.shot(()->targetRPM).schedule();
    }

    @Override
    public void periodic(){
        Telemetry.log("Status", "Running");
        setTargetRPM();
    }
}
