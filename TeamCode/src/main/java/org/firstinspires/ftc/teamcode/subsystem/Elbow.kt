package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.util.ElapsedTime
import edu.wpi.first.math.trajectory.TrapezoidProfile
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import org.firstinspires.ftc.teamcode.util.PID
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning.*

import org.firstinspires.ftc.teamcode.util.ElbowState
import kotlin.math.min

/**
 * the "elbow" holding up the telescope
 */
class Elbow(
    val elbowMotor: DcMotorEx,
    val elbowEncoder: LeviathanEncoder,
    val telemetry: Telemetry,
    val telescope: Telescope,
) : SubsystemBase() {
    /**
     * current state
     */
    var state: ElbowState = ElbowState.INIT

    val pid = PID(elbowEncoder, ElbowInitPosition, 8192.0) { x -> x * 360.0 }
    val constraints = TrapezoidProfile.Constraints(ElbowMaxV, ElbowMaxA)
    var previousReference = TrapezoidProfile.State(0.0, 0.0)
    var profile = TrapezoidProfile(constraints)
    var time = System.nanoTime()

    /**
     * target position [deg]
     */
    // val targetPos = pid.targetPos
    var targetPos = ElbowInitPosition

    /**
     * boolean that is true if the pid has reached the target
     */
    val isFinished = pid.isFinished(DefaultElbowTolerance)

    /**
     * set the position of the elbow
     *
     * @param position target angle [deg]
     */
    fun set(position: Double) { targetPos = position } // pid.setTarget(position)
    /**
     * set the position of the elbow
     *
     * @param state the desired state
     */
    fun set(state: ElbowState) {
        set(when (state) {
            ElbowState.UP -> ElbowUpPosition
            ElbowState.DOWN -> ElbowDownPosition
            ElbowState.INIT -> ElbowInitPosition
            ElbowState.READY -> ElbowReadyPosition
        })
        this.state = state
    }

    fun up() = cmd { set(ElbowState.UP) }
    fun down() = cmd { set(ElbowState.DOWN) }
    fun init() = cmd { set(ElbowState.INIT) }
    fun ready() = cmd { set(ElbowState.READY) }

    /**
     * toggle between up and down positions
     */
    fun toggle() {
        pid.setTarget(if (state == ElbowState.DOWN) ElbowUpPosition else ElbowDownPosition)
    }

    override fun periodic() {
        val newTime = System.nanoTime()
        profile = TrapezoidProfile(TrapezoidProfile.Constraints(ElbowMaxV, ElbowMaxA))
        previousReference = profile.calculate((newTime - time) / 1000000000.0, previousReference, TrapezoidProfile.State(targetPos, 0.0))
        time = newTime
        pid.setTarget(previousReference.position)
        // Encoder is inverted- we negate the position to fix the range
        // to positive going up, and negative going down
        elbowMotor.power = -pid.power(ElbowKP, ElbowKI, ElbowKD) - (previousReference.velocity / ElbowFreeSpeed) + min(0.0, Math.cos(2.0 * Math.PI * (pid.position / 360.0)) * (ElbowBaseKG + ((ElbowFarKG - ElbowBaseKG) / ElbowFarKGTelescopePosition) * telescope.pid.position))

        // Telemetry for debugging

        telemetry.addData("elbow current", pid.position)
        telemetry.addData("elbow state", state)
        telemetry.addData("elbow target", pid.targetPos)
        telemetry.addData("elbow error", pid.error)
    }

    fun initPeriodic() {
        periodic() // run elbow on init
    }
}
