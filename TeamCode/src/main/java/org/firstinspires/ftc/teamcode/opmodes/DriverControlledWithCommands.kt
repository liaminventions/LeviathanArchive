package org.firstinspires.ftc.teamcode.opmodes


import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.arcrobotics.ftclib.command.WaitUntilCommand
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning
import org.firstinspires.ftc.teamcode.util.Alliance
import org.firstinspires.ftc.teamcode.util.ElbowState
import org.firstinspires.ftc.teamcode.util.EndEffectorState

open class DriverControlledWithCommands(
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

        commandScheduler.schedule(commands.initCommand(robot))
        commandScheduler.schedule(DriveCommand(driver, robot.drive, alliance))
        robot.telescope.defaultCommand = commands.telescopeAdjustCommand(driver, robot, telescopeChangeAmount)

        // high basket toggle
        driver.getGamepadButton(GamepadKeys.Button.A).toggleWhenActive(
            SequentialCommandGroup(
                InstantCommand({
                    robot.elbow.up()
                    robot.telescope.high()
                    robot.endEffector.apply {
                        claw.close()
                        pivot.mid()
                        wrist.horizontal()
                        linear.down()
                    }
                }),
                WaitUntilCommand { robot.telescope.isFinished },
                InstantCommand({ robot.endEffector.pivot.up() })
            ),
            SequentialCommandGroup(
                InstantCommand({ robot.endEffector.claw.open() }),
                WaitCommand(500),
                InstantCommand({
                    robot.endEffector.pivot.down()
                    robot.elbow.mid()
                }),
                // is this needed??
                WaitUntilCommand { robot.telescope.isFinished },
                InstantCommand({ robot.elbow.down() })
            )
        )

        // intake from sub or ground toggle
        driver.getGamepadButton(GamepadKeys.Button.B).toggleWhenActive(
            InstantCommand({
                robot.elbow.down()
                robot.telescope.compressed()
                robot.endEffector.apply {
                    claw.open()
                    wrist.horizontal()
                    pivot.down()
                    linear.up()
                }
            }),
            SequentialCommandGroup(
                InstantCommand({ robot.endEffector.linear.down() }),
                WaitCommand(500),
                InstantCommand({ robot.endEffector.claw.close() }),
                WaitCommand(500),
                InstantCommand({
                    robot.endEffector.pivot.up()
                    robot.endEffector.linear.up()
                    robot.telescope.compressed()
                })
            )
        )

        // todo
//        driver.getGamepadButton(CIRCLE).whenPressed(
//            InstantCommand(robot.endEffector.claw::toggle, robot.endEffector))

//        driver.getGamepadButton(SQUARE).whenPressed(InstantCommand({
//            if (robot.endEffector.pivotServo.position == DefaultPivotServoDownPosition) {
//                robot.endEffector.linear.set(EndEffectorState.LinearState.UP)
//                robot.endEffector.pivot.set(EndEffectorState.PivotState.UP)
//            } else {
//                robot.endEffector.linear.set(EndEffectorState.LinearState.DOWN)
//                robot.endEffector.pivot.set(EndEffectorState.PivotState.DOWN)
//            }
//        }, robot.endEffector))

        // Intentionally does not require the end effector
//        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whileActiveOnce(FunctionalCommand(
//            { robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL) },
//            {},
//            { _ -> robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)},
//            { false }))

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
        driver.getGamepadButton(GamepadKeys.Button.LEFT_STICK_BUTTON).whenPressed(InstantCommand({ robot.drive.setOrientation(180.0) }))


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