package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.util.EndEffectorState

@TeleOp(name = "Driver Controlled", group = "testing")
class DriverControlled: TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var macros: Macros
    val wristChangeAmount = 0.01

    override fun initialize() {
        robot = Leviathan(
            hardwareMap,
            telemetry
        )

        macros = Macros(robot)

        robot.init()
        //robot.elbow.changeState(ElbowState.INIT)
        macros.invoke(Macro.Init) // make sure this doesn't run on INIT

        val commandScheduler = CommandScheduler.getInstance()
        commandScheduler.schedule(DriveCommand(driver, robot.drive))

        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(
            InstantCommand({
                robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)
            })
        )

        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(
            InstantCommand({
                robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL)
            })
        )

        driver.getGamepadButton(CROSS).whenPressed(
            InstantCommand({
                macros.invoke(Macro.Intake)
            })
        )

        driver.getGamepadButton(CIRCLE).whenPressed(
            InstantCommand({
                robot.endEffector.claw.toggle()
            })
        )

        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(
            InstantCommand({
                robot.endEffector.wrist.adjust(wristChangeAmount)
            })
        )

        driver.getGamepadButton((GamepadKeys.Button.LEFT_BUMPER)).whenPressed(
            InstantCommand({
                robot.endEffector.wrist.adjust(-wristChangeAmount)
            })
        )
    }

    override fun cycle() {
    }
}