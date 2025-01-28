package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.IMU
import edu.wpi.first.math.geometry.Rotation2d
import kotlinx.coroutines.yield
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.teamcode.interfaces.IDrive
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.tuning.DrivetrainTuning
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning
import org.firstinspires.ftc.teamcode.util.Alliance
import org.firstinspires.ftc.teamcode.util.LimelightManager
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

class MecanumDriveFieldCentric(
    val frontLeft: DcMotorEx,
    val frontRight: DcMotorEx,
    val backLeft: DcMotorEx,
    val backRight: DcMotorEx,
    val imu: IMU,
    val ll: LimelightManager,
    val alliance: Alliance?,
    val otos: SparkFunOTOS,
    val telemetry: Telemetry,
): SubsystemBase() {

    // 180 to hack around front of bot facing us at init
    private var trackedAngle = if (alliance == Alliance.RED) 0.0 else Math.PI
    private var lastIMUAngle = 0.0
    private var lastLLAngle = 0.0
    private var maintainAngle = false
    private var lastMaintainAngle = false
    private var maintainedAngle = 0.0

    fun setOrientation(rotation: Double) { trackedAngle = rotation }

    fun drive(movement: Vector2D, turnSpeed: Double, brakeScalar: Double, rotationControl: Boolean = false) {
        val curVel = otos.velocity
        val curPos = otos.position
        Leviathan.instance.localizer.update(curPos)
        Leviathan.instance.localizer.updateVelocity(curVel, curPos)
        val pose = Leviathan.instance.localizer.estimatedPosition
        telemetry.addData("otos pos", curPos)
        telemetry.addData("otos vel", curVel)
        telemetry.addData("otos vel x", curVel.x)
        telemetry.addData("otos vel y", curVel.y)
        telemetry.addData("forwards vel", curVel.x * cos(-trackedAngle) - curVel.y * sin(-trackedAngle))
        telemetry.addData("side vel", curVel.x * sin(-trackedAngle) + curVel.y * cos(-trackedAngle))
        telemetry.addData("rot", curPos.h)
        maintainAngle = (abs(curVel.h) < DrivetrainTuning.DrivetrainRotVelThresh) && (abs(turnSpeed) < 0.02)
        if (maintainAngle && !lastMaintainAngle) {
            maintainedAngle = curPos.h
        }
        lastMaintainAngle = maintainAngle
        val robotOrientation: YawPitchRollAngles = imu.robotYawPitchRollAngles

        /*val imuAngle = robotOrientation.getYaw(AngleUnit.RADIANS)
        trackedAngle += imuAngle - lastIMUAngle
        lastIMUAngle = imuAngle*/
        //trackedAngle = curPos.h
        trackedAngle = pose.rotation.radians
        /*val llAngle = ll.getLLYaw()
        if (llAngle != null && llAngle != lastLLAngle) {
            trackedAngle = llAngle
            lastLLAngle = llAngle
        }*/
//        val robotHeading = 0.0
        // Get the x and y components of the movement relative to the field
        // positive strafe is to the left
        val strafePower = movement.y
        // why? idk
        val forwardPower = -movement.x

        // Convert the movement to robot-centric coordinates, accounting for the robot's heading
        val r = hypot(forwardPower, strafePower)
        //val robotAngle = atan2(strafePower, forwardPower) - trackedAngle + Math.PI / 4
        //val robotAngleNoPi4 = atan2(strafePower, forwardPower) - trackedAngle
        var newForward = forwardPower * cos(-trackedAngle) - strafePower * sin(-trackedAngle)
        var newStrafe = forwardPower * sin(-trackedAngle) + strafePower * cos(-trackedAngle)
        val forwardVel = newForward * (10.4 / 2.54) * Math.PI * 100 * (1.0 / 13.7) * (24.0 / 25.0)
        val strafeVel = newStrafe * (10.4 / 2.54) * Math.PI * 100 * (1.0 / 13.7) * (24.0 / 25.0)

        var crossX = strafeVel
        var crossY = -forwardVel
        val mag = sqrt(crossX * crossX + crossY * crossY)
        if (mag != 0.0) {
            crossX /= mag
            crossY /= mag
        }
        val maxVel = (10.4 / 2.54) * Math.PI * 100 * (1.0 / 13.7) * (24.0 / 25.0)
        val robotVel = Leviathan.instance.localizer.robotVelocity
        val normalizedVelX = robotVel.vxMetersPerSecond / maxVel
        val normalizedVelY = robotVel.vyMetersPerSecond / maxVel
        val wrong = normalizedVelX * crossX + normalizedVelY * crossY
        val compX = brakeScalar * crossX * -wrong
        val compY = brakeScalar * crossY * -wrong
        telemetry.addData("comp x", compX)
        telemetry.addData("comp y", compY)
        newForward += compX
        newStrafe += compY


        telemetry.addData("forwards want", forwardVel)
        telemetry.addData("side want", strafeVel)

        var turnPow = turnSpeed
        var turnErr = maintainedAngle - curPos.h
        telemetry.addData("curPos.h", curPos.h)
        telemetry.addData("maintAng", maintainedAngle)
        telemetry.addData("doMaint", maintainAngle)
        telemetry.addData("lastDoMaint", lastMaintainAngle)
        telemetry.addData("rVel", curVel.h)
        telemetry.addData("turnSp", turnSpeed)
        while (turnErr > Math.PI) { turnErr -= 2.0 * Math.PI }
        while (turnErr < -Math.PI) { turnErr += 2.0 * Math.PI }
        if (maintainAngle && rotationControl) {
            turnPow = -DrivetrainTuning.DrivetrainRotMaint * (maintainedAngle - curPos.h)
        }
        telemetry.addData("turnErr", turnErr)
        telemetry.addData("turnPow", turnPow)

        var flP = newForward - newStrafe + turnPow
        var blP = newForward + newStrafe + turnPow
        var frP = newForward + newStrafe - turnPow
        var brP = newForward - newStrafe - turnPow

        if (true) {
            // me when i and the yeah
            // get maximum absolute power from all motors
            val maxPower = max(max(abs(flP), abs(blP)), max(abs(frP), abs(brP)))
            // clip to 1.0
            if (maxPower > 1.0) {
                flP /= maxPower
                blP /= maxPower
                frP /= maxPower
                brP /= maxPower
            }
        }

        // Calculate the motor powers
        // I don't trust this
        /*
        val flP = r * cos(robotAngle) + turnSpeed
        val frP = r * sin(robotAngle) - turnSpeed
        val brP = r * cos(robotAngle) - turnSpeed
        val blP = r * sin(robotAngle) + turnSpeed*/

        // Apply the power to the motors
        frontLeft.power = flP
        frontRight.power = frP
        backLeft.power = blP
        backRight.power = brP
    }

}
