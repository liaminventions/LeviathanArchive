package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Vector2D

@TeleOp(name = "Drivetrain Tuning", group = "Tuning")
class DrivetrainTuning: TurtlesOpMode() {
    private var power = 0.0
    lateinit var robot: Leviathan
    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry)
        robot.init()
    }

    override fun cycle() {
        power += 0.005
        robot.drive.drive(Vector2D(-power, 0.0), 0.0)
        val currentSum = robot.drive.backLeft.getCurrent(CurrentUnit.AMPS) +
                robot.drive.backRight.getCurrent(CurrentUnit.AMPS) +
                robot.drive.frontLeft.getCurrent(CurrentUnit.AMPS) +
                robot.drive.frontRight.getCurrent(CurrentUnit.AMPS)
        val currentAverage = currentSum / 4.0
        telemetry.addData("Drivetrain Power", power)
        telemetry.addData("Average Current", currentAverage)
    }
}