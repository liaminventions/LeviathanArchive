package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.states.ElbowState

val elbow = Leviathan.instance.elbow

fun setElbow(position: Double) = elbow.setCmd(position)
fun setElbow(preset: ElbowState) = elbow.setCmd(preset)