package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.RepeatCommand
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.arcrobotics.ftclib.command.WaitUntilCommand
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning
import org.firstinspires.ftc.teamcode.util.ElbowState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.*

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

class Commands(
    private val robot: Leviathan,
    private val commandScheduler: CommandScheduler,
    private val driver: GamepadEx,
    private val opMode: TurtlesOpMode
) {
    var currentMacro: Macro? = null

    fun invoke(macro: Macro, highLow: HighLow) {
        when (macro) {
            Macro.Basket -> {
                commandScheduler.schedule(basketCommand(highLow))
            }
            Macro.Chamber -> {
                commandScheduler.schedule(chamberCommand(highLow))
            }
            else -> {}
        }
        currentMacro = macro
    }
//    fun enableWristControl() {
//        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(
//            wristHorizontalCommand()
//        )
//        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(
//            wristVerticalCommand()
//        )
//    }
//    fun disableWristControl() {
//        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).cancelWhenActive(
//            wristHorizontalCommand()
//        )
//        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).cancelWhenActive(
//            wristVerticalCommand()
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

    fun basketCommand(highLow: HighLow) = InstantCommand({
        //TODO
    },robot.endEffector,robot.elbow,robot.telescope)

    fun chamberCommand(highLow: HighLow) = InstantCommand({
        //TODO
    },robot.endEffector,robot.elbow,robot.telescope)

    fun initCommand() = InstantCommand({
        robot.endEffector.ready()
    }, robot.endEffector)

    fun telescopeAdjustCommand(
        scale: Double
    ) = RepeatCommand(InstantCommand( {
            val vector =
                driver.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) - TelescopeTuning.TelescopeRetractMult * driver.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER)
            robot.telescope.adjust(vector * scale)
    }, robot.telescope))

    fun travelCommand() = InstantCommand({
        robot.elbow.set(ElbowState.READY)
//        robot.telescope.set(TelescopeState.IN)
    }, robot.elbow)

    fun intakeCommand() = InstantCommand({
        robot.endEffector.pivot.set(PivotState.IN)
        robot.endEffector.linear.set(LinearState.UP)
        robot.elbow.set(ElbowState.DOWN)
    //    robot.telescope.set(TelescopeState.INTAKE)
    //    robot.telescope.wait()
        //robot.telescope.wait(target = TelescopeIntakePosition)
        robot.endEffector.pivot.set(PivotState.OUT)
    },robot.endEffector,robot.elbow //,robot.telescope)
    )

    fun grabCommand() = InstantCommand({
        robot.endEffector.apply {
            pivot.set(PivotState.OUT)
            //pivot.wait()
            claw.set(ClawState.CLOSED)
            //claw.wait()
            pivot.set(PivotState.IN)
        }
    //    robot.telescope.set(TelescopeState.IN)
    //    robot.telescope.wait(target = TelescopeIntakePosition)
    },robot.endEffector//,robot.telescope)
    )

    fun gotoHighBasketCommand() = SequentialCommandGroup(
        robot.endEffector.claw.close(),
        robot.endEffector.pivot.mid(),
        robot.endEffector.linear.down(),
        robot.endEffector.wrist.horizontal(),
        robot.elbow.up(),
        robot.telescope.high(),
        WaitUntilCommand { robot.telescope.isFinished },
        robot.endEffector.pivot.out(),
        WaitCommand(200),
        robot.endEffector.claw.open(),
        WaitCommand(200)
    )

    fun getDownFromBasketCommand() = SequentialCommandGroup(
        robot.endEffector.claw.open(),
        WaitCommand(500),
        robot.endEffector.pivot.compressed(),
        robot.telescope.compressed(),
        WaitUntilCommand { robot.telescope.isFinished },
        InstantCommand({ robot.elbow.set(ElbowState.DOWN) })
    )
}