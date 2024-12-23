package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.Servo

class EndEffector(
    val pivotServo: Servo,
    val linearServo: Servo,
    val wristServo: Servo,
    val clawServo: Servo
): SubsystemBase() {
    enum class State {
        MIN,
        MAX
    }
    class Pivot(
        val EndEffector: EndEffector
    ) {
    //  fun changeState(state: )
    }
    class Linear(
        val EndEffector: EndEffector
    ) {

    }
    class Wrist(
        val EndEffector: EndEffector
    ) {

    }
    class Claw(
        val EndEffector: EndEffector
    ) {

    }
    //class TestServo(
    //    val endEffector: EndEffector,
    //    val sv: Servo
    //) {
    //    fun changeState(state: State) {
    //        when (state) {
    //            State.MIN -> sv.position=
    //        }
    //    }
    //}

    lateinit var pivot: Pivot
    lateinit var linear: Linear
    lateinit var wrist: Wrist
    lateinit var claw: Claw

    init {
        pivot = Pivot(this)
        linear = Linear(this)
        wrist = Wrist(this)
        claw = Claw(this)
    }
}