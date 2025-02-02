package org.firstinspires.ftc.teamcode.subsystems

import android.os.strictmode.DiskWriteViolation
import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.math.Vector2D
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

        fun setCmd(state: RailState) = cmd {
            onInitialize { set(state) }
            isFinished { isFinished }
        }

        fun up() = setCmd(RailState.UP)
        fun down() = setCmd(RailState.DOWN)

        fun getToggleTarget() = if (linearServo.position == config.railServoUpPosition) RailState.DOWN else RailState.UP

        /**
         * toggle between up and down linear rail positions
         */
        fun toggle() = set(getToggleTarget())
        fun toggleCmd() = setCmd(getToggleTarget())

        fun update() {
            isFinished = System.currentTimeMillis()-startTime >= config.railToggleTime
        }
    }

    // virtual wrapper classes for diffy
    inner class Pivot(private val diff: Diff) {
        var state: PivotState? = null
        var isFinished = false

        fun set(state: PivotState) {
            this.state=state
            when(state) {
                PivotState.UP -> diff.set(PivotState.UP)
                PivotState.MID -> diff.set(PivotState.MID)
                PivotState.DOWN -> diff.set(PivotState.DOWN)
            }
        }

        fun setCmd(state: PivotState) = diff.setCmd(state)

        fun up() = setCmd(PivotState.UP)
        fun down() = setCmd(PivotState.DOWN)
        fun mid() = setCmd(PivotState.MID)

        fun update() {
            isFinished=diff.isFinished
        }
    }

    inner class Wrist(private val diff: Diff) {
        var state: WristState? = null
        var isFinished = false

        fun set(state: WristState) {
            this.state=state
            when (state) {
                WristState.VERTICAL -> diff.set(WristState.VERTICAL)
                WristState.HORIZONTAL -> diff.set(WristState.HORIZONTAL)
            }
        }

        fun setCmd(state: WristState) = diff.setCmd(state)

        fun horizontal() = setCmd(WristState.HORIZONTAL)
        fun vertical() = setCmd(WristState.VERTICAL)

        fun getToggleState() = if (state==WristState.VERTICAL) WristState.HORIZONTAL else WristState.VERTICAL

        fun toggle() = set(getToggleState())
        fun toggleCmd() = setCmd(getToggleState())

        fun update() {
            isFinished=diff.isFinished
        }
    }

    inner class Diff {
        var skewState: PivotState? = null
        var twistState: WristState? = null
        var pSkewState = skewState
        var pTwistState = twistState
        var leftStartTime: Long = System.currentTimeMillis()
        var rightStartTime: Long = System.currentTimeMillis()
        var leftIsFinished = true
        var rightIsFinished = true
        var isFinished = true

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

        fun setDiff(skew: Double, twist: Double) {
            isFinished=false
            setLeft(skew+twist)
            setRight(skew-twist)
        }

        fun getSkew(skewState: PivotState) = when(skewState) {
            PivotState.UP -> config.skewUp
            PivotState.MID -> config.skewMid
            PivotState.DOWN -> config.skewDown
        }

        fun getTwist(twistState: WristState) = when(twistState) {
            WristState.HORIZONTAL -> config.twistHorizontal
            WristState.VERTICAL -> config.twistVertical
        }

        fun set(skewState: PivotState) {
            pSkewState = this.skewState
            this.skewState = skewState
            val targetSkew = getSkew(skewState)
            val targetTwist = getTwist(this.twistState ?: WristState.HORIZONTAL)
            setDiff(targetSkew, targetTwist)
        }
        fun set(twistState: WristState) {
            pTwistState = this.twistState
            this.twistState = twistState
            val targetSkew = getSkew(this.skewState ?: PivotState.UP)
            val targetTwist = getTwist(twistState)
            setDiff(targetSkew, targetTwist)
        }
        fun set(skewState: PivotState, twistState: WristState) {
            pSkewState = this.skewState
            pTwistState = this.twistState
            this.skewState = skewState
            this.twistState = twistState
            setDiff(getSkew(skewState), getTwist(twistState))
        }

        fun setCmd(skewState: PivotState) = cmd {
            onInitialize { set(skewState) }
            isFinished { isFinished }
        }
        fun setCmd(twistState: WristState) = cmd {
            onInitialize { set(twistState) }
            isFinished { isFinished }
        }

        fun setCmd(skewState: PivotState, twistState: WristState) = cmd {
            onInitialize { set(skewState,twistState) }
            isFinished { isFinished }
        }

        fun up() = setCmd(PivotState.UP)
        fun down() = setCmd(PivotState.DOWN)
        fun mid() = setCmd(PivotState.MID)
        fun horizontal() = setCmd(WristState.HORIZONTAL)
        fun vertical() = setCmd(WristState.VERTICAL)

        fun update() {
            val moveTime = if (skewState == PivotState.MID &&
                (pSkewState == PivotState.UP
                        || pSkewState == PivotState.DOWN
                        || pTwistState == WristState.HORIZONTAL
                        || pTwistState == WristState.VERTICAL))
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

        fun setCmd(state: ClawState) = cmd {
            onInitialize { set(state) }
            isFinished { isFinished }
        }

        fun open() = setCmd(ClawState.OPEN)
        fun close() = setCmd(ClawState.CLOSED)

        fun toggle() = setCmd(if (clawServo.position == config.clawServoClosedPosition) ClawState.OPEN else ClawState.CLOSED)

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
        telemetry.addData("diffy skew", diff.skewState)
        telemetry.addData("diffy twist", diff.twistState)
        telemetry.addData("rail isFinished", rail.isFinished)
        telemetry.addData("claw isFinished", claw.isFinished)
        telemetry.addData("virtual pivot isFinished", pivot.isFinished)
        telemetry.addData("virtual wrist isFinished", wrist.isFinished)
        telemetry.addData("left diffy isFinished", diff.leftIsFinished)
        telemetry.addData("right diffy isFinished", diff.rightIsFinished)
        telemetry.addData("diffy isFinished", diff.isFinished)
    }
}