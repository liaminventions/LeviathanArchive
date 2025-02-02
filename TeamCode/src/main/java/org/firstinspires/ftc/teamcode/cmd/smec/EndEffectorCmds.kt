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

fun railUp() = setRail(EndEffectorState.RailState.UP)
fun railDown() = setRail(EndEffectorState.RailState.DOWN)
fun wristHorizontal() = setWrist(EndEffectorState.WristState.HORIZONTAL)
fun wristVertical() = setWrist(EndEffectorState.WristState.VERTICAL)
fun pivotDown() = setPivot(EndEffectorState.PivotState.DOWN)
fun pivotMid() = setPivot(EndEffectorState.PivotState.MID)
fun pivotUp() = setPivot(EndEffectorState.PivotState.UP)