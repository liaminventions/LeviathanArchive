package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.hardware.motors.Motor
import com.qualcomm.hardware.lynx.LynxModule
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.DigitalChannel
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.hardware.IMU
import com.qualcomm.robotcore.hardware.Servo
import com.qualcomm.robotcore.hardware.VoltageSensor
import com.qualcomm.robotcore.hardware.configuration.LynxConstants
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName
import org.firstinspires.ftc.teamcode.interfaces.ISubsystem
import org.firstinspires.ftc.teamcode.lib.Encoder
import org.firstinspires.ftc.teamcode.math.localization.OTOSPoseEstimator
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.OpModeType
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.subsystems.Climb
import org.firstinspires.ftc.teamcode.subsystems.Elbow
import org.firstinspires.ftc.teamcode.subsystems.EndEffector
import org.firstinspires.ftc.teamcode.subsystems.MecanumDriveFieldCentric
import org.firstinspires.ftc.teamcode.subsystems.Odometry
import org.firstinspires.ftc.teamcode.subsystems.Slide
import org.firstinspires.ftc.teamcode.tuning.PoseTuning
import org.openftc.easyopencv.OpenCvCamera
import org.openftc.easyopencv.OpenCvCameraFactory
import org.openftc.easyopencv.OpenCvCameraRotation

/**
 * 16461 Qualifications & States Robot
 * - Infinite Turtles
 */
class Leviathan(
    val hardwareMap: HardwareMap,
    val rootTelemetry: Telemetry,
    val alliance: Alliance? = null,
    val opModeType: OpModeType? = OpModeType.TELEOP,
    val side: Side? = null,
): ISubsystem {
    //region Drivetrain


    // all of these should be on your control hub
    lateinit var frontLeft: DcMotorEx
    lateinit var frontRight: DcMotorEx
    lateinit var backLeft: DcMotorEx
    lateinit var backRight: DcMotorEx

    lateinit var otos: SparkFunOTOS
    lateinit var drive: MecanumDriveFieldCentric
    lateinit var elbow: Elbow
    lateinit var slide: Slide
    lateinit var endEffector: EndEffector

    //endregion

    //region Scoring Mechanism
    lateinit var extensionMotor1: DcMotorEx
    lateinit var extensionMotor2: DcMotorEx
    lateinit var armMotor: DcMotorEx

    // TODO: Don't store our motors here!
    lateinit var extensionEncoder: Encoder
    lateinit var armEncoder: Encoder

    //endEffector servos
    lateinit var clawServo: Servo
    lateinit var linearServo: Servo
    lateinit var leftDiffServo: Servo
    lateinit var rightDiffServo: Servo

    // axon analog feedback
//    lateinit var clawAnalog: AnalogInput
//    lateinit var clawEncoder: AbsoluteAnalogEncoder

    // control hub
    lateinit var imu: IMU
//    lateinit var colorSensor: RevColorSensorV3
    lateinit var pin0: DigitalChannel
    lateinit var pin1: DigitalChannel

    //endregion

    //region Climb

    lateinit var ptoLeft: CRServo
    lateinit var ptoRight: CRServo

    lateinit var climb: Climb

    //endregion

    //region Global

    lateinit var CONTROL_HUB: LynxModule
    private lateinit var allHubs: List<LynxModule>

    lateinit var localizer: OTOSPoseEstimator

    lateinit var cam: OpenCvCamera

    lateinit var limitswitch: DigitalChannel

    //endregion

//    val initOTOSPose = SparkFunOTOS.Pose2D(
//        when (side) {
//            Side.LEFT -> PoseTuning.startLeftX
//            Side.RIGHT -> PoseTuning.startRightX
//            null -> 0.0
//        }, PoseTuning.startY, initHeading)
    lateinit var pTuning: PoseTuning

    lateinit var motors: List<DcMotorEx>

    lateinit var vs: VoltageSensor

    lateinit var odometry: Odometry

    override fun init() {
        instance = this

        //region Hub Setup

        // List of all the hubs
        var allModules = hardwareMap.getAll(LynxModule::class.java)
        allHubs = allModules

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

//        otos = hardwareMap.get(SparkFunOTOS::class.java, "otos")
//        otos.linearUnit = DistanceUnit.INCH
//        otos.angularUnit = AngleUnit.RADIANS
//        otos.offset = SparkFunOTOS.Pose2D(0.0, 0.0, 0.0)
//        otos.linearScalar = 1.0
//        otos.angularScalar = 1.0
//        otos.calibrateImu()
//        otos.resetTracking()
//        val initHeading = if (alliance == Alliance.RED) 0.0 else Math.PI
//        val initOTOSPose = SparkFunOTOS.Pose2D(0.0, 0.0, initHeading)
//        otos.position = initOTOSPose
//
//        localizer = OTOSPoseEstimator(initOTOSPose, Pose2d(initOTOSPose.x, initOTOSPose.y, Rotation2d(initHeading)))

        frontLeft = motor("frontLeft")
        frontRight = motor("frontRight")
        backLeft = motor("backLeft")
        backRight = motor("backRight")

        motors = listOf(frontLeft, backLeft, backRight, frontRight)

        for (motor in motors) {
            // from rr
            val motorConfigurationType = motor.motorType.clone()
            motorConfigurationType.achieveableMaxRPMFraction = 1.0
            motor.motorType = motorConfigurationType

            motor.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
            motor.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        }

        extensionMotor1 = motor("extension1")
        extensionMotor2 = motor("extension2")

        extensionMotor1.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        extensionMotor1.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        extensionMotor2.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        extensionMotor2.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER

        extensionEncoder = Encoder(extensionMotor1)
        extensionEncoder.reset()

        armMotor = motor("arm")
        armEncoder = Encoder(armMotor)
        armEncoder.reset()

        clawServo = servo("claw")
        linearServo = servo("linear")
        leftDiffServo = servo("leftDiff")
        rightDiffServo = servo("rightDiff")

        vs = hardwareMap.voltageSensor.iterator().next();

//        clawAnalog = hardwareMap.get(AnalogInput::class.java, "clawAnalog")
//        clawEncoder = AbsoluteAnalogEncoder(clawAnalog) // todo: check range

        ptoLeft = crservo("leftClimb")
        ptoRight = crservo("rightClimb")

        climb = Climb(ptoLeft, ptoRight)
        imu = hardwareMap.get(IMU::class.java, "imu")

        val logo = RevHubOrientationOnRobot.LogoFacingDirection.LEFT
        // This was previously UP, but I do not believe that is correct
        val usb = RevHubOrientationOnRobot.UsbFacingDirection.DOWN
        val orientationOnRobot = RevHubOrientationOnRobot(logo, usb)
        imu.initialize(IMU.Parameters(orientationOnRobot))
        imu.resetYaw()

        extensionMotor1.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        extensionMotor2.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE

        extensionMotor1.direction = DcMotorSimple.Direction.FORWARD
        extensionMotor2.direction = DcMotorSimple.Direction.REVERSE

        // reverse our motors here
        frontLeft.direction = DcMotorSimple.Direction.REVERSE
        frontRight.direction = DcMotorSimple.Direction.REVERSE
        backLeft.direction = DcMotorSimple.Direction.REVERSE
        backRight.direction = DcMotorSimple.Direction.FORWARD

        // get color sensor
//        colorSensor = hardwareMap.get(RevColorSensorV3::class.java, "color")
        // set speed to fast
//        (colorSensor.deviceClient as LynxI2cDeviceSynch).setBusSpeed(LynxI2cDeviceSynch.BusSpeed.FAST_400K)

        // get pins too
        limitswitch = hardwareMap.digitalChannel.get("digital0")
        limitswitch.mode = DigitalChannel.Mode.INPUT
//        pin0 = hardwareMap.digitalChannel.get("digital0")
//        pin1 = hardwareMap.digitalChannel.get("digital1")

        val cameraMonitorViewId = hardwareMap.appContext
            .resources.getIdentifier(
                "cameraMonitorViewId",
                "id",
                hardwareMap.appContext.packageName
            )
        val webcamName = hardwareMap.get(WebcamName::class.java, "camera")

        cam = OpenCvCameraFactory.getInstance().createWebcam(webcamName, cameraMonitorViewId)

        //limitswitch = hardwareMap.get(DigitalChannel::class.java, "limitswitch")

        // subsystems
//        drive = MecanumDrive(frontLeft, frontRight, backLeft, backRight)
        slide = Slide(extensionEncoder, extensionMotor1, extensionMotor2, rootTelemetry)//, null)//, limitswitch)
        elbow = Elbow(armMotor, armEncoder, rootTelemetry, slide)
        endEffector = EndEffector(linearServo,clawServo,leftDiffServo,rightDiffServo,rootTelemetry)
        odometry = Odometry(hardwareMap, frontLeft, frontRight, backLeft, backRight, vs, imu)
        slide.init() // give telescope access to elbow

        if(opModeType != OpModeType.AUTO) {
            drive = MecanumDriveFieldCentric(
                frontLeft,
                frontRight,
                backLeft,
                backRight,
                imu,
                alliance,
                rootTelemetry
            )//, otos, rootTelemetry) //LimelightManager(hardwareMap.get(Limelight3A::class.java, "limelight")), alliance, otos, rootTelemetry)
            odometry.poseEstimate = PoseStorage.pose
        }
    }

    fun initLoop() {
        elbow.initPeriodic()
        endEffector.periodic()
    }

    override fun read() {
        //localizer.read()
    }

    override fun update() {
        PoseStorage.pose = odometry.poseEstimate
    }

    override fun write() {
    }

    fun openCam(telemetry: Telemetry) {
        cam.openCameraDeviceAsync(object : OpenCvCamera.AsyncCameraOpenListener {
            override fun onOpened() {
                cam.startStreaming(320, 240, OpenCvCameraRotation.UPRIGHT)
            }

            override fun onError(errorCode: Int) {
                telemetry.addLine("ERROR OPENING CAMERA")
                telemetry.update()
            }
        })
    }

    override fun reset() {
    }

    /**
     * Clears the bulk cache of the control hub, and ignores the expansion hub entirely.
     * We want all of our sensors, encoders, I2C, and digital to be on our control hub.
     */
    fun clearBulkCache() {
        allHubs.forEach { it.clearBulkCache() }
        //CONTROL_HUB.clearBulkCache()
    }

    fun motor(name: String): DcMotorEx = hardwareMap.get(DcMotorEx::class.java, name)
    fun servo(name: String): Servo = hardwareMap.get(Servo::class.java, name)
    fun crservo(name: String): CRServo = hardwareMap.get(CRServo::class.java, name)

    companion object {
        lateinit var instance: Leviathan
            private set
    }
}