package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.OpModeType

open class SimpleAutonomous(val movement: Vector2D): TurtlesOpMode() {
    lateinit var robot: Leviathan

    override fun initialize() {
        // Initialize the robot first
        robot = Leviathan(hardwareMap, telemetry, alliance = Alliance.RED, OpModeType.AUTO)
        robot.init() // Initialize subsystems, including 'elbow'
    }

    override fun cycle() {
        robot.drive.drive(movement, 0.0, 0.0)
    }

    override fun runDuringInit() {
        TODO("Not yet implemented")
    }
}

@Autonomous(name = "Drive To Left", group = "Scrimmage")
class DriveLeftAuto : SimpleAutonomous(Vector2D(0.0, 0.2))

@Autonomous(name = "Drive To Right", group = "Scrimmage")
class DriveRightAuto : SimpleAutonomous(Vector2D(0.0, -0.2))