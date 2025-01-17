package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning.*

import org.firstinspires.ftc.teamcode.util.ElbowState
import org.firstinspires.ftc.teamcode.util.Timer
import kotlin.math.abs

class Elbow(
    val elbowMotor: DcMotorEx,
    val elbowEncoder: LeviathanEncoder,
    val telemetry: Telemetry
) : SubsystemBase() {
    public var isFinished = true

    var state: ElbowState = ElbowState.INIT
    var targetPos: Double = ElbowInitPosition

    var elbowTimer = Timer()

    var error = 0.0
    var lastError = 0.0

    var integral = 0.0

    fun calcElbowError(): Double {
        val elbowTicks = -elbowEncoder.getCounts() // [ticks]
        val elbowDegrees = (elbowTicks / 8192.0) * 360.0 // [deg]
        telemetry.addData("elbow degrees", elbowDegrees)
        telemetry.addData("elbow target", targetPos)
        return targetPos - elbowDegrees
    }
    fun calcElbowError(target: Double): Double {
        val elbowTicks = -elbowEncoder.getCounts() // [ticks]
        val elbowDegrees = (elbowTicks / 8192.0) * 360.0 // [deg]
        return target - elbowDegrees
    }

    fun pid(): Double {
        error = calcElbowError()
        val proportional = (ElbowKP * error)
        integral += (error * elbowTimer.deltaTime)
        val derivative = ElbowKD * ((error - lastError) / elbowTimer.deltaTime)
        val power = proportional + (ElbowKI * integral) + derivative
        lastError = error
        return power
    }

    fun set(state: ElbowState) {
        elbowTimer.reset()
        elbowTimer.update()
        targetPos = when (state) {
            ElbowState.UP -> ElbowUpPosition
            ElbowState.DOWN -> ElbowDownPosition
            ElbowState.INIT -> ElbowInitPosition
            ElbowState.READY -> ElbowReadyPosition
        }
        lastError = calcElbowError()
        this.state = state
    }

    fun toggle() {
        targetPos = if (targetPos == ElbowDownPosition) ElbowUpPosition else ElbowDownPosition
        state = if (state == ElbowState.DOWN) ElbowState.UP else ElbowState.DOWN
        lastError = calcElbowError()
    }

    override fun periodic() {
        // Encoder is inverted-we negate the position to fix the range
        // to positive going up, and negative going down
        elbowMotor.power = -pid()
        elbowTimer.update()

        isFinished = abs(error) <= DefaultElbowTolerance

        // Telemetry for debugging
        telemetry.addData("Current State", state)
        telemetry.addData("Target Position", targetPos)
        telemetry.addData("Elbow Error", calcElbowError())
    }

    fun initPeriodic() {
        periodic() // run elbow on init
    }
}
