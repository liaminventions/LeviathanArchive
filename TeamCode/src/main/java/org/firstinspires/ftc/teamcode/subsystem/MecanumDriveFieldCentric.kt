package org.firstinspires.ftc.teamcode.subsystem

import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.IMU
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.teamcode.interfaces.IDrive
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class MecanumDriveFieldCentric(
    val frontLeft: DcMotorEx,
    val frontRight: DcMotorEx,
    val backLeft: DcMotorEx,
    val backRight: DcMotorEx,
    val imu: IMU
): IDrive {


    override fun drive(movement: Vector2D, turnSpeed: Double) {


        val robotOrientation :YawPitchRollAngles
        robotOrientation = imu.getRobotYawPitchRollAngles()

       val robotHeading = robotOrientation.getYaw(AngleUnit.RADIANS);
//        val robotHeading = 0.0
        // Get the x and y components of the movement relative to the field
        val strafePower = movement.x
        val forwardPower = movement.y

        // Convert the movement to robot-centric coordinates, accounting for the robot's heading
        val r = hypot(strafePower, forwardPower)
        val robotAngle = atan2(forwardPower, strafePower) - robotHeading + Math.PI / 4

        // Calculate the motor powers
        val flP = r * cos(robotAngle) + turnSpeed
        val frP = r * sin(robotAngle) - turnSpeed
        val brP = r * cos(robotAngle) - turnSpeed
        val blP = r * sin(robotAngle) + turnSpeed

        // Apply the power to the motors
        frontLeft.power = flP
        frontRight.power = frP
        backLeft.power = blP
        backRight.power = brP
    }

}
