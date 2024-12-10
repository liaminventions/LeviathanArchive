package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.hardware.IMU
import net.unnamedrobotics.lib.hardware.HardwareManager
import net.unnamedrobotics.lib.math.centimeters
import net.unnamedrobotics.lib.math.inches
import net.unnamedrobotics.lib.math.radians
import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference
import org.firstinspires.ftc.teamcode.subsystem.Drive
import org.firstinspires.ftc.teamcode.utils.TwoWheelConstantVelocityOdometry


class Leviathan(hw: HardwareManager, qw: HardwareMap) {
    // Drivetrain
    val frontLeft = hw.motor("frontLeft").brake(true)
    val frontRight = hw.motor("frontRight").brake(true).reverse(true)
    val backLeft = hw.motor("backLeft").brake(true).reverse(true)
    val backRight = hw.motor("backRight").brake(true)

    // Odometry
    val xOdo = frontLeft.encoder.reverse(true)
    val yOdo = frontRight.encoder

    val xOdo2 = backLeft.encoder

    // Imu
    val imu = qw.get(IMU::class.java, "imu")

    // Claw
    //val endEffectorServo = hw.servo("endEffector")

    //val colorSensor = hw.colorsensor("colorSensor")

    val wrist = hw.servo("wrist")

    val rail = hw.servo("rail")
    val pivot = hw.servo("pivot")

    lateinit var dt: Drive
    lateinit var odometry: TwoWheelConstantVelocityOdometry

    fun init() {
        dt = Drive(frontLeft, frontRight, backLeft, backRight)
        dt.init()
        odometry = TwoWheelConstantVelocityOdometry(
            xOdo, yOdo, 8192.0, 3.5, (2.0.inches to centimeters).value, imu
        )
    }

    fun heading() = (imu.getRobotOrientation(
        AxesReference.INTRINSIC,
        AxesOrder.ZYX,
        org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.RADIANS
    ).firstAngle ).radians.normalize()

    companion object {
        lateinit var instance: Leviathan
            private set
    }
    
}