package org.firstinspires.ftc.teamcode.util

import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import kotlin.math.cos

/**
 * a class extending PID and adding a feedforward for better rotational control
 *
 * @param encoder the encoder to use
 * @param targetPos the target position in degrees
 * @param encoderResolution the resolution of the specified encoder
 *
 * todo: test
 */
class PIDF(
    override val encoder: LeviathanEncoder,
    override var targetPos: Double,
    override val encoderResolution: Double
) : PID(encoder,targetPos,encoderResolution,{x -> x * 360.0}) {
    /**
     * calculate motor power
     *
     * @param kp kp tuning value
     * @param ki ki tuning value
     * @param kd kd tuning value
     * @param kf kf turning value
     *
     * @return the calculated motor power
     */
    fun power(kp: Double, ki: Double, kd: Double, kf: Double): Double {
        return super.power(kp,ki,kd)+(kf*cos(Math.toRadians(position)))
    }
}
