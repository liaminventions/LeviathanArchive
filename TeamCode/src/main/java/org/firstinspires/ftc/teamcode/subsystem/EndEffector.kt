package org.firstinspires.ftc.teamcode.subsystem

import com.acmerobotics.dashboard.config.Config
import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.ftccommon.internal.manualcontrol.responses.MotorTargetPosition
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning.*
import org.firstinspires.ftc.teamcode.util.EndEffectorState.*
import kotlin.properties.Delegates

class EndEffector(
    val pivotServo: Servo,
    val linearServo: Servo,
    val wristServo: Servo,
    val clawServo: Servo
): SubsystemBase() {
//    sealed interface Goal {
//        val pos: Double
//        @Config
//        class Claw {
//            object OPEN : Goal { override val pos = 0.7 }
//            object CLOSED : Goal { override val pos = 0.0 }
//        }
//        @Config
//        class Linear {
//            object UP : Goal { override val pos = 0.0 }
//            object DOWN : Goal { override val pos = 0.5 }
//        }
//        @Config
//        class Wrist {
//            object HORIZONTAL : Goal { override val pos = 0.5 }
//            object VERTICAL : Goal { override val pos = 0.0 }
//        }
//        @Config
//        class Pivot {
//            object DOWN : Goal { override val pos = 1.0 }
//            object MID : Goal { override val pos = 0.5 }
//            object UP : Goal { override val pos = 0.1 }
//        }
//    }
    inner class Pivot() {
        var adjustablePos = 0.0
        fun set(state: PivotState) {
            when (state) {
                PivotState.UP -> pivotServo.position = DefaultPivotServoUpPosition
                PivotState.DOWN -> pivotServo.position = DefaultPivotServoDownPosition
                PivotState.MID -> pivotServo.position = DefaultPivotServoMidPosition
            }
            adjustablePos = pivotServo.position
        }
        fun set(position: Double) {
            pivotServo.position=position
        }
        fun adjust(change: Double) {
            adjustablePos+=change
            pivotServo.position=adjustablePos
        }
    }

    inner class Linear() {
        fun set(state: LinearState) {
            when (state) {
                LinearState.UP -> linearServo.position = DefaultLinearServoUpPosition
                LinearState.DOWN -> linearServo.position = DefaultLinearServoDownPosition
            }
        }
        fun set(position: Double) {
            linearServo.position=position
        }
        fun toggle() {
            val target = if (linearServo.position == DefaultLinearServoUpPosition) LinearState.DOWN else LinearState.UP
            return set(target)
        }
    }

    inner class Wrist() {
        var adjustablePos = 0.0
        fun set(state: WristState) {
            when (state) {
                WristState.VERTICAL -> wristServo.position = DefaultWristServoVerticalPosition
                WristState.HORIZONTAL-> wristServo.position = DefaultWristServoHorizontalPosition
            }
        }
        fun set(position: Double) {
            wristServo.position=position
        }
        fun adjust(change: Double) {
            adjustablePos+=change
            wristServo.position=adjustablePos
        }
        fun toggle() {
            val target = if (wristServo.position == DefaultWristServoVerticalPosition) WristState.HORIZONTAL else WristState.VERTICAL
            return set(target)
        }
    }

    inner class Claw() {
        var previousPosition: Double = clawServo.position
        fun set(state: ClawState) {
            previousPosition = clawServo.position
            clawServo.position = when (state) {
                ClawState.CLOSED -> DefaultClawServoClosedPosition
                ClawState.OPEN -> DefaultClawServoOpenPosition
            }
        }
        fun toggle() {
            val target = if (clawServo.position == DefaultClawServoClosedPosition) ClawState.OPEN else ClawState.CLOSED
            return set(target)
        }
        fun wait(
            movementTimePerUnit: Long = 360, // approx. time for axon mini to move 60 deg in [ms]
            tolerance: Double = 0.01
        ) {
            waitForServo(previousPosition,clawServo.position, movementTimePerUnit, tolerance)
        }
    }
    fun waitForServo(currentPosition: Double,targetPosition: Double,movementTimePerUnit: Long,tolerance: Double) {
        val distance = Math.abs(targetPosition - currentPosition)
        val estimatedTime = (distance * movementTimePerUnit).toLong()
        clawServo.position = targetPosition
        val startTime = System.currentTimeMillis()
        while (System.currentTimeMillis() - startTime < estimatedTime) {
            if (Math.abs(clawServo.position - targetPosition) <= tolerance) {
                break
            }
        }
    }

    var pivot: Pivot = Pivot()
    var linear: Linear = Linear()
    var wrist: Wrist = Wrist()
    var claw: Claw = Claw()

    fun ready() {
        apply {
            claw.set(ClawState.OPEN)
            wrist.set(WristState.HORIZONTAL)
            pivot.set(PivotState.DOWN)
            linear.set(LinearState.UP)
        }
    }

}