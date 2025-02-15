package org.firstinspires.ftc.teamcode.opmodes


import com.arcrobotics.ftclib.command.Command
import com.arcrobotics.ftclib.command.ConditionalCommand
import com.arcrobotics.ftclib.command.FunctionalCommand
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.SelectCommand
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.EndEffectorState
import org.firstinspires.ftc.teamcode.subsystems.Climb
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning

open class DriverControlledWithCommands(
    private val alliance: Alliance
): TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands

    override fun initialize() {
        // Initialize the robot first
        robot = Leviathan(hardwareMap, telemetry)
        robot.init()
        cmds = Commands(robot, commandScheduler, driver, this, alliance)

        // Elbow toggle (UP and DOWN)
        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(
            InstantCommand({
                robot.elbow.set(ElbowState.UP)
                robot.endEffector.rail.set(EndEffectorState.RailState.DOWN)
                robot.endEffector.skew.set(EndEffectorState.SkewState.DOWN)
            }, robot.elbow)
        )
        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(
            InstantCommand({
                if ( robot.telescope.targetPos<=TelescopeTuning.lowPosition ) {
                    robot.elbow.set(ElbowState.DOWN)
                    robot.endEffector.rail.set(EndEffectorState.RailState.UP)
                    robot.endEffector.skew.set(EndEffectorState.SkewState.UP)
                } else {
                    telemetry.addLine("Not moving elbow down because telescope is too high")
                }
            }, robot.elbow, robot.endEffector)
        )

        commandScheduler.schedule(cmds.initCommand())
        commandScheduler.schedule(DriveCommand(driver, robot.drive, alliance))
        robot.telescope.defaultCommand = cmds.telescopeAdjustCommand(telescopeChangeAmount)
        var hasSample = false
        var hasSpecimen = false

        // high basket toggle
        driver.getGamepadButton(TRIANGLE).whenPressed(
            ConditionalCommand(
                cmds.gotoHighBasketCommand(),
                cmds.getDownFromBasketCommand().alongWith(cmd{hasSample=false})
            ) { hasSample }
        )

//        driver.getGamepadButton(CROSS).toggleWhenActive(cmds.intake(), cmds.grabFromSub())
        // come back / intake
        driver.getGamepadButton(CROSS).whenPressed(
            ConditionalCommand(
                cmds.getBackFromSub(), cmds.intake()
            ) { hasSample }
        )

        // disable color sensor
//        driver.getGamepadButton(GamepadKeys.Button.Y).whenPressed(commands.disableColorSensor())

        // todo
        driver.getGamepadButton(CIRCLE).toggleWhenActive(
            (if (robot.elbow.targetPos<=ElbowTuning.midPosition) cmds.grab() else cmds.closeClaw()).alongWith(cmd{hasSample=true}),
            (if (robot.elbow.targetPos<= ElbowTuning.midPosition) cmds.letGo() else cmds.openClaw()).alongWith(cmd{hasSample=false})
        )

//        driver.getGamepadButton(SQUARE).whenPressed(InstantCommand({
//            if (robot.endEffector.diff.skewState == EndEffectorState.SkewState.DOWN) {
//                robot.endEffector.rail.set(EndEffectorState.RailState.UP)
//                robot.endEffector.skew.set(EndEffectorState.SkewState.UP)
//            } else {
//                robot.endEffector.rail.set(EndEffectorState.RailState.DOWN)
//                robot.endEffector.skew.set(EndEffectorState.SkewState.DOWN)
//            }
//        }, robot.endEffector))
//        driver.getGamepadButton(SQUARE).whenPressed(
//            SelectCommand(
//                HashMap<Object, Command>() {{
//                    put
//                }}
//            )
//        )

       driver.getGamepadButton(SQUARE).whenPressed(cmds.getSpecimen())
       driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(cmds.toggleSpecimen())

        // Intentionally does not require the end effector
        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whileActiveOnce(FunctionalCommand(
            { robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL) },
            {},
            { _ -> robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)},
            { false }))

        // SHARE AND OPTION - for linear
        driver.getGamepadButton(GamepadKeys.Button.START).whenPressed(
            InstantCommand({
                robot.endEffector.rail.set(EndEffectorState.RailState.UP)
            }, robot.endEffector)
        )
        driver.getGamepadButton(GamepadKeys.Button.BACK).whenPressed(
            InstantCommand({
                robot.endEffector.rail.set(EndEffectorState.RailState.DOWN)
            }, robot.endEffector)
        )

        // Pivot controls
        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT).whenPressed(
            InstantCommand({
                robot.endEffector.skew.set(EndEffectorState.SkewState.DOWN)
            }, robot.endEffector)
        )
        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenPressed(
            InstantCommand({
                robot.endEffector.skew.set(EndEffectorState.SkewState.UP)
            }, robot.endEffector)
        )
        // does this work..??
//        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(InstantCommand({ robot.drive.setOrientation(robot.drive.forwardDir) }))

        driver.getGamepadButton(GamepadKeys.Button.LEFT_STICK_BUTTON).whileHeld(InstantCommand({ robot.climb.state = Climb.State.LIFTING }, robot.climb).perpetually())
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_STICK_BUTTON).whileHeld(InstantCommand({ robot.climb.state = Climb.State.RETRACTING }, robot.climb).perpetually())

    }

    override fun cycle() {
    }

    override fun runDuringInit() {
    }
}

@TeleOp(name = "OpMode Red Commands")
class OpModeRedCommands : DriverControlledWithCommands(Alliance.RED)

@TeleOp(name = "OpMode Blue Commands")
class OpModeBlueCommands : DriverControlledWithCommands(Alliance.BLUE)