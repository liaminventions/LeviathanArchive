package org.firstinspires.ftc.teamcode.subsystems

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import edu.wpi.first.math.trajectory.TrapezoidProfile
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.Globals.REV_ENCODER_RES
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.lib.Encoder
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning
import org.firstinspires.ftc.teamcode.util.PID
import org.firstinspires.ftc.teamcode.states.ElbowState
import kotlin.math.cos
import kotlin.math.min

/**
 * the "elbow" holding up the telescope
 */
class Elbow(
    //val elbowServo: CRServo,
    val elbowMotor: DcMotorEx,
    val elbowEncoder: Encoder,
    val telemetry: Telemetry,
    val slide: Slide
) : SubsystemBase() {
    val config = ElbowTuning

    /**
     * current state
     */
    var state: ElbowState = ElbowState.DOWN

    val pid = PID(elbowEncoder, config.midPosition, REV_ENCODER_RES, false) { x -> x * 360.0 }
    val constraints = TrapezoidProfile.Constraints(config.maxV, config.maxA)
    var previousReference = TrapezoidProfile.State(0.0, 0.0)
    var profile = TrapezoidProfile(constraints)
    var time = System.nanoTime()

    /**
     * target position [deg]
     */
    // val targetPos = pid.targetPos
    var targetPos = config.downPosition

    /**
     * boolean that is true if the pid has reached the target
     */
    fun isFinished() = pid.isFinished(config.tolerance)

    /**
     * set the position of the elbow
     *
     * @param position target angle [deg]
     */
    fun set(position: Double) {
        targetPos = position
        update()
    } // pid.setTarget(position)
    /**
     * set the position of the elbow
     *
     * @param state the desired state
     */
    fun set(state: ElbowState) {
        set(when (state) {
            ElbowState.UP -> config.upPosition
            ElbowState.DOWN -> config.downPosition
            ElbowState.MID -> config.midPosition
            ElbowState.READY -> config.readyPosition
            ElbowState.SPECIMEN -> config.getSpecimenPos
            ElbowState.LOWCHAMBER -> config.lowChamberPos
        })
        this.state = state
    }

    fun adjust(change: Double) {
        val pos = pid.targetPos + change
        val inRange = pos in config.downPosition..config.upPosition

        if (inRange) {
            set(pos)
        } else {
            telemetry.addLine("Cannot move elbow any more")
        }
    }

    fun setCmd(position: Double) = cmd {
        onInitialize { set(position) }
        isFinished { isFinished() }
    }
    fun setCmd(state: ElbowState) = cmd {
        onInitialize { set(state) }
        isFinished { isFinished() }
    }

    fun up() = setCmd(ElbowState.UP)
    fun down() = setCmd(ElbowState.DOWN)
    fun mid() = setCmd(ElbowState.MID)
    fun ready() = setCmd(ElbowState.READY)
    fun specimen() = setCmd(ElbowState.SPECIMEN)

    /**
     * toggle between up and down positions
     */
    fun toggle() {
        targetPos = if (state == ElbowState.DOWN) config.upPosition else config.downPosition
    }

    fun update() {
        val newTime = System.nanoTime()
        profile = TrapezoidProfile(TrapezoidProfile.Constraints(config.maxV, config.maxA))
        previousReference = profile.calculate((newTime - time) / 1000000000.0,
            previousReference,
            TrapezoidProfile.State(targetPos, 0.0))

        time = newTime
        pid.setTarget(previousReference.position)

        // Encoder is inverted- we negate the position to fix the range
        // to positive going up, and negative going down
        elbowMotor.power = pid.power(config.PID.p, config.PID.i, config.PID.d) +
                (previousReference.velocity / config.freeSpeed) -
                min(0.0, cos(2.0 * Math.PI * pid.rotations) *
                        (config.baseKG + ((config.farKG - config.baseKG) / config.farKGTelescopePosition)
                                * slide.pid.position))
    }

    override fun periodic() {
        update()

        // Telemetry for debugging
        telemetry.addData("elbow isFinished", isFinished())
        telemetry.addData("elbow current", pid.position)
        telemetry.addData("elbow state", state)
        telemetry.addData("elbow target", pid.targetPos)
        telemetry.addData("elbow error", pid.error)
    }

    fun initPeriodic() {
        periodic() // run elbow on init
    }
}
