package org.firstinspires.ftc.teamcode.subsystems

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.cmd.smec.openClaw
import org.firstinspires.ftc.teamcode.cmd.smec.setPivot
import org.firstinspires.ftc.teamcode.cmd.smec.setRail
import org.firstinspires.ftc.teamcode.cmd.smec.setWrist
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning
import org.firstinspires.ftc.teamcode.util.EndEffectorState.*
import org.firstinspires.ftc.teamcode.util.ServoUtils.Companion.hasServoFinished

class EndEffector(
    val pivotServo: Servo,
    val linearServo: Servo,
    val wristServo: Servo,
    val clawServo: Servo,
    val telemetry: Telemetry
): SubsystemBase() {
    val config = EndEffectorTuning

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
                PivotState.UP -> config.pivotServoUpPosition
                PivotState.DOWN -> config.pivotServoDownPosition
                PivotState.MID -> config.pivotServoMidPosition
            })
            this.state=state
        }

        fun up() = cmd { set(PivotState.UP) }
        fun down() = cmd { set(PivotState.DOWN) }
        fun mid() = cmd { set(PivotState.MID) }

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
                config.defaultServoMovementTime,
                startTime
        )
    }

    inner class Rail() {
        var startTime: Long = 0L
        var previousPosition: Double = linearServo.position
        var state: RailState? = null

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
        fun set(state: RailState) {
            set(when (state) {
                RailState.UP -> config.railServoUpPosition
                RailState.DOWN -> config.railServoDownPosition
            })
        }

        fun up() = cmd { set(RailState.UP) }
        fun down() = cmd { set(RailState.DOWN) }

        /**
         * toggle between up and down linear rail positions
         */
        fun toggle() {
            val target = if (linearServo.position == config.railServoUpPosition) RailState.DOWN else RailState.UP
            return set(target)
        }

        /**
         * check if the servo has finished moving
         */
        fun isFinished(): Boolean =
            hasServoFinished(
                previousPosition,
                linearServo.position,
                config.defaultServoMovementTime,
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
                WristState.VERTICAL -> config.wristServoVerticalPosition
                WristState.HORIZONTAL -> config.wristServoHorizontalPosition
            })
            this.state=state
        }

        fun horizontal() = cmd {(WristState.HORIZONTAL)}
        fun vertical() = cmd {(WristState.VERTICAL)}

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
            val target = if (wristServo.position == config.wristServoVerticalPosition) WristState.HORIZONTAL else WristState.VERTICAL
            return set(target)
        }

        /**
         * check if the servo has finished moving
         */
        fun isFinished(): Boolean =
            hasServoFinished(
                previousPosition,
                wristServo.position,
                config.defaultServoMovementTime,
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
                ClawState.CLOSED -> config.clawServoClosedPosition
                ClawState.OPEN -> config.clawServoOpenPosition
            })
            this.state=state
        }

        fun open() = cmd {(ClawState.OPEN)}
        fun close() = cmd {(ClawState.CLOSED)}


        /**
         * toggle claw position
         */
        fun toggle() {
            val target = if (clawServo.position == config.clawServoClosedPosition) ClawState.OPEN else ClawState.CLOSED
            return set(target)
        }

        /**
         * check if the servo has finished moving
         */
        fun isFinished(): Boolean =
            hasServoFinished(
                previousPosition,
                clawServo.position,
                config.defaultServoMovementTime,
                startTime
            )
    }

    var pivot: Pivot = Pivot()
    var rail: Rail = Rail()
    var wrist: Wrist = Wrist()
    var claw: Claw = Claw()

    /**
     * get the end effector ready to pick up samples from the ground
     *
     * is run on init
     */
    fun ready() = cmd {
        SequentialCommandGroup(
            setPivot(PivotState.DOWN),
            setRail(RailState.UP),
            setWrist(WristState.HORIZONTAL),
            openClaw()
        )
    }

    init { ready() }

    override fun periodic() {
        telemetry.addData("pivot", pivot.state)
        telemetry.addData("linear", rail.state)
        telemetry.addData("wrist", wrist.state)
        telemetry.addData("claw", claw.state)
    }
}