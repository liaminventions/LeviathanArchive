package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.subsystem.Elbow
import org.firstinspires.ftc.teamcode.util.ElbowState

fun setElbow(elbow: Elbow, preset: ElbowState) = cmd {
    onInitialize {
        elbow.set(preset)
    }
    isFinished {
        elbow.isFinished
    }
}