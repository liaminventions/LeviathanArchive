package org.firstinspires.ftc.teamcode.math

import org.opencv.core.Mat
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sign

fun Double.normalizeAngle(): Double {
    var res = this
    while (res > Math.PI) res -= Math.PI * 2
    while (res < -Math.PI) res += 2 * Math.PI
    return res
    /*val PI2 = 2 * Math.PI
    var angle = (this % PI2 + PI2) % PI2 // Normalize to [0, 2π)
    if (angle > Math.PI) angle -= PI2   // Normalize to [-π, π)
    return angle*/
}

fun angleWrap(radians: Double): Double {
    var radians = radians
    while (radians > Math.PI) {
        radians -= 2 * Math.PI
    }
    while (radians < -Math.PI) {
        radians += 2 * Math.PI
    }

    // keep in mind that the result is in radians
    return radians
}

fun clamp(min: Double, value: Double, max: Double): Double = when {
    value < min -> min
    value > max -> max
    else -> value
}

fun map(min1: Double, max1: Double, min2: Double, max2: Double, value: Double): Double {
    val ratio = (value - min1) / (max1 - min1)
    return interpolate(min2, max2, ratio)
}

fun interpolate(val1: Double, val2: Double, ratio: Double): Double {
    val clampedRatio = clamp(min = 0.0, max = 1.0, value = ratio)

    if(ratio == 0.0) return val1
    if(ratio == 1.0) return val2

    return if(val1 < val2) clamp(min = val1, max = val2, value = val1 + (clampedRatio * (val2 - val1)))
    else clamp(max = val1, min = val2, value = val1 - (clampedRatio * (val1 - val2)))
}

fun interpolateVec(vec1: Vector2D, vec2: Vector2D, ratio: Double) = Vector2D(interpolate(vec1.x, vec2.x, ratio), interpolate(vec1.y, vec2.y, ratio))

const val EPSILON = 1e-6
infix fun Double.epsilonEquals(other: Double) = abs(this - other) < EPSILON

/**
 * @param target The target angle, in degrees
 * @param current The current angle, in degrees
 * @return Returns the *shortest* angular difference between target and current
 */
fun getAngularDifference(target: Double, current: Double): Double {
    return posmod(target - current + 180, 360.0) - 180
}

/**
 * @param x X
 * @param y Y
 * @return Returns the floating-point modulus of x divided by y, wrapping equally in positive and negative
 */
fun posmod(x: Double, y: Double): Double {
    return x - floor(x / y) * y
}

fun signedSqrt(value: Double): Double {
    return signedPower(value, 0.5)
}

fun signedPower(value: Double, power: Double): Double {
    return abs(value).pow(power) * sign(value)
}

fun inRange(a: Double, b: Double, thres: Double): Boolean {
    return abs(a - b) < thres
}