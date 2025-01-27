package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.subsystem.EndEffector
import org.firstinspires.ftc.teamcode.util.DelayedCmd
import org.firstinspires.ftc.teamcode.util.EndEffectorState

fun setRail(rail: EndEffector.Linear, position: Double) = DelayedCmd({
    rail.set(position)
}, 120)

fun setRail(rail: EndEffector.Linear, linearState: EndEffectorState.LinearState) = DelayedCmd({
    rail.set(linearState)
}, 120)