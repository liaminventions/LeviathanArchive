package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.subsystem.EndEffector
import org.firstinspires.ftc.teamcode.util.DelayedCmd
import org.firstinspires.ftc.teamcode.util.EndEffectorState

fun openClaw() = DelayedCmd({
    Leviathan.instance.endEffector.claw.set(EndEffectorState.ClawState.OPEN)
}, 150)

fun closeClaw() = DelayedCmd({
    Leviathan.instance.endEffector.claw.set(EndEffectorState.ClawState.CLOSED)
}, 150)

fun setRail(rail: EndEffector.Linear, position: Double) = DelayedCmd({
    rail.set(position)
}, 120)

fun setRail(rail: EndEffector.Linear, linearState: EndEffectorState.LinearState) = DelayedCmd({
    rail.set(linearState)
}, 120)

fun setWrist(wrist: EndEffector.Wrist, state: EndEffectorState.WristState) = DelayedCmd({
    wrist.set(state)
}, 120)

fun setPivot(pivot: EndEffector.Pivot, position: Double) = DelayedCmd({
    pivot.set(position)
}, 120)

fun setPivot(pivot: EndEffector.Pivot, state: EndEffectorState.PivotState) = DelayedCmd({
    pivot.set(state)
}, 150)