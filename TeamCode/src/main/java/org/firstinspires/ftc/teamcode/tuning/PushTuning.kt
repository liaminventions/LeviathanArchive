package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import com.acmerobotics.roadrunner.geometry.Pose2d
import com.qualcomm.robotcore.hardware.PIDCoefficients

@Config
object PushTuning {
    val startPose = Pose2d(38.0, 63.0, Math.toRadians(0.0))
    val startLeftX = 38.0
    val startRightX = -36.0
    val startY = 63.0
    val startH = Math.toRadians(0.0)

    val startTurnPose = Pose2d(startPose.x, startPose.y - 15, Math.toRadians(0.0))
    val readyPushPose = Pose2d(35.0, 12.0, Math.toRadians(-90.0))
    val pushFirstSamplePose =
        Pose2d(readyPushPose.x + 12.0, readyPushPose.y, Math.toRadians(-90.0))
    val readyPushFirstInNetPose =
        Pose2d(pushFirstSamplePose.x, pushFirstSamplePose.y + 24.0, Math.toRadians(-90.0))
    val pushFirstInNetPose = Pose2d(55.0, 55.0, Math.toRadians(-135.0))
    val readyPushSecondSamplePose = Pose2d(startPose.x, readyPushPose.y, Math.toRadians(90.0))
    val pushSecondSamplePose = Pose2d(
        readyPushSecondSamplePose.x + 20,
        readyPushSecondSamplePose.y,
        Math.toRadians(90.0)
    )
    val pushInNetPose = Pose2d(pushSecondSamplePose.x, startPose.y - 8, Math.toRadians(90.0))
    val pushThirdSamplePose =
        Pose2d(pushSecondSamplePose.x + 5.0, pushSecondSamplePose.y, Math.toRadians(90.0))
    val pushThirdInNetPose =
        Pose2d(pushThirdSamplePose.x, pushInNetPose.y, Math.toRadians(90.0))
}