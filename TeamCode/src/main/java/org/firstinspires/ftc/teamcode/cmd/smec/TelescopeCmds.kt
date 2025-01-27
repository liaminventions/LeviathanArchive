package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.subsystem.Telescope
import org.firstinspires.ftc.teamcode.util.DelayedCmd
import org.firstinspires.ftc.teamcode.util.TelescopeState

fun setArmPreset(telescope: Telescope, preset: TelescopeState) = cmd {
    onInitialize {
        telescope.set(preset)
    }
    isFinished {
        telescope.isFinished
    }
}

fun adjustArm(telescope: Telescope, adjustment: Double) = DelayedCmd({
    telescope.adjust(adjustment)
}, 200)