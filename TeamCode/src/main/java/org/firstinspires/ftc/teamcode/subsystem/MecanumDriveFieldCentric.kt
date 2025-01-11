package org.firstinspires.ftc.teamcode.subsystem

import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.IMU
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.teamcode.interfaces.IDrive
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles
import org.firstinspires.ftc.teamcode.util.Alliance
import org.firstinspires.ftc.teamcode.util.LimelightManager
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

class MecanumDriveFieldCentric(
    val frontLeft: DcMotorEx,
    val frontRight: DcMotorEx,
    val backLeft: DcMotorEx,
    val backRight: DcMotorEx,
    val imu: IMU,
    val ll: LimelightManager,
    val alliance: Alliance?
): IDrive {

    // 180 to hack around front of bot facing us at init
    private var trackedAngle = if (alliance == Alliance.RED) 0.0 else Math.PI
    private var lastIMUAngle = 0.0
    private var lastLLAngle = 0.0

    fun setOrientation(rotation: Double) { trackedAngle = rotation }

    override fun drive(movement: Vector2D, turnSpeed: Double) {
        val robotOrientation: YawPitchRollAngles
        robotOrientation = imu.getRobotYawPitchRollAngles()

        val imuAngle = robotOrientation.getYaw(AngleUnit.RADIANS)
        trackedAngle += imuAngle - lastIMUAngle
        lastIMUAngle = imuAngle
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
        val newForward = forwardPower * cos(-trackedAngle) - strafePower * sin(-trackedAngle)
        val newStrafe = forwardPower * sin(-trackedAngle) + strafePower * cos(-trackedAngle)

        var flP = newForward - newStrafe + turnSpeed
        var blP = newForward + newStrafe + turnSpeed
        var frP = newForward + newStrafe - turnSpeed
        var brP = newForward - newStrafe - turnSpeed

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
