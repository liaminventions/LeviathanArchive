//package org.firstinspires.ftc.teamcode.opmodes
//
//
//import com.arcrobotics.ftclib.command.InstantCommand
//import com.arcrobotics.ftclib.command.ParallelCommandGroup
//import com.arcrobotics.ftclib.command.SequentialCommandGroup
//import com.arcrobotics.ftclib.gamepad.GamepadKeys
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp
//import org.firstinspires.ftc.teamcode.Commands
//import org.firstinspires.ftc.teamcode.DriveCommand
//import org.firstinspires.ftc.teamcode.Leviathan
//import org.firstinspires.ftc.teamcode.cmd.smec.ee
//import org.firstinspires.ftc.teamcode.cmd.smec.elbow
//import org.firstinspires.ftc.teamcode.cmd.smec.telescope
//import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
//import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning
//import org.firstinspires.ftc.teamcode.states.Alliance
//import org.firstinspires.ftc.teamcode.states.ElbowState
//import org.firstinspires.ftc.teamcode.states.EndEffectorState
//
//open class DriverControlledWithCommandsIsFinishedTest(
//    private val alliance: Alliance?
//): TurtlesOpMode() {
//    lateinit var robot: Leviathan
//    lateinit var cmd: Commands
//
//    override fun initialize() {
//        // Initialize the robot first
//        robot = Leviathan(hardwareMap, telemetry)
//        robot.init() // Initialize subsystems, including 'elbow'
//
//        // Elbow toggle (UP and DOWN)
//        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(
//            InstantCommand({
//                robot.elbow.set(ElbowState.UP)
//                robot.endEffector.rail.set(EndEffectorState.RailState.DOWN)
//                robot.endEffector.pivot.set(EndEffectorState.PivotState.DOWN)
//            }, robot.elbow)
//        )
//        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(
//            InstantCommand({
//                if ( robot.telescope.targetPos<=TelescopeTuning.lowPosition ) {
//                    robot.elbow.set(ElbowState.DOWN)
//                    robot.endEffector.rail.set(EndEffectorState.RailState.UP)
//                    robot.endEffector.pivot.set(EndEffectorState.PivotState.UP)
//                } else {
//                    telemetry.addLine("Not moving elbow down because telescope is too high")
//                }
//            }, robot.elbow, robot.endEffector)
//        )
//
//        commandScheduler.schedule(cmd.initCommand())
//        commandScheduler.schedule(DriveCommand(driver, robot.drive, alliance))
//        robot.telescope.defaultCommand = cmd.telescopeAdjustCommand(telescopeChangeAmount)
//
//        // high basket toggle
//        driver.getGamepadButton(GamepadKeys.Button.A).toggleWhenActive(
//            SequentialCommandGroup(
//                ParallelCommandGroup(
//                    elbow.up(),
//                    telescope.high(),
//                    ee.claw.close(),
//                    ee.pivot.mid(),
//                    ee.wrist.horizontal(),
//                    ee.rail.down()
//                ),
//                robot.endEffector.pivot.up()
//            ),
//            SequentialCommandGroup(
//                ee.claw.open(),
//                ParallelCommandGroup(
//                    ee.pivot.down(),
//                    telescope.compressed(),
//                    // is this needed??
//                    elbow.mid()
//                ),
//                elbow.down()
//            )
//        )
//
//        // intake from sub or ground toggle
//        driver.getGamepadButton(GamepadKeys.Button.B).toggleWhenActive(
//            SequentialCommandGroup(
//                ParallelCommandGroup(
//                    ee.pivot.up(),
//                    telescope.compressed()
//                ),
//                ParallelCommandGroup(
//                    elbow.down(),
//                    ee.claw.open(),
//                    ee.wrist.horizontal(),
//                    ee.pivot.down(),
//                    ee.rail.up()
//                ),
//                ee.rail.down(),
//                ee.claw.close(),
//                ParallelCommandGroup(
//                    ee.pivot.up(),
//                    ee.rail.up(),
//                    telescope.compressed()
//                )
//            )
//        )
//
//        // todo
////        driver.getGamepadButton(CIRCLE).whenPressed(
////            InstantCommand(robot.endEffector.claw::toggle, robot.endEffector))
//
////        driver.getGamepadButton(SQUARE).whenPressed(InstantCommand({
////            if (robot.endEffector.pivotServo.position == DefaultPivotServoDownPosition) {
////                robot.endEffector.linear.set(EndEffectorState.LinearState.UP)
////                robot.endEffector.pivot.set(EndEffectorState.PivotState.UP)
////            } else {
////                robot.endEffector.linear.set(EndEffectorState.LinearState.DOWN)
////                robot.endEffector.pivot.set(EndEffectorState.PivotState.DOWN)
////            }
////        }, robot.endEffector))
//
//        // Intentionally does not require the end effector
////        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whileActiveOnce(FunctionalCommand(
////            { robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL) },
////            {},
////            { _ -> robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)},
////            { false }))
//
//        // SHARE AND OPTION - for linear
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
//
//        // Pivot controls
//        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT).whenPressed(
//            InstantCommand({
//                robot.endEffector.pivot.set(EndEffectorState.PivotState.DOWN)
//            }, robot.endEffector)
//        )
//        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenPressed(
//            InstantCommand({
//                robot.endEffector.pivot.set(EndEffectorState.PivotState.UP)
//            }, robot.endEffector)
//        )
//        driver.getGamepadButton(GamepadKeys.Button.LEFT_STICK_BUTTON).whenPressed(InstantCommand({ robot.drive.setOrientation(180.0) }))
//
//
//    }
//
//    override fun cycle() {
//    }
//
//    override fun runDuringInit() {
//    }
//}
//
//@TeleOp(name = "Commands Test")
//class OpModeCommandsTest : DriverControlledWithCommandsIsFinishedTest(null)