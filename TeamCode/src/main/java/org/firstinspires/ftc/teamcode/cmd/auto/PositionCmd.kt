package org.firstinspires.ftc.teamcode.cmd.auto

import com.acmerobotics.dashboard.config.Config
import com.arcrobotics.ftclib.controller.PIDController
import com.qualcomm.robotcore.hardware.PIDCoefficients
import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.math.geometry.Rotation2d
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.teamcode.math.inRange
import org.firstinspires.ftc.teamcode.math.normalizeAngle
import org.firstinspires.ftc.teamcode.opmodes.GotoTestProps
import org.firstinspires.ftc.teamcode.util.Timer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sign

@Config
object GotoProps {
    @JvmField var xPIDCoeffs = PIDCoefficients(-0.1, -0.1, -0.01)
    @JvmField var yPIDCoeffs = PIDCoefficients(0.1, 0.1, 0.01) 
    @JvmField var hPIDCoeffs = PIDCoefficients(-1.2, 0.0, -0.1)

    @JvmField var linearTolerance = 3.0 // inches
    @JvmField var angularTolerance = Math.toRadians(1.5) // degrees

    @JvmField var maxSeconds = 10

    @JvmField var shouldLog = true
    @JvmField var yippee = true

    @JvmField var xMultiplier = 1.0
    @JvmField var yMultiplier = 1.0
    @JvmField var turnMultiplier = 1.0

    @JvmField var scl = 1.0
}

//fun fGoto(fieldCentricTarget: Pose2D, tangent: Boolean) = cmd {
//
//    val target = fieldCentricTarget
//
//    val gotoCmd = goto(target,tangent)
//    onInitialize {
//        gotoCmd.initialize()
//    }
//    onExecute {
//        gotoCmd.execute()
//    }
//    onEnd {
//        gotoCmd.end(false)
//    }
//    isFinished {
//        gotoCmd.isFinished
//    }
//}

fun go(target: Pose2D) = goto(target, false)
fun goto(target: Pose2D, tangent: Boolean) = cmd {
    val wpiTarget = Pose2d(target.x, target.y, Rotation2d(target.heading))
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

        val pose = localizer.estimatedPosition
        val velocity = localizer.fieldVelocity
        val angle = pose.rotation

        val targetHeading = if (tangent) (atan2(velocity.vyMetersPerSecond, velocity.vxMetersPerSecond) - PI - angle.radians).normalizeAngle() else (target - Pose2D(pose.x, pose.y, pose.rotation.radians)).heading.normalizeAngle()
        println("ialjflkwajf: " + (target - Pose2D(pose.x, pose.y, pose.rotation.radians)))
        println("targetHeading: $targetHeading")
        println("current angle: " + angle.radians)

        val xPower = xPID.calculate(pose.x, target.x)*config.scl
        val yPower = yPID.calculate(pose.y, target.y)*config.scl
        var turnPower = hPID.calculate(angle.radians, angle.radians + targetHeading)*config.scl

        println(Math.toDegrees(angle.radians + targetHeading))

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
        val pose = localizer.estimatedPosition
        val heading = pose.rotation

        val linearTolerance = (pose - wpiTarget).translation.norm < config.linearTolerance
        val angularTolerance = inRange((target.heading - heading.radians).normalizeAngle(), 0.0, config.angularTolerance)

        if (config.shouldLog) {
            println("[P2P]: Linear Tolerance > $linearTolerance, Angular Tolerance > $angularTolerance")
        }

        linearTolerance && angularTolerance
    }


    requires(Leviathan.instance.drive)
}