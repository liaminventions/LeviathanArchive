package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.CommandBase
import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.gamepad.GamepadEx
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

    override fun initialize() {
        // Initialize the robot first
        robot = Leviathan(hardwareMap, telemetry)
        robot.init() // Initialize subsystems, including 'elbow'

        // Elbow toggle (UP and DOWN)
        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(
            InstantCommand({
                robot.elbow.toggleUpDown(true) // Set to "UP" position
            }, robot.elbow)
        )
        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(
            InstantCommand({
                robot.elbow.toggleUpDown(false) // Set to "DOWN" position
            }, robot.elbow)
        )

        commandScheduler.schedule(DriveCommand(driver, robot.drive))
        macros = Macros(robot, commandScheduler, driver, this)
        macros.invoke(Macro.Init) // Ensure this doesn't run on INIT

        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(
            InstantCommand({
                println("left bumper pressed")
                robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)
            }, robot.endEffector)
        )
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(
            InstantCommand({
                println("right bumper pressed")
                robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL)
            }, robot.endEffector)
        )
        driver.getGamepadButton(CROSS).whenPressed(
            InstantCommand({
                macros.invoke(Macro.Intake)
            })
        )
        driver.getGamepadButton(CIRCLE).whenPressed(
            InstantCommand({
                robot.endEffector.claw.toggle()
            }, robot.endEffector)
        )
        // SHARE AND OPTION - for linear
        driver.getGamepadButton(GamepadKeys.Button.START).whenPressed(
            InstantCommand({
                robot.endEffector.linear.set(EndEffectorState.LinearState.UP)
            }, robot.endEffector)
        )
        driver.getGamepadButton(GamepadKeys.Button.BACK).whenPressed(
            InstantCommand({
                robot.endEffector.linear.set(EndEffectorState.LinearState.DOWN)
            }, robot.endEffector)
        )
        // Pivot controls
        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT).whenPressed(
            InstantCommand({
                robot.endEffector.pivot.set(EndEffectorState.PivotState.DOWN)
            }, robot.endEffector)
        )
        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenPressed(
            InstantCommand({
                robot.endEffector.pivot.set(EndEffectorState.PivotState.UP)
            }, robot.endEffector)
        )
        commandScheduler.schedule(TelescopeAdjustCommand(driver, robot, telescopeChangeAmount))
    }

    override fun cycle() {
    }

    class TelescopeAdjustCommand(val gamepad: GamepadEx, val robot: Leviathan, val scale: Double) :
        CommandBase() {
        override fun execute() {
            val vector = gamepad.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) - gamepad.getTrigger(
                GamepadKeys.Trigger.LEFT_TRIGGER
            )
            robot.telescope.adjust(vector * scale)
        }
    }
}