package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.util.Alliance

class HBCmdTest(): TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var commands: Commands
    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry)
        robot.init()
        commandScheduler.schedule(DriveCommand(driver, robot.drive, alliance = Alliance.RED))
        commands = Commands(robot,commandScheduler,driver,this)

        commandScheduler.schedule(commands.initCommand())

        driver.getGamepadButton(GamepadKeys.Button.A).toggleWhenActive(
            commands.gotoHighBasketCommand(),
            SequentialCommandGroup(
                commands.getDownFromBasketCommand(),
                commands.initCommand(),
            )
        )
    }

    override fun cycle() {
    }

    override fun runDuringInit() {
    }

}