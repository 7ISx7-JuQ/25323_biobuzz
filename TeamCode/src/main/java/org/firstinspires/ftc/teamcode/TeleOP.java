package org.firstinspires.ftc.teamcode;

import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;

@NextTeleop(name = "teleop")
public class TeleOP extends NextOpMode {
    Robot robot;

    CommandGamepad gamepad = new CommandGamepad(gamepad2);
    boolean wedgeIsOut = false;
    public TeleOP(Robot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
    }


    @Override
    public void start(){
        robot.intake.init();
        robot.move.init();
        robot.shooter.init();

        robot.move.move(gamepad1).schedule();
        robot.intake.intake(gamepad2).schedule();
        robot.shooter.Shoot(gamepad2).schedule();
        robot.shooter.StopShoot(gamepad2).schedule();
    }

    @Override
    public void periodic(){
        if(wedgeIsOut){
            gamepad.leftBumper().onTrue(robot.wedge.pull());
            wedgeIsOut = false;
        }
        else{
            gamepad.leftBumper().onTrue(robot.wedge.push());
            wedgeIsOut = true;
        }
    }
}
