package org.firstinspires.ftc.teamcode.samples

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning.DefaultPivotServoDownPosition
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning.DefaultPivotServoMidPosition
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning.DefaultPivotServoUpPosition
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning.DefaultServoMovementTime
import org.firstinspires.ftc.teamcode.util.EndEffectorState.PivotState
import org.firstinspires.ftc.teamcode.util.ServoUtils

class ServoFinishSample(
    val myServo: Servo,
) {
    var startTime: Long = 0L
    var previousPosition: Double = myServo.position

    fun set(position: Double) {
        previousPosition = myServo.position
        startTime = System.currentTimeMillis()
        myServo.position=position
    }

    /**
     * check if the servo has finished moving
     */
    fun isFinished(): Boolean =
        ServoUtils.hasServoFinished(
            previousPosition,
            myServo.position,
            DefaultServoMovementTime,
            startTime
        )
}