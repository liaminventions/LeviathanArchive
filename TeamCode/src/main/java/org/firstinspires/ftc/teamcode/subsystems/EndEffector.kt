package org.firstinspires.ftc.teamcode.subsystems

import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning
import org.firstinspires.ftc.teamcode.states.EndEffectorState.*

class EndEffector(
    val pivotServo: Servo,
    val linearServo: Servo,
    val wristServo: Servo,
    val clawServo: Servo,
    val telemetry: Telemetry
): SubsystemBase() {
    val config = EndEffectorTuning

    // note: only use isFinished from here once it is tested
    // using the DriverControlledWithCommandsIsFinishedTest opmode
    // (a long name i know lol

    inner class Pivot {
        var startTime: Long = System.currentTimeMillis()
        var previousPosition: Double = pivotServo.position
        var state: PivotState? = null
        var previousState: PivotState? = state
        var isFinished = false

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
            previousState = this.state
            this.state=state
        }

        fun up() = cmd {
            onInitialize { set(PivotState.UP) }
            isFinished { isFinished }
        }
        fun down() = cmd {
            onInitialize{ set(PivotState.DOWN) }
            isFinished { isFinished }
        }
        fun mid() = cmd {
            onInitialize { set(PivotState.MID) }
            isFinished { isFinished }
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

        fun update() {
            // calculate servo movement time based on last state
            isFinished =
                System.currentTimeMillis()-startTime >=
                    if (state == PivotState.MID &&
                        (previousState == PivotState.UP ||
                                previousState == PivotState.DOWN))
                        config.pivotMidTime else config.pivotToggleTime
        }

    }

    inner class Rail {
        var startTime: Long = System.currentTimeMillis()
        var previousPosition: Double = linearServo.position
        var state: RailState? = null
        var isFinished = false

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

        fun up() = cmd {
            onInitialize { set(RailState.UP) }
            isFinished { isFinished }
        }
        fun down() = cmd {
            onInitialize { set(RailState.DOWN) }
            isFinished { isFinished }
        }

        /**
         * toggle between up and down linear rail positions
         */
        fun toggle() {
            val target = if (linearServo.position == config.railServoUpPosition) RailState.DOWN else RailState.UP
            return set(target)
        }

        fun update() {
            isFinished = System.currentTimeMillis()-startTime >= config.railToggleTime
        }
    }

    inner class Wrist {
        var startTime: Long = System.currentTimeMillis()
        var previousPosition: Double = wristServo.position
        var state: WristState? = null
        var isFinished = false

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

        fun horizontal() = cmd {
            onInitialize { set(WristState.HORIZONTAL) }
            isFinished { isFinished }
        }
        fun vertical() = cmd {
            onInitialize { set(WristState.VERTICAL) }
            isFinished { isFinished }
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
            val target = if (wristServo.position == config.wristServoVerticalPosition) WristState.HORIZONTAL else WristState.VERTICAL
            return set(target)
        }

        fun update() {
            isFinished = System.currentTimeMillis()-startTime >= config.wristToggleTime
        }
    }

    inner class Claw {
        var startTime: Long = System.currentTimeMillis()
        var previousPosition: Double = clawServo.position
        var state: ClawState? = null
        var isFinished = false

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

        fun open() = cmd {
            onInitialize { set(ClawState.OPEN) }
            isFinished { isFinished }
        }
        fun close() = cmd {
            onInitialize { set(ClawState.CLOSED) }
            isFinished { isFinished }
        }

        /**
         * toggle claw position
         */
        fun toggle() {
            val target = if (clawServo.position == config.clawServoClosedPosition) ClawState.OPEN else ClawState.CLOSED
            return set(target)
        }

        fun update() {
            isFinished = System.currentTimeMillis()-startTime >= config.clawToggleTime
        }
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
        ParallelCommandGroup(
            pivot.down(),
            rail.up(),
            wrist.horizontal(),
            claw.open()
        )
    }

    init { ready() }

    fun updateAll() {
        pivot.update()
        rail.update()
        wrist.update()
        claw.update()
    }

    override fun periodic() {
        updateAll()
        telemetry.addData("pivot", pivot.state)
        telemetry.addData("rail", rail.state)
        telemetry.addData("wrist", wrist.state)
        telemetry.addData("claw", claw.state)
        telemetry.addData("pivot isFinished", pivot.isFinished)
        telemetry.addData("rail isFinished", rail.isFinished)
        telemetry.addData("wrist isFinished", wrist.isFinished)
        telemetry.addData("claw isFinished", claw.isFinished)
    }
}