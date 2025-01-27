package org.firstinspires.ftc.teamcode.math.localization

import org.firstinspires.ftc.teamcode.math.Pose2D

interface Localizer {
    fun getPose(): Pose2D
    fun getAngle(): Double
}