package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import org.firstinspires.ftc.teamcode.util.PID
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning.*

import org.firstinspires.ftc.teamcode.util.ElbowState

/**
 * the "elbow" holding up the telescope
 */
class Elbow(
    val elbowMotor: DcMotorEx,
    val elbowEncoder: LeviathanEncoder,
    val telemetry: Telemetry
) : SubsystemBase() {
    /**
     * current state
     */
    var state: ElbowState = ElbowState.INIT

    val pid = PID(elbowEncoder, ElbowInitPosition, 8192.0) { x -> x * 360.0 }

    /**
     * target position [deg]
     */
    val targetPos = pid.targetPos

    /**
     * boolean that is true if the pid has reached the target
     */
    val isFinished = pid.isFinished(DefaultElbowTolerance)

    /**
     * set the position of the elbow
     *
     * @param position target angle [deg]
     */
    fun set(position: Double) = pid.setTarget(position)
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

    /**
     * toggle between up and down positions
     */
    fun toggle() {
        pid.setTarget(if (state == ElbowState.DOWN) ElbowUpPosition else ElbowDownPosition)
    }

    override fun periodic() {
        // Encoder is inverted- we negate the position to fix the range
        // to positive going up, and negative going down
        elbowMotor.power = -pid.power(ElbowKP, ElbowKI, ElbowKD)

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
