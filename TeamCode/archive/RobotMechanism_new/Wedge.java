package org.firstinspires.ftc.teamcode.RobotMechanism_new;

import com.pedropathing.ivy.Command;

import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;

public class Wedge implements Mechanism {
    final double inPosition = 0;
    final double outPosition = 1;
    NextServo wedge = new NextServo("wedge");

    public Command push(){
        return instant(()->{
            wedge.setPosition(outPosition);
        });
    }
    public Command pull(){
        return instant(()->{
            wedge.setPosition(inPosition);
        });
    }
}
