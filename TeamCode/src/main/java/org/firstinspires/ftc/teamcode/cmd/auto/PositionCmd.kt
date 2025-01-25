package org.firstinspires.ftc.teamcode.cmd.auto

import com.acmerobotics.dashboard.config.Config
import com.arcrobotics.ftclib.controller.PIDController
import com.qualcomm.robotcore.hardware.PIDCoefficients
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.math.Pose2D

@Config
object GotoProps {
    @JvmField var xPIDCoeffs = PIDCoefficients()
    @JvmField var yPIDCoeffs = PIDCoefficients()
    @JvmField var hPIDCoeffs = PIDCoefficients()

    @JvmField var linearTolerance = 0.5 // inches
    @JvmField var angularTolerance = Math.toRadians(0.5); // degrees

    @JvmField var maxSeconds = 10

    @JvmField var shouldLog = true
}

fun goto(target: Pose2D, tangent: Boolean) {
    val config = GotoProps

    val localizer = Leviathan.instance.localizer

    lateinit var xPID: PIDController
    val yPID: PIDController
    val hPID: PIDController
}