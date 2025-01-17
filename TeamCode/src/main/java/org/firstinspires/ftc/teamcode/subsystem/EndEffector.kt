package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning.*
import org.firstinspires.ftc.teamcode.util.EndEffectorState.*
import kotlin.math.abs

class EndEffector(
    val pivotServo: Servo,
    val linearServo: Servo,
    val wristServo: Servo,
    val clawServo: Servo,
    val telemetry: Telemetry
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
        var startTime: Long = 0L
        var previousPosition: Double = pivotServo.position
        var state: PivotState? = null

        /**
         * set position
         * @param position target angle
         */
        fun set(position: Double) {
            previousPosition = pivotServo.position
            startTime = System.currentTimeMillis()
            pivotServo.position=position
        }
        /**
         * set position
         * @param state the desired state
         */
        fun set(state: PivotState) {
            set(when (state) {
                PivotState.UP -> DefaultPivotServoUpPosition
                PivotState.DOWN -> DefaultPivotServoDownPosition
                PivotState.MID -> DefaultPivotServoMidPosition
            })
            this.state=state
        }

        /**
         * manually adjust servo position
         *
         * @param change amount to change current position by
         */
        fun adjust(change: Double) {
            val pos=pivotServo.position+change
            set(pos)
        }

        /**
         * check if the servo has finished moving
         */
        fun isFinished(): Boolean =
            hasServoFinished(
                previousPosition,
                pivotServo.position,
                DefaultServoMovementTime,
                startTime
        )
    }

    inner class Linear() {
        var startTime: Long = 0L
        var previousPosition: Double = linearServo.position
        var state: LinearState? = null

        /**
         * set position
         * @param position target angle
         */
        fun set(position: Double) {
            startTime = System.currentTimeMillis()
            previousPosition = linearServo.position
            linearServo.position=position
        }
        /**
         * set position
         * @param state the desired state
         */
        fun set(state: LinearState) {
            set(when (state) {
                LinearState.UP -> DefaultLinearServoUpPosition
                LinearState.DOWN -> DefaultLinearServoDownPosition
            })
        }

        /**
         * toggle between up and down linear rail positions
         */
        fun toggle() {
            val target = if (linearServo.position == DefaultLinearServoUpPosition) LinearState.DOWN else LinearState.UP
            return set(target)
        }

        /**
         * check if the servo has finished moving
         */
        fun isFinished(): Boolean =
            hasServoFinished(
                previousPosition,
                linearServo.position,
                DefaultServoMovementTime,
                startTime
            )
    }

    inner class Wrist() {
        var startTime: Long = 0L
        var previousPosition: Double = wristServo.position
        var state: WristState? = null

        /**
         * set position
         * @param position target angle
         */
        fun set(position: Double) {
            previousPosition = wristServo.position
            startTime = System.currentTimeMillis()
            wristServo.position=position
        }
        /**
         * set position
         * @param state the desired state
         */
        fun set(state: WristState) {
            set(when (state) {
                WristState.VERTICAL -> DefaultWristServoVerticalPosition
                WristState.HORIZONTAL -> DefaultWristServoHorizontalPosition
            })
            this.state=state
        }

        /**
         * manually adjust servo position
         *
         * @param change amount to change current position by
         */
        fun adjust(change: Double) {
            val pos = wristServo.position+change
            set(pos)
        }

        /**
         * toggle wrist between horizontal and vertical
         */
        fun toggle() {
            val target = if (wristServo.position == DefaultWristServoVerticalPosition) WristState.HORIZONTAL else WristState.VERTICAL
            return set(target)
        }

        /**
         * check if the servo has finished moving
         */
        fun isFinished(): Boolean =
            hasServoFinished(
                previousPosition,
                wristServo.position,
                DefaultServoMovementTime,
                startTime
            )
    }

    inner class Claw() {
        var startTime: Long = 0L
        var previousPosition: Double = clawServo.position
        var state: ClawState? = null

        /**
         * set position
         * @param position target angle
         */
        fun set(position: Double) {
            startTime = System.currentTimeMillis()
            previousPosition = clawServo.position
            clawServo.position = position
        }
        /**
         * set position
         * @param state the desired state
         */
        fun set(state: ClawState) {
            set(when (state) {
                ClawState.CLOSED -> DefaultClawServoClosedPosition
                ClawState.OPEN -> DefaultClawServoOpenPosition
            })
            this.state=state
        }

        /**
         * toggle claw position
         */
        fun toggle() {
            val target = if (clawServo.position == DefaultClawServoClosedPosition) ClawState.OPEN else ClawState.CLOSED
            return set(target)
        }

        /**
         * check if the servo has finished moving
         */
        fun isFinished(): Boolean =
            hasServoFinished(
                previousPosition,
                clawServo.position,
                DefaultServoMovementTime,
                startTime
            )
    }

    /**
     * checks if a servo has finished moving
     *
     * @param startPosition the start position in degrees
     * @param targetPosition the target position in degrees (mostly you can just set this to YOURSERVO.position)
     * @param movementTimePerUnit the servo's speed in ms/deg
     * @param startTime the system time when the servo started moving
     */

    fun hasServoFinished(
        startPosition: Double,
        targetPosition: Double,
        movementTimePerUnit: Double,
        startTime: Long
    ): Boolean {
        val distance = abs(targetPosition - startPosition)
        val estimatedTime = (distance * movementTimePerUnit)
        val elapsedTime = System.currentTimeMillis() - startTime
        return elapsedTime >= estimatedTime
    }

    var pivot: Pivot = Pivot()
    var linear: Linear = Linear()
    var wrist: Wrist = Wrist()
    var claw: Claw = Claw()

    /**
     * get the end effector ready to pick up samples from the ground
     *
     * is run on init
     */
    fun ready() {
        pivot.set(PivotState.DOWN)
        linear.set(LinearState.UP)
        wrist.set(WristState.HORIZONTAL)
        claw.set(ClawState.OPEN)
    }

    init { ready() }

    override fun periodic() {
        telemetry.addData("pivot", pivot.state)
        telemetry.addData("linear", linear.state)
        telemetry.addData("wrist", wrist.state)
        telemetry.addData("claw", claw.state)
    }
}