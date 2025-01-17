package org.firstinspires.ftc.teamcode.util

import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import kotlin.math.abs

/**
 * our PID implementation
 *
 * @param encoder the encoder to use
 * @param positionFormula formula to convert from motor rotations to whatever unit you want (lambda)
 *
 * @sample org.firstinspires.ftc.teamcode.samples.PIDSample
 */
class PID(
    val encoder: LeviathanEncoder,
    val telemetry: Telemetry,
    var targetPos: Double,
    val encoderResolution: Double,
    private val positionFormula: (Double) -> Double
) {
    // error values
    var error = 0.0
    var lastError = 0.0

    // accumulated integral
    var integral = 0.0

    // timer
    var timer = Timer()

    var ticks = 0

    /**
     * sets targetPos as well as resetting timer and calculating lastError
     *
     * @param target the target position
     */
    fun setPosition(target: Double) {
        timer.reset()
        timer.update()
        targetPos = target
        lastError = calcError()
    }

    /**
     * calculate error
     *
     * @param target position to calculate error from (optional)
     */
    fun calcError(target: Double): Double {
        ticks = -encoder.getCounts() // [ticks]
        val position = positionFormula(ticks/encoderResolution)
        telemetry.addData("elbow degrees", position)
        telemetry.addData("elbow target", targetPos)
        return target - position
    }
    fun calcError(): Double = calcError(targetPos)

    /**
     * calculate motor power
     *
     * @param kp kp tuning value
     * @param ki ki tuning value
     * @param kd kd tuning value
     *
     * @return the calculated motor power
     */
    fun power(kp: Double,ki: Double,kd: Double): Double {
        error = calcError()
        val proportional = (kp * error)
        integral += (error * timer.deltaTime)
        val derivative = kd * ((error - lastError) / timer.deltaTime)
        val power = proportional + (ki * integral) + derivative
        lastError = error
        timer.update()
        return power
    }

    /**
     * check if pid has reached the target within a specific tolerance
     * very useful for commands
     *
     * @param tolerance
     *
     * @return true if it reached the range and false if not
     */
    fun isFinished(tolerance: Double): Boolean {
        return abs(error) <= tolerance
    }
}