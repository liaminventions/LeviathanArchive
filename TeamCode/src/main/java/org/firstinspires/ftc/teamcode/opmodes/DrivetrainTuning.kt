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
    private var lastCurrentAverage = 0.0
    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry)
        robot.init()
        robot.drive.setOrientation(0.0)
    }

    override fun cycle() {
        //if (lastCurrentAverage >= 3.0) { power -= 0.001 } else { power += 0.001 }
        power += 0.003
        robot.drive.drive(Vector2D(-power, 0.0), 0.0, 0.0)
        val currentSum = robot.drive.backLeft.getCurrent(CurrentUnit.AMPS) +
                robot.drive.backRight.getCurrent(CurrentUnit.AMPS) +
                robot.drive.frontLeft.getCurrent(CurrentUnit.AMPS) +
                robot.drive.frontRight.getCurrent(CurrentUnit.AMPS)
        val currentAverage = currentSum / 4.0
        telemetry.addData("Drivetrain Power", power)
        telemetry.addData("Average Current", currentAverage)
        println("pow: " + power)
        println("current: " + currentAverage)
        println("1:" + robot.drive.backLeft.getCurrent(CurrentUnit.AMPS))
        println("2:" + robot.drive.backRight.getCurrent(CurrentUnit.AMPS))
        println("3:" + robot.drive.frontLeft.getCurrent(CurrentUnit.AMPS))
        println("4:" + robot.drive.frontRight.getCurrent(CurrentUnit.AMPS))
        lastCurrentAverage = currentAverage
    }

    override fun runDuringInit() {
        TODO("Not yet implemented")
    }
}