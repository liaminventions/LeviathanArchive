package org.firstinspires.ftc.teamcode.opmodes


import com.arcrobotics.ftclib.command.FunctionalCommand
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.WaitCommand
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.cmd.smec.setArmPreset
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.subsystem.Climb
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning.DefaultPivotServoDownPosition
import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning
import org.firstinspires.ftc.teamcode.util.Alliance
import org.firstinspires.ftc.teamcode.util.ElbowState
import org.firstinspires.ftc.teamcode.util.EndEffectorState
import org.firstinspires.ftc.teamcode.util.TelescopeState

open class DriverControlled(
    private val alliance: Alliance
): TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var commands: Commands

    override fun initialize() {
        // Initialize the robot first
        robot = Leviathan(hardwareMap, telemetry)
        robot.init() // Initialize subsystems, including 'elbow'

        // Elbow toggle (UP and DOWN)
        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(
            InstantCommand({
                robot.elbow.set(ElbowState.UP)
                robot.endEffector.linear.set(EndEffectorState.LinearState.DOWN)
                robot.endEffector.pivot.set(EndEffectorState.PivotState.DOWN)
            }, robot.elbow)
        )
        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(
            InstantCommand({
                if ( robot.telescope.targetPos<=TelescopeTuning.TelescopeLowPosition ) {
                    robot.elbow.set(ElbowState.DOWN)
                    robot.endEffector.linear.set(EndEffectorState.LinearState.UP)
                    robot.endEffector.pivot.set(EndEffectorState.PivotState.UP)
                } else {
                    telemetry.addLine("Not moving elbow down because telescope is too high")
                }
            }, robot.elbow, robot.endEffector)
        )

        commandScheduler.schedule(DriveCommand(driver, robot.drive, alliance))
        commands = Commands(robot, commandScheduler, driver, this)
        commandScheduler.schedule(commands.initCommand()) // todo: ensure this doesn't run on init

        /*driver.getGamepadButton(CROSS).whenPressed(
            InstantCommand({
                macros.invoke(Macro.Intake)
            })
        )*/

        robot.telescope.defaultCommand = commands.telescopeAdjustCommand(telescopeChangeAmount)

        driver.getGamepadButton(CROSS).toggleWhenActive(
            commands.initCommand().andThen(
//                intakeCommand()).andThen(
//                telescopeAdjustCommand(driver, robot, telescopeChangeAmount)),
                commands.intakeCommand()),
            commands.grabCommand().andThen(
                commands.travelCommand(),
                WaitCommand(2 * 1000),
                setArmPreset(robot.telescope, TelescopeState.IN)
                ))

        driver.getGamepadButton(CIRCLE).whenPressed(
            InstantCommand(robot.endEffector.claw::toggle, robot.endEffector))

        driver.getGamepadButton(SQUARE).whenPressed(InstantCommand({
            if (robot.endEffector.pivotServo.position == DefaultPivotServoDownPosition) {
                robot.endEffector.linear.set(EndEffectorState.LinearState.UP)
                robot.endEffector.pivot.set(EndEffectorState.PivotState.UP)
            } else {
                robot.endEffector.linear.set(EndEffectorState.LinearState.DOWN)
                robot.endEffector.pivot.set(EndEffectorState.PivotState.DOWN)
            }
        }, robot.endEffector))

        // Intentionally does not require the end effector
        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whileActiveOnce(FunctionalCommand(
            { robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL) },
            {},
            { _ -> robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)},
            { false }))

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
        // driver.getGamepadButton(GamepadKeys.Button.LEFT_STICK_BUTTON).whenPressed(InstantCommand({ robot.drive.setOrientation(180.0) }))
        driver.getGamepadButton(GamepadKeys.Button.LEFT_STICK_BUTTON).whileHeld(InstantCommand({ robot.climb.state = Climb.State.LIFTING }, robot.climb).perpetually())
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_STICK_BUTTON).whileHeld(InstantCommand({ robot.climb.state = Climb.State.RETRACTING }, robot.climb).perpetually())
    }

    override fun cycle() {
    }

    override fun runDuringInit() {

    }
}

@TeleOp(name = "OppMode Red")
class OppModeRed : DriverControlled(Alliance.RED)

@TeleOp(name = "OppMode Blue")
class OppModeBlue : DriverControlled(Alliance.BLUE)