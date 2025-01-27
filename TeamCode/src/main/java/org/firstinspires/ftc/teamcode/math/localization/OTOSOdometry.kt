package org.firstinspires.ftc.teamcode.math.localization

import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.math.geometry.Rotation2d
import edu.wpi.first.math.kinematics.Odometry

class OTOSOdometry(kinematics: OTOSKinematics, currentOTOS: SparkFunOTOS.Pose2D, initialPose: Pose2d): Odometry<SparkFunOTOS.Pose2D>(kinematics, Rotation2d(currentOTOS.h), currentOTOS, initialPose) {
}