package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.states.ElbowState

val elbow = Leviathan.instance.elbow

fun setElbow(preset: ElbowState) = cmd {
    onInitialize {
        elbow.set(preset)
    }
    isFinished {
        elbow.isFinished
    }
}