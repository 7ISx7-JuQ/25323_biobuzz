package org.firstinspires.ftc.teamcode;

import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;

@NextTeleop(name = "MoveTest")
public class MoveTest extends NextOpMode {
    MoveTestRobot robot;
    public MoveTest(MoveTestRobot robot){
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
    }
    @Override
    public void start(){
        robot.move.init();

        robot.move.move(gamepad1).schedule();
    }

    @Override
    public void periodic(){

    }
}
