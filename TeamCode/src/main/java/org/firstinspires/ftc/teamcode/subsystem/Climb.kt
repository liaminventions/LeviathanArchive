package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.teamcode.builder.cmd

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

    fun idle() = cmd { state = State.IDLE }
    fun lifting() = cmd { state = State.LIFTING }
    fun retracting() = cmd { state = State.RETRACTING }

    init {
        setDefaultCommand(InstantCommand({ state = State.IDLE }, this).perpetually())
    }
}