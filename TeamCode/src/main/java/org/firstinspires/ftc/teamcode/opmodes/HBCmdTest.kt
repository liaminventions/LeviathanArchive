package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.cmd.smec.closeClaw
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance

@TeleOp(name = "High Basket Cycle Test")
class HBCmdTest : TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var commands: Commands
    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry)
        robot.init()
        commandScheduler.schedule(DriveCommand(driver, robot.drive, alliance = Alliance.RED))
        commands = Commands(robot,commandScheduler,driver,this, Alliance.RED)

        commandScheduler.schedule(commands.initCommand())
        robot.telescope.defaultCommand = commands.telescopeAdjustCommand(telescopeChangeAmount)

        driver.getGamepadButton(GamepadKeys.Button.A).toggleWhenActive(
            SequentialCommandGroup(
                closeClaw(),
                commands.gotoHighBasketCommand()
            ),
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