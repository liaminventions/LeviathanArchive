package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning.*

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
        val endEffector: EndEffector
    ) {
        fun changeState(state: State) {
            when (state) {
                State.MIN -> endEffector.pivotServo.position = PivotServoStartLimit
                State.MAX -> endEffector.pivotServo.position = PivotServoEndLimit
            }
        }
    }
    class Linear(
        val endEffector: EndEffector
    ) {
        fun changeState(state: State) {
            when (state) {
                State.MIN -> endEffector.linearServo.position = LinearServoStartLimit
                State.MAX -> endEffector.linearServo.position = LinearServoEndLimit
            }
        }
    }
    class Wrist(
        val endEffector: EndEffector
    ) {
        fun changeState(state: State) {
            when (state) {
                State.MIN -> endEffector.wristServo.position = WristServoStartLimit
                State.MAX -> endEffector.wristServo.position = WristServoEndLimit
            }
        }
    }
    class Claw(
        val endEffector: EndEffector
    ) {
        fun changeState(state: State) {
            when (state) {
                State.MIN -> endEffector.clawServo.position = ClawServoStartLimit
                State.MAX -> endEffector.clawServo.position = ClawServoEndLimit
            }
        }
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

    var pivot: Pivot = Pivot(this)
    var linear: Linear = Linear(this)
    var wrist: Wrist = Wrist(this)
    var claw: Claw = Claw(this)
}