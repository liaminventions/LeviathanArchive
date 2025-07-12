package org.firstinspires.ftc.teamcode.opmodes


import com.arcrobotics.ftclib.command.ConditionalCommand
import com.arcrobotics.ftclib.command.FunctionalCommand
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Globals.instant
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.tuning.SlideTuning
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.EndEffectorState
import org.firstinspires.ftc.teamcode.states.HighLow
import org.firstinspires.ftc.teamcode.states.OpModeType
import org.firstinspires.ftc.teamcode.subsystems.Climb

open class DriverControlledWithCommands(
    private val alliance: Alliance
): TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands

    override fun initialize() {
        // Initialize the robot first
        robot = Leviathan(hardwareMap, telemetry, alliance, OpModeType.TELEOP, null)
        robot.init()
        cmds = Commands(robot, driver, alliance)

        // MANUAL CONTROLS

        // Elbow toggle (UP and DOWN)
//        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(
//            InstantCommand({
//                robot.elbow.set(ElbowState.UP)
//                robot.endEffector.rail.set(EndEffectorState.RailState.DOWN)
//            }, robot.elbow)
//        )
//        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(
//            InstantCommand({
//                if ( robot.slide.targetPos<=SlideTuning.lowPosition ) {
//                    robot.elbow.set(ElbowState.DOWN)
//                    robot.endEffector.rail.set(EndEffectorState.RailState.UP)
//                    robot.endEffector.skew.set(EndEffectorState.SkewState.UP)
//                } else {
//                    telemetry.addLine("Not moving elbow down because telescope is too high")
//                }
//            }, robot.elbow, robot.endEffector)
//        )

        // Intentionally does not require the end effector
//        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whileActiveOnce(FunctionalCommand(
//            { robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL) },
//            {},
//            { _ -> robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)},
//            { false }))
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(InstantCommand({
            if(robot.endEffector.diff.twist < robot.endEffector.config.twistVertical)
                robot.endEffector.diff.adjustTwist(robot.endEffector.config.twist45)
        }))

        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(InstantCommand({
            if(robot.endEffector.diff.twist > -robot.endEffector.config.twistVertical)
                robot.endEffector.diff.adjustTwist(-robot.endEffector.config.twist45)
        }))

        // SHARE AND OPTION - for linear
//        driver.getGamepadButton(GamepadKeys.Button.START).whenPressed(
//            InstantCommand({
//                robot.endEffector.rail.set(EndEffectorState.RailState.UP)
//            }, robot.endEffector)
//        )
//        driver.getGamepadButton(GamepadKeys.Button.BACK).whenPressed(
//            InstantCommand({
//                robot.endEffector.rail.set(EndEffectorState.RailState.DOWN)
//            }, robot.endEffector)
//        )

        // Pivot controls
//        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT).whenPressed(
//            InstantCommand({
//                robot.endEffector.skew.set(EndEffectorState.SkewState.DOWN)
//            }, robot.endEffector)
//        )
//        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenPressed(
//            InstantCommand({
//                robot.endEffector.skew.set(EndEffectorState.SkewState.UP)
//            }, robot.endEffector)
//        )

        driver.getGamepadButton(GamepadKeys.Button.LEFT_STICK_BUTTON).whileHeld(InstantCommand({ robot.climb.state = Climb.State.LIFTING }, robot.climb).perpetually())
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_STICK_BUTTON).whileHeld(InstantCommand({ robot.climb.state = Climb.State.RETRACTING }, robot.climb).perpetually())

        // COMMAND-BASED CONTROLS

        commandScheduler.schedule(cmds.initCommand())
        commandScheduler.schedule(DriveCommand(driver, robot.drive, alliance))
        robot.slide.defaultCommand = cmds.telescopeAdjustCommand(telescopeChangeAmount)

        driver.getGamepadButton(TRIANGLE).whenPressed(cmds.toggleBasket(HighLow.HIGH))
        driver.getGamepadButton(GamepadKeys.Button.BACK).whenPressed(cmds.toggleBasket(HighLow.LOW))
        driver.getGamepadButton(CROSS).whenPressed(cmds.toggleIntake())
        driver.getGamepadButton(CIRCLE).whenPressed(cmds.toggleClaw())

        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(cmds.getSpecimen())
        driver.getGamepadButton(GamepadKeys.Button.X).whenPressed(cmds.toggleSpecimen(HighLow.HIGH))
        driver.getGamepadButton(GamepadKeys.Button.START).whenPressed(cmds.toggleSpecimen(HighLow.LOW))
        // disable color sensor
        //driver.getGamepadButton(GamepadKeys.Button.Y).whenPressed(commands.disableColorSensor())
    }

    override fun cycle() {
        telemetry.addData("hozSafe: ", cmds.hozSafe())
        telemetry.addData("specimenToggle", cmds.specimenToggle)
        telemetry.addData("atBasket", cmds.atBasket)
    }

    override fun runDuringInit() {
    }
}

@TeleOp(name = "OpMode Red")
class OpModeRedCommands : DriverControlledWithCommands(Alliance.RED)

@TeleOp(name = "OpMode Blue")
class OpModeBlueCommands : DriverControlledWithCommands(Alliance.BLUE)