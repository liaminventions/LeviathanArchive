package org.firstinspires.ftc.teamcode

import com.acmerobotics.dashboard.config.Config
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import com.qualcomm.robotcore.hardware.Gamepad
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.math.Vector2D.Extensions.left_stick_vector

@Config
object Globals {
    @JvmField var MAP_TO_FIELD = true

    fun gamepadAsPose(gamepad: Gamepad): Pose2D {
        val velocity = gamepad.left_stick_vector
        val omega = (gamepad.right_trigger - gamepad.left_trigger).toDouble()

        return Pose2D(velocity, omega)
    }

    var startPose: Pose2D = Pose2D(0.0, 0.0, 0.0)

    class Bound(val lower: Double, val upper: Double)

    @JvmField var closedAnalogPos = 0.0
    @JvmField var stalledAnalogPos = 0.0
    @JvmField var openAnalogPos = 0.0

    @JvmField var clawBounds = Bound(0.0 ,1.0)

    const val DRIVE_MOTOR_THRESHOLD = 0.005

    const val REV_ENCODER_RES = 8192.0

    fun instant(toRun: Runnable) = InstantCommand(toRun)
    fun noop() = SequentialCommandGroup()
}