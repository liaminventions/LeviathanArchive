package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning.*
import org.firstinspires.ftc.teamcode.util.EndEffectorState.*

class EndEffector(
    val pivotServo: Servo,
    val linearServo: Servo,
    val wristServo: Servo,
    val clawServo: Servo
): SubsystemBase() {
    // TODO: implement toggle
    class Pivot(
        val endEffector: EndEffector
    ) {
        var adjustablePos = 0.0
        fun set(state: PivotState) {
            when (state) {
                PivotState.UP -> endEffector.pivotServo.position = DefaultPivotServoUpPosition
                PivotState.DOWN -> endEffector.pivotServo.position = DefaultPivotServoDownPosition
                PivotState.MID -> endEffector.pivotServo.position = DefaultPivotServoMidPosition
            }
            adjustablePos = endEffector.pivotServo.position
        }
        fun set(position: Double) {
            endEffector.pivotServo.position=position
        }
        fun adjust(change: Double) {
            adjustablePos+=change
            endEffector.pivotServo.position=adjustablePos
        }
    }
    class Linear(
        val endEffector: EndEffector
    ) {
        fun set(state: LinearState) {
            when (state) {
                LinearState.UP -> endEffector.linearServo.position = DefaultLinearServoUpPosition
                LinearState.DOWN -> endEffector.linearServo.position = DefaultLinearServoDownPosition
            }
        }
        fun set(position: Double) {
            endEffector.linearServo.position=position
        }
        fun toggle() {
            val target = if (endEffector.linearServo.position == DefaultLinearServoUpPosition) LinearState.DOWN else LinearState.UP
            return set(target)
        }
    }
    class Wrist(
        val endEffector: EndEffector
    ) {
        var adjustablePos = 0.0
        fun set(state: WristState) {
            when (state) {
                WristState.VERTICAL -> endEffector.wristServo.position = DefaultWristServoVerticalPosition
                WristState.HORIZONTAL-> endEffector.wristServo.position = DefaultWristServoHorizontalPosition
            }
        }
        fun set(position: Double) {
            endEffector.wristServo.position=position
        }
        fun adjust(change: Double) {
            adjustablePos+=change
            endEffector.wristServo.position=adjustablePos
        }
        fun toggle() {
            val target = if (endEffector.wristServo.position == DefaultWristServoVerticalPosition) WristState.HORIZONTAL else WristState.VERTICAL
            return set(target)
        }
    }
    class Claw(
        val endEffector: EndEffector
    ) {
        fun set(state: ClawState) {
            when (state) {
                ClawState.CLOSED -> endEffector.clawServo.position = DefaultClawServoClosedPosition
                ClawState.OPEN -> endEffector.clawServo.position = DefaultClawServoOpenPosition
            }
        }
        fun toggle() {
            val target = if (endEffector.clawServo.position == DefaultClawServoClosedPosition) ClawState.OPEN else ClawState.CLOSED
            return set(target)
        }
    }

    var pivot: Pivot = Pivot(this)
    var linear: Linear = Linear(this)
    var wrist: Wrist = Wrist(this)
    var claw: Claw = Claw(this)

}