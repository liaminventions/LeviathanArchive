package org.firstinspires.ftc.teamcode.samples

import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning.defaultServoMovementTime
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
            defaultServoMovementTime,
            startTime
        )
}