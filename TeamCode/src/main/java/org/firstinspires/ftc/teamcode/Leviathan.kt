package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.hardware.motors.Motor
import com.qualcomm.hardware.lynx.LynxModule
import com.qualcomm.hardware.rev.RevColorSensorV3
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.hardware.Servo
import com.qualcomm.robotcore.hardware.configuration.LynxConstants
import org.firstinspires.ftc.robotcontroller.external.samples.SensorSparkFunOTOS
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.interfaces.ISubsystem
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.subsystem.MecanumDrive
import org.firstinspires.ftc.teamcode.util.Alliance
import org.firstinspires.ftc.teamcode.util.OpModeType

/**
 * 16461 Qualifications & States Robot
 * - Infinite Turtles
 */
class Leviathan(
    val hardwareMap: HardwareMap,
    val rootTelemetry: Telemetry,
    val alliance: Alliance? = Alliance.RED,
    val opModeType: OpModeType? = OpModeType.TELEOP,
): ISubsystem {
    //region Drivetrain


    // all of these should be on your control hub
    lateinit var frontLeft: DcMotorEx
    lateinit var frontRight: DcMotorEx
    lateinit var backLeft: DcMotorEx
    lateinit var backRight: DcMotorEx

    lateinit var otos: SensorSparkFunOTOS
    lateinit var drive: MecanumDrive

    //endregion

    //region Scoring Mechanism

    // these can be on your expansion
    lateinit var extensionMotor: DcMotorEx
    lateinit var rotationMotor: DcMotorEx

    // these should be on your control hub
    lateinit var extensionEncoder: Motor.Encoder
    lateinit var rotationEncoder: Motor.Encoder

    // anywhere
    lateinit var leftVerticalServo: Servo
    lateinit var rightVerticalServo: Servo

    lateinit var wristServo: Servo

    lateinit var clawServo: Servo

    // control hub
    lateinit var colorSensor: RevColorSensorV3

    //endregion

    //region Climb

    // anywhere
    lateinit var ptoLeft: Servo
    lateinit var ptoRight: Servo

    //endregion

    //region Global

    lateinit var CONTROL_HUB: LynxModule
    private lateinit var allHubs: List<LynxModule>

    //endregion

    override fun init() {
        instance = this

        //region Hub Setup

        // List of all the hubs
        var allModules = hardwareMap.getAll(LynxModule::class.java)

        // look over each item of this list, and find certain attributes about it or set attributes
        for (module in allModules) {
            module.bulkCachingMode = LynxModule.BulkCachingMode.MANUAL
            // this says that when we run the robot, it will not clear the previous data unless we tell it to
            // we want to be in control of when we clear this cache.

            // parent = over RS485/USB Bus is the originator
            // isEmbeddedSerialNumber = we can find out if its actually the control hub, because when the hub is connected to another hub
            // the child hub takes on a secondary role
            if (module.isParent && LynxConstants.isEmbeddedSerialNumber(module.serialNumber)) {
                CONTROL_HUB = module
            }
        }

        //endregion

        frontLeft = motor("frontLeft")
        frontRight = motor("frontRight")
        backLeft = motor("backLeft")
        backRight = motor("backRight")

        frontLeft.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        frontRight.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        backLeft.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        backRight.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE

        // reverse our motors here

        // construct mecanum

        drive = MecanumDrive(frontLeft, frontRight, backLeft, backRight)
    }

    override fun read() {
    }

    override fun update() {
    }

    override fun write() {
    }

    override fun reset() {
    }

    /**
     * Clears the bulk cache of the control hub, and ignores the expansion hub entirely.
     * We want all of our sensors, encoders, I2C, and digital to be on our control hub.
     */
    fun clearBulkCache() {
        CONTROL_HUB.clearBulkCache()
    }

    fun motor(name: String): DcMotorEx = hardwareMap.get(DcMotorEx::class.java, name)

    companion object {
        lateinit var instance: Leviathan
            private set
    }

}