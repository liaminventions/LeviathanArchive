package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode

@TeleOp(name = "Driver Controlled", group = "testing")
class DriverControlled: TurtlesOpMode() {
    lateinit var robot: Leviathan

    override fun initialize() {
        robot = Leviathan(
            hardwareMap,
            telemetry
        )

        robot.init()

        var gamepadEx1 = GamepadEx(gamepad1)

        var commandScheduler = CommandScheduler.getInstance()
        commandScheduler.schedule(DriveCommand(gamepadEx1, robot.drive))
    }

    override fun cycle() {
    }
}