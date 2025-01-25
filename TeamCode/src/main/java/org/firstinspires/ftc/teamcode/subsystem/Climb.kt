package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.Servo

class Climb(
    val leftServo: CRServo,
    val rightServo: CRServo
): SubsystemBase() {
    enum class State(val power: Double) {
        IDLE(0.0),
        LIFTING(1.0),
        RETRACTING(-1.0)
    }

    var state = State.IDLE

    override fun periodic() {
        leftServo.power = state.power
        rightServo.power = -state.power
    }

    init {
        setDefaultCommand(InstantCommand({ state = State.IDLE }, this).perpetually())
    }
}