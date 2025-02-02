package org.firstinspires.ftc.teamcode.math

import com.qualcomm.robotcore.hardware.Gamepad
import org.firstinspires.ftc.teamcode.Globals
import kotlin.math.sqrt

// Vector

// x, y vector + a heading in radians or degrees
open class Pose2D(val position: Vector2D, val heading: Double) {
    constructor(x: Double, y: Double, heading: Double) : this(Vector2D(x, y), heading)

    val x = position.x
    val y = position.y

    fun angleDistanceTo(other: Pose2D) = (other.heading - heading)

    //region Pose Operators
    operator fun plus(other: Pose2D) = Pose2D(x + other.x, y + other.y, heading + other.heading)

    operator fun minus(other: Pose2D) = Pose2D(x - other.x, y - other.y, heading - other.heading)

    operator fun times(other: Pose2D) = Pose2D(x * other.x, y * other.y, heading * other.heading)

    operator fun div(other: Pose2D) = Pose2D(x / other.x, y / other.y, heading / other.heading)
    //endregion

    //region Vector Operators
    operator fun plus(other: Vector2D) = Pose2D(x + other.x, y + other.y, heading)

    operator fun minus(other: Vector2D) = Pose2D(x - other.x, y - other.y, heading)

    operator fun times(other: Vector2D) = Pose2D(x * other.x, y * other.y, heading)

    operator fun div(other: Vector2D) = Pose2D(x / other.x, y / other.y, heading)

    //endregion

    //region Number Operators
    operator fun times(scalar: Number) = Pose2D(x * scalar.toDouble(), y * scalar.toDouble(), heading)

    operator fun div(scalar: Number) = Pose2D(x / scalar.toDouble(), y / scalar.toDouble(), heading)
    //endregion

    fun lerp(other: Pose2D, alpha: Double) = this + (other - this) * alpha

    fun distanceTo(other: Pose2D) = sqrt((x - other.x) * (x - other.x) + (y - other.y) * (y - other.y))

    infix fun epsilonEquals(other: Pose2D) = x epsilonEquals other.x && y epsilonEquals other.y && heading epsilonEquals other.heading

    override fun equals(other: Any?) = when(other) {
        is Pose2D -> x == other.x && y == other.y && heading == other.heading
        else -> false
    }

    object Extensions {
        val Gamepad.pose
            get() = Globals.gamepadAsPose(this)
    }

    fun rotate(theta: Double) = Pose2D(position.rotate(theta), heading)

    override fun toString() = "Pose2D(x = $x, y = $y, heading = $heading)"
    override fun hashCode(): Int {
        var result = position.hashCode()
        result = 31 * result + heading.hashCode()
        result = 31 * result + x.hashCode()
        result = 31 * result + y.hashCode()
        return result
    }
}