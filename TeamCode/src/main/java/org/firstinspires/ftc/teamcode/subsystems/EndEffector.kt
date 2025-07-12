package org.firstinspires.ftc.teamcode.subsystems

import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.SubsystemBase
import com.arcrobotics.ftclib.command.WaitCommand
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning
import org.firstinspires.ftc.teamcode.states.EndEffectorState.*
import org.firstinspires.ftc.teamcode.util.DelayedCmd

class EndEffector(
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
            if(state==this.state) { return }
            this.state=state
            set(when (state) {
                RailState.UP -> config.railUpPosition
                RailState.DOWN -> config.railDownPosition
            })
        }

        fun setCmd(state: RailState) = cmd {
            onInitialize { set(state) }
            isFinished { isFinished }
        }

        fun up() = setCmd(RailState.UP)
        fun down() = setCmd(RailState.DOWN)

        fun getToggleTarget() = if (linearServo.position == config.railUpPosition) RailState.DOWN else RailState.UP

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
    inner class Skew(private val diff: Diff) {
        var state: SkewState? = null
        var isFinished = false

        fun set(state: SkewState) {
            if(state==this.state) { return }
            this.state=state
            diff.set(state)
        }

        fun setCmd(state: SkewState) = diff.setCmd(state)

        fun up() = setCmd(SkewState.UP)
        fun down() = setCmd(SkewState.DOWN)
        fun mid() = setCmd(SkewState.MID)
        fun specimen() = setCmd(SkewState.SPECIMEN)

        fun adjust(change: Double) {
            val pos = diff.skew + change
            if (pos in -0.5..0.5) {
                diff.setDiff(pos, diff.twist)
            } else {
                telemetry.addLine("cannot adjust skew any more")
            }
        }

        fun update() {
            state=diff.skewState
            isFinished=diff.isFinished
        }
    }

    inner class Wrist(private val diff: Diff) {
        var state: WristState? = null
        var isFinished = false

        fun set(state: WristState) {
            if(state==this.state) { return }
            this.state=state
            diff.set(state)
        }

        fun setCmd(state: WristState) = diff.setCmd(state)

        fun horizontal() = setCmd(WristState.HORIZONTAL)
        fun vertical() = setCmd(WristState.VERTICAL)

        fun getToggleState() = if (state==WristState.VERTICAL) WristState.HORIZONTAL else WristState.VERTICAL

        fun toggle() = set(getToggleState())
        fun toggleCmd() = setCmd(getToggleState())

        fun update() {
            state=diff.twistState
            isFinished=diff.isFinished
        }
    }

    inner class Diff {
        var skewState: SkewState? = null
        var twistState: WristState? = null
        var pSkewState = skewState
        var pTwistState = twistState
        var leftStartTime: Long = System.currentTimeMillis()
        var rightStartTime: Long = System.currentTimeMillis()
        var leftIsFinished = true
        var rightIsFinished = true
        var isFinished = true
        var twist = 0.0
        var skew = 0.0

        fun adjustTwist(amt: Double) {
            twist+=amt
            setDiff(skew, twist)
        }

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
            this.skew = skew
            this.twist = twist
            setLeft((twist + config.twistCenter) - (skew + config.skewCenter) + 0.5)
            setRight((twist + config.twistCenter) + (skew + config.skewCenter) + 0.5)
        }

        fun getSkew(skewState: SkewState) = when(skewState) {
            SkewState.UP -> config.skewUp
            SkewState.MID -> config.skewMid
            SkewState.DOWN -> config.skewDown
            SkewState.SPECIMEN -> config.skewSpecimen
        }

        fun getTwist(twistState: WristState) = when(twistState) {
            WristState.HORIZONTAL -> config.twistHorizontal
            WristState.VERTICAL -> config.twistVertical
        }

        fun set(skewState: SkewState) {
            if (skewState==this.skewState) { return }
            pSkewState = this.skewState
            this.skewState = skewState
            val targetSkew = getSkew(skewState)
            val targetTwist = getTwist(this.twistState ?: WristState.HORIZONTAL)
            setDiff(targetSkew, targetTwist)
        }
        fun set(twistState: WristState) {
            if (twistState==this.twistState) { return }
            pTwistState = this.twistState
            this.twistState = twistState
            val targetSkew = getSkew(this.skewState ?: SkewState.UP)
            val targetTwist = getTwist(twistState)
            setDiff(targetSkew, targetTwist)
        }
        fun set(skewState: SkewState, twistState: WristState) {
            if (twistState==this.twistState || skewState==this.skewState) { return }
            pSkewState = this.skewState
            pTwistState = this.twistState
            this.skewState = skewState
            this.twistState = twistState
            setDiff(getSkew(skewState), getTwist(twistState))
        }

        fun setCmd(skewState: SkewState) = cmd {
            onInitialize { set(skewState) }
            isFinished { isFinished }
        }
        fun setCmd(twistState: WristState) = cmd {
            onInitialize { set(twistState) }
            isFinished { isFinished }
        }

        fun setCmd(skewState: SkewState, twistState: WristState) = cmd {
            onInitialize { set(skewState,twistState) }
            isFinished { isFinished }
        }

        fun up() = setCmd(SkewState.UP)
        fun down() = setCmd(SkewState.DOWN)
        fun mid() = setCmd(SkewState.MID)
        fun horizontal() = setCmd(WristState.HORIZONTAL)
        fun vertical() = setCmd(WristState.VERTICAL)
        fun specimen() = setCmd(SkewState.SPECIMEN)

        fun update() {
            val moveTime = if (skewState == SkewState.MID &&
                (pSkewState == SkewState.UP
                        || pSkewState == SkewState.DOWN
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
            if(state==this.state) {return}
            this.state=state
            set(when (state) {
                ClawState.CLOSED -> config.clawClosedPosition
                ClawState.OPEN -> config.clawOpenPosition
            })
        }

        fun setCmd(state: ClawState) = cmd {
            onInitialize { set(state) }
            isFinished { isFinished }
        }

        fun open() = setCmd(ClawState.OPEN)
        fun close() = setCmd(ClawState.CLOSED)

        fun toggle() = setCmd(if (clawServo.position == config.clawClosedPosition) ClawState.OPEN else ClawState.CLOSED)

        fun update() {
            isFinished = System.currentTimeMillis()-startTime >= config.clawToggleTime
        }
    }

    var rail = Rail()
    var claw = Claw()
    var diff = Diff()
    var skew = Skew(diff)
    var wrist = Wrist(diff)

    /**
     * get the end effector ready to pick up samples from the ground
     *
     * is run on init
     */
    fun ready() = ParallelCommandGroup(
        InstantCommand({
            rail.set(RailState.DOWN)
            claw.set(ClawState.OPEN)
            diff.set(SkewState.DOWN,WristState.HORIZONTAL)
            skew.set(SkewState.DOWN)
            wrist.set(WristState.HORIZONTAL)
            rail.set(RailState.UP)
        })
    )

    fun updateAll() {
        rail.update()
        claw.update()
        diff.update()
        skew.update()
        wrist.update()
    }

    override fun periodic() {
        updateAll()
        telemetry.addData("rail", rail.state)
        telemetry.addData("claw", claw.state)
        telemetry.addData("virtual pivot", skew.state)
        telemetry.addData("virtual wrist", wrist.state)
        telemetry.addData("diffy skew", diff.skewState)
        telemetry.addData("diffy twist", diff.twistState)
        telemetry.addData("rail isFinished", rail.isFinished)
        telemetry.addData("claw isFinished", claw.isFinished)
        telemetry.addData("virtual pivot isFinished", skew.isFinished)
        telemetry.addData("virtual wrist isFinished", wrist.isFinished)
        telemetry.addData("left diffy isFinished", diff.leftIsFinished)
        telemetry.addData("right diffy isFinished", diff.rightIsFinished)
        telemetry.addData("diffy isFinished", diff.isFinished)
        telemetry.addData("skew", diff.skew)
        telemetry.addData("twist", diff.twist)
    }
}