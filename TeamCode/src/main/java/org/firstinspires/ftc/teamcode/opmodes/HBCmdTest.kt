package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.HighLow

@TeleOp(name = "Drive Command Test")
class HBCmdTest : TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands
    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry)
        robot.init()
        commandScheduler.schedule(DriveCommand(driver, robot.drive, alliance = Alliance.RED))
//        cmds = Commands(robot,driver,Alliance.RED)
//
//        commandScheduler.schedule(cmds.initCommand())
//        robot.slide.defaultCommand = cmds.telescopeAdjustCommand(telescopeChangeAmount)
//
//        driver.getGamepadButton(GamepadKeys.Button.A).toggleWhenActive(
//            SequentialCommandGroup(
//                cmds.closeClaw(),
//                cmds.gotoBasket(HighLow.HIGH)
//            ),
//            SequentialCommandGroup(
//                cmds.getDownFromBasket(),
//                cmds.initCommand(),
//            )
//        )
    }

    override fun cycle() {
    }

    override fun runDuringInit() {
    }

}