package org.firstinspires.ftc.teamcode.opmodes

import com.acmerobotics.dashboard.config.Config
import com.arcrobotics.ftclib.command.FunctionalCommand
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.RepeatCommand
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.EndEffectorState

@Config
object ManualConfig {
    @JvmField var elbowSpeed = 0.15
    @JvmField var skewSpeed = 0.01
}

@TeleOp(name = "Manual Adjust")
class ManualAdjust : TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands
    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry)
        robot.init()
        commandScheduler.schedule(DriveCommand(driver, robot.drive, alliance = Alliance.RED))
        cmds = Commands(robot,driver,Alliance.RED)

        commandScheduler.schedule(cmds.initCommand())
        robot.slide.defaultCommand = cmds.telescopeAdjustCommand(telescopeChangeAmount)

        // Intentionally does not require the end effector
        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whileActiveOnce(
            FunctionalCommand(
            { robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL) },
            {},
            { _ -> robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)},
            { false })
        )

        // SHARE AND OPTION - for linear
        driver.getGamepadButton(GamepadKeys.Button.START).whenPressed(robot.endEffector.rail.up())
        driver.getGamepadButton(GamepadKeys.Button.BACK).whenPressed(robot.endEffector.rail.down())

        driver.getGamepadButton(CIRCLE).toggleWhenActive(
            robot.endEffector.claw.close(), robot.endEffector.claw.open()
        )

        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenHeld(RepeatCommand(InstantCommand({robot.elbow.adjust(ManualConfig.elbowSpeed)})))
        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenHeld(RepeatCommand(InstantCommand({robot.elbow.adjust(-ManualConfig.elbowSpeed)})))
        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenHeld(RepeatCommand(InstantCommand({robot.endEffector.skew.adjust(-ManualConfig.skewSpeed)})))
        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT).whenHeld(RepeatCommand(InstantCommand({robot.endEffector.skew.adjust(ManualConfig.skewSpeed)})))
    }

    override fun cycle() {
    }

    override fun runDuringInit() {
    }

}