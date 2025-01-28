package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.subsystem.Telescope
import org.firstinspires.ftc.teamcode.util.DelayedCmd
import org.firstinspires.ftc.teamcode.util.TelescopeState

val telescope = Leviathan.instance.telescope

fun setArmPreset(preset: TelescopeState) = cmd {
    onInitialize {
        telescope.set(preset)
    }
    isFinished {
        telescope.isFinished
    }
}

fun adjustArm(adjustment: Double) = DelayedCmd({
    telescope.adjust(adjustment)
}, 200)