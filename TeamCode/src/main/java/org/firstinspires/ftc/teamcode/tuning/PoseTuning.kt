package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.math.normalizeAngle
import java.lang.Math.toRadians

//@Config
object PoseTuning {
    @JvmField var startLeftX = 38.0
    @JvmField var startRightX = -14.0
    @JvmField var startY = 63.0
    @JvmField var startH = toRadians(0.0)

    @JvmField var highbasketPose = Pose2D(58.0, 55.0, toRadians(-45.0).normalizeAngle())
    @JvmField var firstSamplePose = Pose2D(0.0,0.0, toRadians(0.0))

    @JvmField var startPose = SparkFunOTOS.Pose2D(PoseTuning.startLeftX, PoseTuning.startY, startH)

    @JvmField var startTurnPose: Pose2D = Pose2D(startPose.x, startPose.y - 15, toRadians(0.0))
    @JvmField var readyPushPose: Pose2D = Pose2D(35.0, 12.0, toRadians(-90.0))
    @JvmField var pushFirstSamplePose: Pose2D = Pose2D(readyPushPose.x + 12.0, readyPushPose.y, toRadians(-90.0))
    @JvmField var readyPushFirstInNetPose: Pose2D = Pose2D(pushFirstSamplePose.x, pushFirstSamplePose.y + 24.0, toRadians(-90.0))
    @JvmField var pushFirstInNetPose: Pose2D = Pose2D(55.0, 55.0, toRadians(-135.0))
    @JvmField var readyPushSecondSamplePose: Pose2D = Pose2D(startPose.x, readyPushPose.y, toRadians(-90.0))
    @JvmField var pushSecondSamplePose: Pose2D = Pose2D(readyPushSecondSamplePose.x + 20, readyPushSecondSamplePose.y, toRadians(-90.0))
    @JvmField var pushInNetPose: Pose2D = Pose2D(pushSecondSamplePose.x, startPose.y - 8, toRadians(-90.0))
    @JvmField var pushThirdSamplePose: Pose2D = Pose2D(pushSecondSamplePose.x + 5.0, pushSecondSamplePose.y, toRadians(-90.0))
    @JvmField var pushThirdInNetPose: Pose2D = Pose2D(pushThirdSamplePose.x, pushInNetPose.y, toRadians(-90.0))
}