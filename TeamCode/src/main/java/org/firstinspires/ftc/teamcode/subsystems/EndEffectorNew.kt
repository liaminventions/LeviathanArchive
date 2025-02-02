package org.firstinspires.ftc.teamcode.subsystems

import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.states.DiffState
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning
import org.firstinspires.ftc.teamcode.states.EndEffectorState.*

// a backwards-compatible endEffector class for the rebuild with a diffy
class EndEffectorNew(
    val linearServo: Servo,
    val clawServo: Servo,
    val rightDiff: Servo,
    val leftDiff: Servo,
    val telemetry: Telemetry
): SubsystemBase() {
    val config = EndEffectorTuning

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

    // virtual wrapper classes for diffy
    inner class Pivot(val diff: Diff) {
        var state: PivotState? = null
        var isFinished = false

        fun set(state: PivotState) {
            this.state=state
            when(state) {
                PivotState.UP -> diff.set(DiffState.UP)
                PivotState.MID -> diff.set(DiffState.MID)
                PivotState.DOWN -> diff.set(DiffState.DOWN)
            }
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

        fun update() {
            isFinished=diff.isFinished
        }
    }

    inner class Wrist(val diff: Diff) {
        var state: WristState? = null
        var isFinished = false

        fun set(state: WristState) {
            this.state=state
            when (state) {
                WristState.VERTICAL -> diff.set(DiffState.VERTICAL)
                WristState.HORIZONTAL -> diff.set(DiffState.HORIZONTAL)
            }
        }

        fun horizontal() = cmd {
            onInitialize { set(WristState.HORIZONTAL) }
            isFinished { isFinished }
        }
        fun vertical() = cmd {
            onInitialize { set(WristState.VERTICAL) }
            isFinished { isFinished }
        }

        fun toggle() {
            val target = if (state==WristState.VERTICAL) WristState.HORIZONTAL else WristState.VERTICAL
            set(target)
        }

        fun update() {
            isFinished=diff.isFinished
        }
    }

    inner class Diff {
        var state: DiffState? = null
        var previousState: DiffState? = null
        var leftStartTime: Long = System.currentTimeMillis()
        var rightStartTime: Long = System.currentTimeMillis()
        var leftIsFinished = false
        var rightIsFinished = false
        var isFinished = false

        fun setLeft(position: Double) {
            leftIsFinished=false
            leftStartTime = System.currentTimeMillis()
            leftDiff.position = position
        }
        fun setRight(position: Double) {
            rightIsFinished=false
            rightStartTime = System.currentTimeMillis()
            rightDiff.position = position
        }

        fun set(state: DiffState) {
            previousState=this.state
            this.state=state
            isFinished=false
            when(state) {
                DiffState.UP -> {
                    setLeft(config.diffUpPos.x)
                    setRight(config.diffUpPos.y)
                }
                DiffState.DOWN -> {
                    setLeft(config.diffDownPos.x)
                    setRight(config.diffDownPos.y)
                }
                DiffState.MID -> {
                    setLeft(config.diffMidPos.x)
                    setRight(config.diffMidPos.y)
                }
                DiffState.HORIZONTAL -> {
                    setLeft(config.diffHorizontalPos.x)
                    setRight(config.diffHorizontalPos.y)
                }
                DiffState.VERTICAL -> {
                    setLeft(config.diffVerticalPos.x)
                    setRight(config.diffVerticalPos.y)
                }
            }
        }

        fun update() {
            val moveTime = if (state == DiffState.MID &&
                (previousState == DiffState.UP
                        || previousState == DiffState.DOWN
                        || previousState == DiffState.HORIZONTAL
                        || previousState == DiffState.VERTICAL))
                config.diffMidTime else config.diffToggleTime
            leftIsFinished = System.currentTimeMillis()-leftStartTime >= moveTime
            rightIsFinished = System.currentTimeMillis()-rightStartTime >= moveTime
            isFinished = leftIsFinished && rightIsFinished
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

    var rail = Rail()
    var claw = Claw()
    var diff = Diff()
    var pivot = Pivot(diff)
    var wrist = Wrist(diff)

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

    fun updateAll() {
        rail.update()
        claw.update()
        diff.update()
        pivot.update()
        wrist.update()
    }

    override fun periodic() {
        telemetry.addData("rail", rail.state)
        telemetry.addData("claw", claw.state)
        telemetry.addData("virtual pivot", pivot.state)
        telemetry.addData("virtual wrist", wrist.state)
        telemetry.addData("diffy", diff.state)
        telemetry.addData("rail isFinished", rail.isFinished)
        telemetry.addData("claw isFinished", claw.isFinished)
        telemetry.addData("virtual pivot isFinished", pivot.isFinished)
        telemetry.addData("virtual wrist isFinished", wrist.isFinished)
        telemetry.addData("left diffy isFinished", diff.leftIsFinished)
        telemetry.addData("right diffy isFinished", diff.rightIsFinished)
        telemetry.addData("diffy isFinished", diff.isFinished)
    }
}