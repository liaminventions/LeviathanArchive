package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.RepeatCommand
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.util.ElbowState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.ClawState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.LinearState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.PivotState

enum class Macro {
    Intake,
    Travel,
    Basket,
    Chamber,
    Init
}

enum class HighLow {
    High,
    Low
}

// this class needs some updating

class Commands(
    private val robot: Leviathan,
    private val commandScheduler: CommandScheduler,
    private val driver: GamepadEx,
    private val opMode: TurtlesOpMode
) {
    var currentMacro: Macro? = null
    var intakeDone = false

    fun invoke(macro: Macro, highLow: HighLow) {
        when (macro) {
            Macro.Basket -> {
                commandScheduler.schedule(basketCommand(robot,highLow))
            }
            Macro.Chamber -> {
                commandScheduler.schedule(chamberCommand(robot,highLow))
            }
            else -> {}
        }
        currentMacro = macro
    }
//    fun enableWristControl() {
//        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(
//            wristHorizontalCommand(robot)
//        )
//        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(
//            wristVerticalCommand(robot)
//        )
//    }
//    fun disableWristControl() {
//        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).cancelWhenActive(
//            wristHorizontalCommand(robot)
//        )
//        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).cancelWhenActive(
//            wristVerticalCommand(robot)
//        )
//    }
//}
//
//fun wristHorizontalCommand(robot: Leviathan) = InstantCommand({
//    println("left bumper pressed")
//    robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)
//},robot.endEffector)
//
//fun wristVerticalCommand(robot: Leviathan) = InstantCommand({
//    println("right bumper pressed")
//    robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL)
//},robot.endEffector)

    fun basketCommand(robot: Leviathan, highLow: HighLow) = InstantCommand({
        //TODO
    },robot.endEffector,robot.elbow,robot.telescope)

    fun chamberCommand(robot: Leviathan, highLow: HighLow) = InstantCommand({
        //TODO
    },robot.endEffector,robot.elbow,robot.telescope)

    fun initCommand(robot: Leviathan) = InstantCommand({
        robot.endEffector.ready()
    }, robot.endEffector)

    fun telescopeAdjustCommand(
        gamepad: GamepadEx,
        robot: Leviathan,
        scale: Double
    ) = RepeatCommand(InstantCommand( {
            val vector =
                gamepad.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) - gamepad.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER)
            robot.telescope.adjust(vector * scale)
    }, robot.telescope))

    fun travelCommand(robot: Leviathan) = InstantCommand({
        robot.elbow.set(ElbowState.READY)
//        robot.telescope.set(TelescopeState.IN)
    }, robot.elbow)

    fun intakeCommand(robot: Leviathan) = InstantCommand({
        robot.endEffector.pivot.set(PivotState.UP)
        robot.endEffector.linear.set(LinearState.UP)
        robot.elbow.set(ElbowState.DOWN)
    //    robot.telescope.set(TelescopeState.INTAKE)
    //    robot.telescope.wait()
        //robot.telescope.wait(target = TelescopeIntakePosition)
        robot.endEffector.pivot.set(PivotState.DOWN)
    },robot.endEffector,robot.elbow //,robot.telescope)
    )

    fun grabCommand(robot: Leviathan) = InstantCommand({
        robot.endEffector.apply {
            pivot.set(PivotState.DOWN)
            //pivot.wait()
            claw.set(ClawState.CLOSED)
            //claw.wait()
            pivot.set(PivotState.UP)
        }
    //    robot.telescope.set(TelescopeState.IN)
    //    robot.telescope.wait(target = TelescopeIntakePosition)
    },robot.endEffector//,robot.telescope)
    )
}