package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.util.DelayedCmd
import org.firstinspires.ftc.teamcode.util.EndEffectorState

fun openClaw() = DelayedCmd({
    Leviathan.instance.endEffector.claw.set(EndEffectorState.ClawState.OPEN)
}, 150)

fun closeClaw() = DelayedCmd({
    Leviathan.instance.endEffector.claw.set(EndEffectorState.ClawState.CLOSED)
}, 150)