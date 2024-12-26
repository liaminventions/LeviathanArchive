package org.firstinspires.ftc.teamcode.opmodes

import org.firstinspires.ftc.teamcode.Leviathan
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
    val robot: Leviathan
) {

    lateinit var currentMacro: Macro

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
        invoke(Macro.Init)
        robot.telescope.set(TelescopeState.INTAKE)
    }

    fun invoke(macro : Macro) {
        when (macro) {
            Macro.Init -> { init() }
            Macro.Intake -> { intake() }
            else -> {}
        }
    }
}