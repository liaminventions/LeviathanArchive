package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.ParallelRaceGroup
import com.arcrobotics.ftclib.command.RepeatCommand
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.cmd.smec.closeClaw
import org.firstinspires.ftc.teamcode.cmd.smec.openClaw
import org.firstinspires.ftc.teamcode.cmd.smec.pivotDown
import org.firstinspires.ftc.teamcode.cmd.smec.pivotMid
import org.firstinspires.ftc.teamcode.cmd.smec.pivotUp
import org.firstinspires.ftc.teamcode.cmd.smec.railDown
import org.firstinspires.ftc.teamcode.cmd.smec.railUp
import org.firstinspires.ftc.teamcode.cmd.smec.setTelescope
import org.firstinspires.ftc.teamcode.cmd.smec.setElbow
import org.firstinspires.ftc.teamcode.cmd.smec.setPivot
import org.firstinspires.ftc.teamcode.cmd.smec.setWrist
import org.firstinspires.ftc.teamcode.cmd.smec.wristHorizontal
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.EndEffectorState.*
import org.firstinspires.ftc.teamcode.states.TelescopeState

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

    fun initCommand() = robot.endEffector.ready()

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
        robot.endEffector.pivot.set(PivotState.UP)
        robot.endEffector.rail.set(RailState.UP)
        robot.elbow.set(ElbowState.DOWN)
    //    robot.telescope.set(TelescopeState.INTAKE)
    //    robot.telescope.wait()
        //robot.telescope.wait(target = TelescopeIntakePosition)
        robot.endEffector.pivot.set(PivotState.DOWN)
    },robot.endEffector,robot.elbow //,robot.telescope)
    )

    fun grabCommand() = InstantCommand({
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

    fun gotoHighBasketCommand() = ParallelCommandGroup(
            closeClaw(),
            pivotMid(),
            railDown(),
            wristHorizontal(),
            setElbow(ElbowState.UP),
            setTelescope(TelescopeState.HIGH)
    )

    fun getDownFromBasketCommand() = SequentialCommandGroup(
        setPivot(PivotState.DOWN),
        openClaw(),
        ParallelCommandGroup(
            pivotUp(),
            setElbow(ElbowState.MID), // todo: test if this is needed
            setTelescope(TelescopeState.IN),
        ),
        ParallelCommandGroup(
            pivotUp(),
            setElbow(ElbowState.DOWN)
        ),
        pivotDown()
    )

    fun intake() = SequentialCommandGroup(
        setTelescope(TelescopeState.IN),
        ParallelCommandGroup(
            setElbow(ElbowState.DOWN),
            openClaw(),
            wristHorizontal(),
            pivotDown(),
            railUp()
        )
    )

    fun getBackFromSub() = SequentialCommandGroup(
        railDown(),
        closeClaw(),
        ParallelRaceGroup(
            pivotUp(),
            railUp(),
            setTelescope(TelescopeState.IN)
        )
    )
}