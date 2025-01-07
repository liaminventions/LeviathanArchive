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
        var previousPosition: Double = pivotServo.position
        fun set(state: PivotState) {
            previousPosition = pivotServo.position
            pivotServo.position = when (state) {
                PivotState.UP -> DefaultPivotServoUpPosition
                PivotState.DOWN -> DefaultPivotServoDownPosition
                PivotState.MID -> DefaultPivotServoMidPosition
            }
            adjustablePos = pivotServo.position
        }
        fun set(position: Double) {
            previousPosition = pivotServo.position
            pivotServo.position=position
        }
        fun adjust(change: Double) {
            adjustablePos+=change
            pivotServo.position=adjustablePos
        }
    /*
        fun wait(
            movementTimePerUnit: Double = DefaultServoMovementTime,
            tolerance: Double = 0.01,
            position: Double = pivotServo.position
        ) {
            waitForServo(previousPosition, position, movementTimePerUnit, tolerance)
        }*/
    }

    inner class Linear() {
        var previousPosition: Double = linearServo.position
        fun set(state: LinearState) {
            previousPosition = linearServo.position
            linearServo.position = when (state) {
                LinearState.UP -> DefaultLinearServoUpPosition
                LinearState.DOWN -> DefaultLinearServoDownPosition
            }
        }
        fun set(position: Double) {
            previousPosition = linearServo.position
            linearServo.position=position
        }
        fun toggle() {
            val target = if (linearServo.position == DefaultLinearServoUpPosition) LinearState.DOWN else LinearState.UP
            return set(target)
        }
        /*
        fun wait(
            movementTimePerUnit: Double = DefaultServoMovementTime,
            tolerance: Double = 0.01
        ) {
            waitForServo(previousPosition, pivotServo.position, movementTimePerUnit, tolerance)
        }*/
    }

    inner class Wrist() {
        var adjustablePos = 0.0
        var previousPosition: Double = wristServo.position
        fun set(state: WristState) {
            previousPosition = wristServo.position
            wristServo.position = when (state) {
                WristState.VERTICAL -> DefaultWristServoVerticalPosition
                WristState.HORIZONTAL -> DefaultWristServoHorizontalPosition
            }
        }
        fun set(position: Double) {
            previousPosition = wristServo.position
            wristServo.position=position
        }
        fun adjust(change: Double) {
            previousPosition = wristServo.position
            adjustablePos+=change
            wristServo.position=adjustablePos
        }
        fun toggle() {
            val target = if (wristServo.position == DefaultWristServoVerticalPosition) WristState.HORIZONTAL else WristState.VERTICAL
            return set(target)
        }
        /*
        fun wait(
            movementTimePerUnit: Double = DefaultServoMovementTime,
            tolerance: Double = 0.01,
            position: Double = wristServo.position
        ) {
            waitForServo(previousPosition, position, movementTimePerUnit, tolerance)
        }*/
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
        /*
        fun wait(
            movementTimePerUnit: Double = DefaultServoMovementTime,
            tolerance: Double = 0.01,
            position: Double = clawServo.position
        ) {
            waitForServo(previousPosition, position, movementTimePerUnit, tolerance)
        }
        */
    }

    // This function is commented because it blocks on the main thread, so a compile error should trigger if it is invoked
    /*fun waitForServo(currentPosition: Double, targetPosition: Double, movementTimePerUnit: Double, tolerance: Double) {
        val startTime = System.currentTimeMillis()
        val distance = Math.abs(targetPosition - currentPosition)
        val estimatedTime = (distance * movementTimePerUnit).toLong()
        clawServo.position = targetPosition
        while (System.currentTimeMillis() - startTime < estimatedTime) {
            if (Math.abs(clawServo.position - targetPosition) <= tolerance) {
                break
            }
        }
    }*/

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

    init {
        ready()
    }

}