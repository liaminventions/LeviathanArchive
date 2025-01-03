package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.CommandBase
import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.teamcode.subsystem.MecanumDrive
import org.firstinspires.ftc.teamcode.subsystem.Telescope
import org.firstinspires.ftc.teamcode.util.ElbowState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.ClawState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.LinearState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.PivotState
import org.firstinspires.ftc.teamcode.util.EndEffectorState.WristState
import org.firstinspires.ftc.teamcode.util.TelescopeState

enum class Macro{
    Intake,
    Travel,
    LowBasket,
    HighBasket,
    HighChamber,
    LowChamber,
    Init
}

class Macros(
    val robot: Leviathan,
    val commandScheduler: CommandScheduler,
    val driver: GamepadEx,
    val opMode: TurtlesOpMode
) {

    lateinit var currentMacro: Macro
    var intakeDone = false

    fun init() {
        robot.endEffector.ready()
        invoke(Macro.Travel)
    }

    fun intake() {
        if(!intakeDone) {
            robot.endEffector.ready()
            robot.endEffector.linear.set(LinearState.UP)
            robot.elbow.changeState(ElbowState.DOWN)
            robot.telescope.set(TelescopeState.INTAKE)
            //commandScheduler.schedule(TelescopeAdjustCommand(driver, robot, opMode.telescopeChangeAmount))
            intakeDone = true
        } else if (intakeDone) {
            //commandScheduler.unschedule(TelescopeAdjustCommand) ??
            // TODO: telescope adjust only in intake and place modes
            robot.endEffector.claw.set(ClawState.CLOSED)
            robot.endEffector.claw.wait()
            robot.telescope.set(TelescopeState.IN)
            intakeDone = false
            invoke(Macro.Travel)
        }
    }

    fun travel() {
        robot.elbow.changeState(ElbowState.DOWN)
    }

    fun invoke(macro : Macro) {
        currentMacro = macro
        robot.rootTelemetry.addData("current macro:", currentMacro)
        when (macro) {
            Macro.Init -> { init() }
            Macro.Intake -> { intake() }
            Macro.Travel -> { travel() }
            else -> {}
        }
    }
}

//class TelescopeAdjustCommand(val gamepad: GamepadEx, val robot: Leviathan, val scale: Double): CommandBase() {
//    override fun execute() {
//        val vector = gamepad.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER)-gamepad.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER)
//        robot.telescope.adjust(vector*scale)
//    }
//}