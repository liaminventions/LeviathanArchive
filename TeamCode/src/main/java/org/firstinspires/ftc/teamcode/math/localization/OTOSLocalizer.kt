package org.firstinspires.ftc.teamcode.math.localization
//
//import com.acmerobotics.dashboard.config.Config
//import com.acmerobotics.roadrunner.Vector2d
//import com.qualcomm.hardware.sparkfun.SparkFunOTOS
//import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
//import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
//import org.firstinspires.ftc.teamcode.interfaces.ISubsystem
//import org.firstinspires.ftc.teamcode.math.Pose2D
//import org.firstinspires.ftc.teamcode.math.Vector2D
//
//@Config
//object LocalizerConfig {
//    @JvmField var angularScalar = 1.0
//    @JvmField var linearScalar = 1.0
//}
//
//class OTOSLocalizer(val otos: SparkFunOTOS): Localizer, ISubsystem {
//    private var lastSDKPose = SparkFunOTOS.Pose2D(
//        0.0, 0.0, 0.0
//    )
//
//    private var currentAngle = lastSDKPose.h
//
//    var currPose: Pose2D = Pose2D(0.0, 0.0 ,0.0)
//    var currVelocity = Vector2D(0.0, 0.0)
//
//    companion object {
//        val global = LocalizerConfig
//    }
//
//
//    override fun getPose(): Pose2D {
//        return currPose
//    }
//
//    fun getVelocity(): Vector2D {
//        return currVelocity
//    }
//
//    override fun getAngle(): Double {
//        return currentAngle
//    }
//
//    override fun init() {
//        otos.calibrateImu()
//
//        lastSDKPose = SparkFunOTOS.Pose2D(
//            0.0, 0.0, 0.0
//        )
//    }
//
//    override fun read() {
//       lastSDKPose = otos.position
//
//        currentAngle = lastSDKPose.h
//
//        currPose = Pose2D(
//            lastSDKPose.x,
//            lastSDKPose.y,
//            lastSDKPose.h
//        )
//
//        val velocity = otos.velocity
//
//        currVelocity = Vector2D(velocity.x, velocity.y)
//    }
//
//    override fun update() {
//    }
//
//    override fun write() {
//    }
//
//    override fun reset() {
//        otos.resetTracking()
//    }
//}