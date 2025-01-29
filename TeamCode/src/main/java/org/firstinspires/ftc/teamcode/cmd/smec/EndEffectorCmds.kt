package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.util.DelayedCmd
import org.firstinspires.ftc.teamcode.states.EndEffectorState
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning

val ee = Leviathan.instance.endEffector
val config = EndEffectorTuning

fun openClaw() = DelayedCmd({
    ee.claw.set(EndEffectorState.ClawState.OPEN)
}, config.clawToggleTime)

fun closeClaw() = DelayedCmd({
    ee.claw.set(EndEffectorState.ClawState.CLOSED)
}, config.clawToggleTime)

fun setRail(position: Double) = DelayedCmd({
    ee.rail.set(position)
}, config.railToggleTime)

fun setRail(linearState: EndEffectorState.RailState) = DelayedCmd({
    ee.rail.set(linearState)
}, config.railToggleTime)

fun setWrist(state: EndEffectorState.WristState) = DelayedCmd({
    ee.wrist.set(state)
}, config.wristToggleTime)

fun setPivot(position: Double) = DelayedCmd({
    ee.pivot.set(position)
}, 120)

fun setPivot(state: EndEffectorState.PivotState) = DelayedCmd({
    ee.pivot.set(state)
}, config.pivotToggleTime)