package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.util.DelayedCmd
import org.firstinspires.ftc.teamcode.states.TelescopeState

val telescope = Leviathan.instance.telescope

fun setTelescope(position: Double) = telescope.setCmd(position)
fun setTelescope(preset: TelescopeState) = telescope.setCmd(preset)

fun adjustArm(adjustment: Double) = cmd {
    onInitialize {
        telescope.adjust(adjustment)
    }
    isFinished {
        telescope.isFinished
    }
}