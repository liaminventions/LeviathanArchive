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

    fun init(){
        robot.endEffector.apply {
            claw.set(ClawState.OPEN)
            wrist.set(WristState.HORIZONTAL)
            pivot.set(PivotState.DOWN)
            linear.set(LinearState.UP)
        }
        //robot.telescope.set(TelescopeState.IN)
    }

    fun intake() {
        if(!intakeDone) {
            invoke(Macro.Init)
            robot.telescope.set(TelescopeState.INTAKE)
            commandScheduler.schedule(TelescopeAdjustCommand(driver, robot, opMode.telescopeChangeAmount))
            intakeDone = true
        } else if (intakeDone) {
            //commandScheduler.unschedule(TelesdcopeAdjustCommand) ??
            intakeDone = false
        }
    }

    fun invoke(macro : Macro) {
        when (macro) {
            Macro.Init -> { init() }
            Macro.Intake -> { intake() }
            else -> {}
        }
    }
}

class TelescopeAdjustCommand(val gamepad: GamepadEx, val robot: Leviathan, val scale: Double): CommandBase() {
    override fun execute() {
        val vector = gamepad.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER)-gamepad.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER)
        robot.telescope.adjust(vector*scale)
    }
}