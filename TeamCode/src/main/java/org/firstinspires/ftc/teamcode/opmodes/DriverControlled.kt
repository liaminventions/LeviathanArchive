package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.util.ElbowState
import org.firstinspires.ftc.teamcode.util.TelescopeState

@TeleOp(name = "Driver Controlled", group = "testing")
class DriverControlled: TurtlesOpMode() {
    lateinit var robot: Leviathan

    override fun initialize() {
        robot = Leviathan(
            hardwareMap,
            telemetry
        )

        robot.init()
        robot.elbow.changeState(ElbowState.INIT)

        var commandScheduler = CommandScheduler.getInstance()
        commandScheduler.schedule(DriveCommand(driver, robot.drive))

        driver.getGamepadButton(TRIANGLE).whenPressed(
            InstantCommand({
                robot.elbow.changeState(ElbowState.UP)
            })
        )

        driver.getGamepadButton(SQUARE).whenPressed(
            InstantCommand({
                robot.elbow.changeState(ElbowState.DOWN)
            })
        )

        driver.getGamepadButton(CROSS).whenPressed(
            InstantCommand({
                robot.elbow.changeState(ElbowState.READY)
            })
        )

        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(
            InstantCommand({
                robot.telescope.changeState(TelescopeState.IN)
            })
        )

        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(
            InstantCommand({
                robot.telescope.changeState(TelescopeState.OUT)
            })
        )

        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenPressed(
            InstantCommand({
                robot.telescope.changeState(TelescopeState.LOW)
            })
        )

        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT).whenPressed(
            InstantCommand({
                robot.telescope.changeState(TelescopeState.HIGH)
            })
        )

        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(
            InstantCommand({
                robot.telescope.changeState(TelescopeState.ADJUSTABLE)
            })
        )
    }

    override fun cycle() {
    }
}