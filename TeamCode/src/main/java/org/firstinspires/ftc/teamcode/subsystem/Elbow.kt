package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import org.firstinspires.ftc.teamcode.util.PID
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning.*

import org.firstinspires.ftc.teamcode.util.ElbowState

class Elbow(
    val elbowMotor: DcMotorEx,
    val elbowEncoder: LeviathanEncoder,
    val telemetry: Telemetry
) : SubsystemBase() {
    var state: ElbowState = ElbowState.INIT

    val pid = PID(elbowEncoder, ElbowInitPosition, 8192.0) { x -> x * 360.0 }

    val targetPos = pid.targetPos
    val isFinished = pid.isFinished(DefaultElbowTolerance)

    fun set(position: Double) = pid.setTarget(position)
    fun set(state: ElbowState) {
        set(when (state) {
            ElbowState.UP -> ElbowUpPosition
            ElbowState.DOWN -> ElbowDownPosition
            ElbowState.INIT -> ElbowInitPosition
            ElbowState.READY -> ElbowReadyPosition
        })
        this.state = state
    }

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
