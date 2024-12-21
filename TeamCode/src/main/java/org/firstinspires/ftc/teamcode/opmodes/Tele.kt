package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Vector2D.Extensions.left_stick_vector
import org.firstinspires.ftc.teamcode.subsystem.MecanumDrive

@TeleOp(name = "testing drive")
class Tele: TurtlesOpMode() {
    lateinit var robot: Leviathan

    lateinit var drive: MecanumDrive

    override fun initialize() {
        robot = Leviathan(
            hardwareMap,
            telemetry
        )

        robot.init()

        drive = robot.drive
    }

    override fun cycle() {
        drive.drive(
            gamepad1.left_stick_vector,
            driver.rightX * 1.1
        )
    }
}////////