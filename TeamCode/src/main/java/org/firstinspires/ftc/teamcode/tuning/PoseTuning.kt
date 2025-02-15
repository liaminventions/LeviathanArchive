package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import org.firstinspires.ftc.teamcode.math.Pose2D

@Config
object PoseTuning {
    @JvmField var startLeftX = 36.0
    @JvmField var startRightX = -36.0
    @JvmField var startY = -60.0
    @JvmField var startH = Math.toRadians(-90.0)
    @JvmField var highbasketPose = Pose2D(22.0, -5.0, Math.toRadians(-45.0))
    @JvmField var firstSamplePose = Pose2D(0.0,0.0, Math.toRadians(0.0))
}