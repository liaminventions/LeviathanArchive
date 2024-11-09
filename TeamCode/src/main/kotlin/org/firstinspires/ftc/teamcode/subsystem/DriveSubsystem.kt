package org.firstinspires.ftc.teamcode.subsystem

import net.unnamedrobotics.lib.command.Status
import net.unnamedrobotics.lib.hardware.interfaces.Motor
import net.unnamedrobotics.lib.math.Pose
import net.unnamedrobotics.lib.subsystem.Subsystem
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class DriveSubsystem(
    private val frontLeft: Motor,
    private val frontRight: Motor,
    private val backLeft: Motor,
    private val backRight: Motor,
) : Subsystem() {
    override fun init() {}

    fun drive(drive: Pose) {
        val strafeSpeed = -drive.y
        val forwardSpeed = -drive.x

        val r = hypot(-strafeSpeed, forwardSpeed)
        val robotAngle = atan2(forwardSpeed, -strafeSpeed) + Math.PI / 4
        val rightX = drive.angle

        val frontLeftPower = r * cos(robotAngle) + rightX
        val frontRightPower = -r * sin(robotAngle) + rightX
        val backLeftPower = -r * cos(robotAngle) + rightX
        val backRightPower = r * sin(robotAngle) + rightX

        frontLeft.power = frontLeftPower
        frontRight.power = frontRightPower
        backLeft.power = backLeftPower
        backRight.power = backRightPower
    }

    override fun loop() {}

    override fun read() {}

    override fun write() {}

    override fun end(status: Status) {}
}