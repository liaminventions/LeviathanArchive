package org.firstinspires.ftc.teamcode.subsystem

import net.unnamedrobotics.lib.command.Status
import net.unnamedrobotics.lib.hardware.interfaces.Motor
import net.unnamedrobotics.lib.math.Vector2
import net.unnamedrobotics.lib.subsystem.Subsystem
import net.unnamedrobotics.lib.util.Timer
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.PI
import org.joml.Matrix4d
import org.joml.Vector2d
import org.joml.Vector2dc
import org.joml.Vector4d
import kotlin.math.min

class Drive(
    private val frontLeft: Motor,
    private val frontRight: Motor,
    private val backLeft: Motor,
    private val backRight: Motor,
) : Subsystem() {
    // confusing code from last year: part 1
    private val length = 25.0 / 100.0 // [m]
    private val width = 29.4 / 100.0 // [m]
    val mass = 12.2 // [kg]
    val inertia = 1.0 / 12.0 * mass * (length * length + width * width)

    private val centerOfMass: Vector2dc = Vector2d(1.0, 2.8).div(100.0) // [m]
    private var timer = Timer()

    class Wheel(val motor: Motor, val position: Vector2d) {
        var pow = 0.0
    }

    private val frontLeftWheel = Wheel(frontLeft, Vector2d(-width / 2, length / 2).sub(centerOfMass))
    private val backLeftWheel = Wheel(frontRight, Vector2d(-width / 2, -length / 2).sub(centerOfMass))
    private val frontRightWheel = Wheel(backRight, Vector2d(width / 2, length / 2).sub(centerOfMass))
    private val backRightWheel = Wheel(backRight, Vector2d(width / 2, -length / 2).sub(centerOfMass))
    private val wheels = listOf(frontLeftWheel, frontRightWheel, backLeftWheel, backRightWheel)
    // end of p1

    override fun init() {}

    fun drive(move: Vector2,turn: Double){
        val strafeSpeed = move.y
        val forwardSpeed = -move.x
        val r = hypot(strafeSpeed, forwardSpeed);
        val robotAngle = atan2(forwardSpeed, -strafeSpeed)+PI/4
        val flP=r*cos(robotAngle)+turn
        val frP=r*sin(robotAngle)-turn
        val blP=r*cos(robotAngle)-turn
        val brP=r*sin(robotAngle)+turn
        frontLeft.power=flP
        frontRight.power=frP
        backLeft.power=blP
        backRight.power=brP
    }

    override fun loop() {}

    override fun read() {}

    override fun write() {}

    override fun end(status: Status) {}
    // confusing code from last year: part 2
    fun moveConjugateGradient(movement: Vector2d, radians: Double, off: Vector2d = Vector2d(), m: Double = 4.0, ii: Double = 0.3, boost: Double = 1.0, cc: Boolean = true) {
        val wheels = arrayOf(
            Vector2d(frontLeftWheel.position).sub(off),
            Vector2d(frontRightWheel.position).sub(off),
            Vector2d(backLeftWheel.position).sub(off),
            Vector2d(backRightWheel.position).sub(off)
        )

        val wheelDirections = arrayOf(
            Vector2d(1.0, 1.0),
            Vector2d(-1.0, 1.0),
            Vector2d(-1.0, 1.0),
            Vector2d(1.0, 1.0)
        )

        val inverseMass = 1.0 / m

        val a = Matrix4d()
        val b = Vector4d(movement.x, movement.y, radians, 0.0) // v.x, v.y, angle, 0

        for (i in 0..3) {
            val v = Vector4d(
                wheelDirections[i].x * inverseMass,
                wheelDirections[i].y * inverseMass,
                (wheelDirections[i].y * wheels[i].x - wheelDirections[i].x * wheels[i].y) * ii,
                0.0
            )
            a.setColumn(i, v)
        }

        val x = Vector4d(0.0)
        val r = a.transformTranspose(b, Vector4d(0.0))
        val d = Vector4d(r)
        val ad = Vector4d(0.0)

        for (i in 0..3) {
            val residualLength1 = r.lengthSquared()
            if (residualLength1 < 1E-10) break
            a.transform(d, ad)
            val alpha = residualLength1 / ad.lengthSquared()
            x.fma(alpha, d)
            r.fma(-alpha, a.transformTranspose(ad))
            val beta = r.lengthSquared() / residualLength1
            r.fma(beta, d, d)
        }

        val b1 = if (cc) min(1.0, 9.0 / this.wheels.sumOf { it.motor.getCurrent() }) else 1.0

        repeat(wheels.size) { i ->
            val v = x.get(i) * boost * b1
            this.wheels[i].pow = v
        }
    }

}
