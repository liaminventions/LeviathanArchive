package org.firstinspires.ftc.teamcode.utils

import net.unnamedrobotics.lib.command.Status
import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import net.unnamedrobotics.lib.math.Pose
import net.unnamedrobotics.lib.math.Vector2
import net.unnamedrobotics.lib.subsystem.Subsystem
import net.unnamedrobotics.lib.hardware.interfaces.Encoder
import net.unnamedrobotics.lib.math.Twist
import net.unnamedrobotics.lib.util.Timer
import net.unnamedrobotics.lib.math.Angle
import net.unnamedrobotics.lib.math.inches
import net.unnamedrobotics.lib.math.radians
import com.qualcomm.robotcore.hardware.IMU

/**
 * A simple odometry implementation that uses 2 deadwheels to calculate the position of the robot.
 * Assumes constant velocity inbetween updates.
 */
class ThreeWheelConstantVelocityOdometry(
    private val backWheel: Encoder,
    private val leftWheel: Encoder,
    private val rightWheel: Encoder,
    private val ticksPerWheelRevolution: Double,
    private val wheelDiameter: Double,
    private val backWheelDistance: Double,
    private val imu: IMU
): Subsystem() {

    val timer = Timer()
    var currentPose = Pose()

    fun getPose() = currentPose
    fun setPose(pose: Pose) {
        currentPose = pose
    }

    fun reset() = setPose(Pose())

    fun heading() = imu.getRobotOrientation(AxesReference.INTRINSIC, AxesOrder.ZYX, org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.RADIANS).firstAngle

    var latestTwist: Twist = Twist(0.0, 0.0, 0.0, 0.02)

    private var previousHeading: Angle = 0.radians
    private var prevLeftCounts: Double = 0.0
    private var prevRightCounts: Double = 0.0
    private var prevBackCounts: Double = 0.0


    var yMultiplier = 1.0
    var xMultiplier = 1.0

    override fun loop() {
        timer.update()
        val leftInches = leftWheel.getCounts() / ticksPerWheelRevolution * wheelDiameter * Math.PI
        val rightInches = rightWheel.getCounts() / ticksPerWheelRevolution * wheelDiameter * Math.PI
        val backInches = backWheel.getCounts() / ticksPerWheelRevolution * wheelDiameter * Math.PI

        val deltaLeftCounts = leftInches - prevLeftCounts
        val deltaRightCounts = rightInches - prevRightCounts
        val deltaBackCounts = backInches - prevBackCounts

        val currentHeading = heading().radians
        val deltaHeading = (currentHeading - previousHeading).normalize()

        val robotRelativeX: Double = (deltaLeftCounts + deltaRightCounts) / 2.0
        val robotRelativeY: Double = deltaBackCounts - backWheelDistance * deltaHeading

        val distanceMoved: Double =
            sqrt((robotRelativeX * robotRelativeX) + (robotRelativeY * robotRelativeY))
        val angleMoved = (-currentHeading + atan2(robotRelativeY, robotRelativeX).radians + ((currentHeading - previousHeading) / 2.0))

        val travelled = Vector2(
            cos(angleMoved.value) * distanceMoved,
            sin(angleMoved.value) * distanceMoved
        )

        latestTwist = Twist(
            (travelled.y * xMultiplier).inches,
            (travelled.x * yMultiplier).inches,
            currentHeading - previousHeading,
            timer.deltaTime
        )

        currentPose += latestTwist

        prevBackCounts = backInches
        prevLeftCounts = leftInches
        prevRightCounts = rightInches
        previousHeading = currentHeading

    }
    override fun end(status: Status) {
    }

    override fun init() {
    }

    override fun read() {
    }

    override fun write() {
    }
}