package org.firstinspires.ftc.teamcode.robot;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.config.FlowerConfig;
import org.firstinspires.ftc.teamcode.game.Alliance;
import org.firstinspires.ftc.teamcode.game.HiveCell;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/** OpMode 가 바뀌어도 이어지는 경기 정보 (로봇 앱이 켜져 있는 동안 유지). */
public final class MatchState {
    /** 앞 OpMode 가 끝나고 이 시간(초) 안에 시작해야 위치를 이어받는다. 지난 경기 값을 쓰지 않기 위한 것. */
    private static final double HANDOFF_S = 60;

    private static Alliance alliance = Alliance.RED;
    private static HiveCell upCell = Alliance.RED.initialUpCell();
    private static Pose lastPose;
    private static double lastPoseTime;
    private static double teleopStart = Double.NaN;

    private MatchState() { }

    public static Alliance alliance() { return alliance; }

    /** 경기를 처음 상태로: 동맹을 정하고, 위를 향한 CELL 과 저장된 위치를 되돌린다. */
    public static void setAlliance(Alliance a) {
        alliance = a;
        upCell = a.initialUpCell();
        lastPose = null;
    }

    public static HiveCell upCell() { return upCell; }
    public static void toggleUpCell() { upCell = upCell.other(); }

    public static void savePose(Pose pose) {
        lastPose = pose;
        lastPoseTime = MathUtil.now();
    }

    /** 방금 끝난 OpMode(오토, 또는 중간에 다시 켠 TeleOp)의 마지막 위치. 없거나 오래됐으면 null. */
    public static Pose recentPose() {
        return lastPose != null && MathUtil.now() - lastPoseTime < HANDOFF_S ? lastPose : null;
    }

    public static void startAuto() { teleopStart = Double.NaN; }
    public static void startTeleop() { teleopStart = MathUtil.now(); }

    /** 플라워에 넣어도 되는 시간인지 (G410: 마지막 60초). 오토에서는 항상 false. */
    public static boolean flowerUnlocked() {
        if (!FlowerConfig.TIME_LOCK) return true;
        return MathUtil.now() - teleopStart >= FlowerConfig.UNLOCK_AFTER_S;   // NaN 이면 false
    }
}
