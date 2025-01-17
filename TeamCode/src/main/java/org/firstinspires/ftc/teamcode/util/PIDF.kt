package org.firstinspires.ftc.teamcode.util

import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder

/**
 * a class extending PID and adding a feedforward
 * todo: test
 */
class PIDF(
    override val encoder: LeviathanEncoder,
    override var targetPos: Double,
    override val encoderResolution: Double,
    override val positionFormula: (Double) -> Double
) : PID(encoder,targetPos,encoderResolution,positionFormula) {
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
        return super.power(kp,ki,kd)*(kf*targetPos)
    }
}
