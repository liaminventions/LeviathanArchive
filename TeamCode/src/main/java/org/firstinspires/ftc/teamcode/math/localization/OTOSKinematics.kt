package org.firstinspires.ftc.teamcode.math.localization

import com.pedropathing.localization.Pose
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.math.geometry.Rotation2d
import edu.wpi.first.math.geometry.Twist2d
import edu.wpi.first.math.kinematics.ChassisSpeeds
import edu.wpi.first.math.kinematics.Kinematics

class OTOSKinematics: Kinematics<SparkFunOTOS.Pose2D, SparkFunOTOS.Pose2D> {
    override fun interpolate(
        startValue: SparkFunOTOS.Pose2D,
        endValue: SparkFunOTOS.Pose2D,
        t: Double
    ): SparkFunOTOS.Pose2D {
        val wpiPose = Pose2d(startValue.x, startValue.y, Rotation2d(startValue.h)).interpolate(Pose2d(endValue.x, endValue.y, Rotation2d(endValue.h)), t)
        return SparkFunOTOS.Pose2D(wpiPose.x, wpiPose.y, wpiPose.rotation.radians)
    }

    override fun toChassisSpeeds(wheelSpeeds: SparkFunOTOS.Pose2D): ChassisSpeeds {
        TODO("Not yet implemented")
    }

    override fun toWheelSpeeds(chassisSpeeds: ChassisSpeeds): SparkFunOTOS.Pose2D {
        TODO("Not yet implemented")
    }

    override fun copyInto(positions: SparkFunOTOS.Pose2D, output: SparkFunOTOS.Pose2D) {
        output.x = positions.x
        output.y = positions.y
        output.h = positions.h
    }

    override fun copy(positions: SparkFunOTOS.Pose2D): SparkFunOTOS.Pose2D {
        val out = SparkFunOTOS.Pose2D()
        copyInto(positions, out)
        return out
    }

    override fun toTwist2d(start: SparkFunOTOS.Pose2D, end: SparkFunOTOS.Pose2D): Twist2d {
        val startPose = Pose2d(start.x, start.y, Rotation2d(start.h))
        val endPose = Pose2d(end.x, end.y, Rotation2d(end.h))
        return startPose.log(endPose)
    }
}