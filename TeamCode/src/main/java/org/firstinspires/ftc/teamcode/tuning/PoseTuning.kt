package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.math.normalizeAngle
import java.lang.Math.toRadians

@Config
object PoseTuning {
    @JvmField var startLeftX = 38.0
    @JvmField var startRightX = -36.0
    @JvmField var startY = 63.0
    @JvmField var startH = toRadians(-90.0)

    @JvmField var highbasketPose = Pose2D(58.0, 55.0, toRadians(-45.0).normalizeAngle())
    @JvmField var firstSamplePose = Pose2D(0.0,0.0, toRadians(0.0))

    @JvmField var readyPushPose = Pose2D(0.0,0.0, toRadians(90.0))
    @JvmField var pushFirstSamplePose = Pose2D(0.0,0.0, toRadians(135.0).normalizeAngle())
    @JvmField var pushFirstInNetPose = Pose2D(0.0,0.0, toRadians(135.0).normalizeAngle())
    @JvmField var pushSecondSamplePose = Pose2D(0.0,0.0, toRadians(90.0))
    @JvmField var pushInNetPose = Pose2D(0.0,0.0, toRadians(90.0))
    @JvmField var pushThirdSamplePose = Pose2D(pushSecondSamplePose.x+8.0, pushSecondSamplePose.y, toRadians(90.0))
}