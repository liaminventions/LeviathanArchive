package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.subsystem.EndEffector
import org.firstinspires.ftc.teamcode.util.DelayedCmd
import org.firstinspires.ftc.teamcode.util.EndEffectorState

val ee = Leviathan.instance.endEffector

fun openClaw() = DelayedCmd({
    ee.claw.set(EndEffectorState.ClawState.OPEN)
}, 150)

fun closeClaw() = DelayedCmd({
    ee.claw.set(EndEffectorState.ClawState.CLOSED)
}, 150)

fun setRail(position: Double) = DelayedCmd({
    ee.rail.set(position)
}, 120)

fun setRail(linearState: EndEffectorState.RailState) = DelayedCmd({
    ee.rail.set(linearState)
}, 120)

fun setWrist(state: EndEffectorState.WristState) = DelayedCmd({
    ee.wrist.set(state)
}, 120)

fun setPivot(position: Double) = DelayedCmd({
    ee.pivot.set(position)
}, 120)

fun setPivot(state: EndEffectorState.PivotState) = DelayedCmd({
    ee.pivot.set(state)
}, 150)