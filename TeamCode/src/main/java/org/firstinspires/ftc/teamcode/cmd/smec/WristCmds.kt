package org.firstinspires.ftc.teamcode.cmd.smec

import org.firstinspires.ftc.teamcode.subsystem.EndEffector
import org.firstinspires.ftc.teamcode.util.DelayedCmd
import org.firstinspires.ftc.teamcode.util.EndEffectorState

fun setWrist(wrist: EndEffector.Wrist, state: EndEffectorState.WristState) = DelayedCmd({
    wrist.set(state)
}, 120)

//fun decWrist() = DelayedCmd({
//    wrist.set
//}, 120)

// -0.01 d
// -0.1 p
// x^ ^

