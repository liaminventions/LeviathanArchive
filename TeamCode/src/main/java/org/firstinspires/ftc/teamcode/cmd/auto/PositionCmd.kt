package org.firstinspires.ftc.teamcode.cmd.auto

import com.acmerobotics.dashboard.config.Config
import com.arcrobotics.ftclib.controller.PIDController
import com.qualcomm.robotcore.hardware.PIDCoefficients
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.teamcode.math.inRange
import org.firstinspires.ftc.teamcode.math.normalizeAngle
import org.firstinspires.ftc.teamcode.util.Timer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sign

@Config
object GotoProps {
    @JvmField var xPIDCoeffs = PIDCoefficients()
    @JvmField var yPIDCoeffs = PIDCoefficients()
    @JvmField var hPIDCoeffs = PIDCoefficients()

    @JvmField var linearTolerance = 0.5 // inches
    @JvmField var angularTolerance = Math.toRadians(0.5); // degrees

    @JvmField var maxSeconds = 10

    @JvmField var shouldLog = true
    @JvmField var yippee = true

    @JvmField var xMultiplier = 1.0
    @JvmField var yMultiplier = 1.0
    @JvmField var turnMultiplier = 1.0
}

fun goto(target: Pose2D, tangent: Boolean) = cmd {
    val config = GotoProps

    val localizer = Leviathan.instance.localizer
    val dt = Leviathan.instance.drive

    lateinit var xPID: PIDController
    lateinit var yPID: PIDController
    lateinit var hPID: PIDController

    val timer = Timer()

    onInitialize {
        xPID = PIDController(config.xPIDCoeffs.p, config.xPIDCoeffs.i, config.xPIDCoeffs.d)
        yPID = PIDController(config.yPIDCoeffs.p, config.yPIDCoeffs.i, config.yPIDCoeffs.d)
        hPID = PIDController(config.hPIDCoeffs.p, config.hPIDCoeffs.i, config.hPIDCoeffs.d)

        timer.reset()

        xPID.reset()
        yPID.reset()
        hPID.reset()
    }

    onExecute {
        if (config.yippee) {
            xPID.setPID(config.xPIDCoeffs.p, config.xPIDCoeffs.i, config.xPIDCoeffs.d)
            yPID.setPID(config.yPIDCoeffs.p, config.yPIDCoeffs.i, config.yPIDCoeffs.d)
            hPID.setPID(config.hPIDCoeffs.p, config.hPIDCoeffs.i, config.hPIDCoeffs.d)
        }

        timer.update()

        val pose = localizer.getPose()
        val velocity = localizer.getVelocity()
        val angle = localizer.getAngle()

        val targetHeading = if (tangent) (atan2(velocity.y, velocity.x) - PI).normalizeAngle() else (target - pose).heading.normalizeAngle()

        val xPower = xPID.calculate(pose.x, target.x)
        val yPower = yPID.calculate(pose.y, target.y)
        var turnPower = hPID.calculate(angle, angle + targetHeading)

        if (abs(turnPower) > 1.0) turnPower = sign(turnPower)

        val forwardSpeed = xPower * config.xMultiplier
        val strafeSpeed = yPower * config.yMultiplier
        val turnSpeed = turnPower * config.turnMultiplier

        val movementVector = Vector2D(forwardSpeed, strafeSpeed)

        if (config.shouldLog) {
            println("[P2P]: Movement > $movementVector, turnSpeed > $turnSpeed")
        }

        dt.drive(movementVector, turnSpeed, 0.0)
    }

    onEnd {
        dt.drive(Vector2D(0.0, 0.0), 0.0, 0.0)
    }

    isFinished {
        val pose = localizer.getPose()
        val heading = localizer.getAngle()

        val linearTolerance = pose.distanceTo(target) < config.linearTolerance
        val angularTolerance = inRange((target.heading - heading).normalizeAngle(), 0.0, config.angularTolerance)

        if (config.shouldLog) {
            println("[P2P]: Linear Tolerance > $linearTolerance, Angular Tolerance > $angularTolerance")
        }

        linearTolerance && angularTolerance
    }
}