package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.CommandBase
import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.util.ElbowState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.ClawState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.LinearState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.PivotState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.WristState
import org.firstinspires.ftc.teamcode.util.TelescopeState

enum class Macro {
    Intake,
    Travel,
    Init
}

class Macros(
    private val robot: Leviathan,
    private val commandScheduler: CommandScheduler,
    private val driver: GamepadEx,
    private val opMode: TurtlesOpMode
) {

    var currentMacro: Macro? = null
    var intakeDone = false

    fun invoke(macro: Macro) {
        when (macro) {
            Macro.Init -> {
                commandScheduler.schedule(initCommand(robot))
            }

            Macro.Intake -> {
                if (!intakeDone) {
                    invoke(Macro.Init)
                    commandScheduler.schedule(
                        telescopeAdjustCommand(driver, robot, opMode.telescopeChangeAmount)
                    )
                    intakeDone = true
                } else {
                    commandScheduler.cancelAll() // Cancel all commands related to intake
                    intakeDone = false
                }
            }

            Macro.Travel -> {
                commandScheduler.schedule(travelCommand(robot))
            }
        }
        currentMacro = macro
    }
}

fun initCommand(robot: Leviathan) = InstantCommand({
    robot.endEffector.apply {
        claw.set(ClawState.OPEN)
        wrist.set(WristState.HORIZONTAL)
        pivot.set(PivotState.DOWN)
        linear.set(LinearState.UP)
    }
}, robot.endEffector)


fun telescopeAdjustCommand(
     gamepad: GamepadEx,
    robot: Leviathan,
  scale: Double
) = InstantCommand( {
        val vector =
            gamepad.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) - gamepad.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER)
        robot.telescope.adjust(vector * scale)

}, robot.telescope)

fun travelCommand(robot: Leviathan) = InstantCommand({
    robot.elbow.set(ElbowState.UP)
}, robot.elbow)
