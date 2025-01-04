package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning.*

import org.firstinspires.ftc.teamcode.util.ElbowState
import org.firstinspires.ftc.teamcode.util.Timer
class Elbow(
    val elbowMotor: DcMotorEx,
    val elbowEncoder: LeviathanEncoder,
    val telemetry: Telemetry
) : SubsystemBase() {
    var state: ElbowState = ElbowState.INIT
    var targetPos: Double = ElbowInitPosition

    var elbowTimer = Timer()

    var error = 0.0
    var lastError = 0.0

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

    fun elbowPID(): Double {
        error = calcElbowError()
        val proportional = (ElbowKP * error)
        val integral = ElbowKI * (error * elbowTimer.deltaTime)
        val derivative = ElbowKD * ((error - lastError) / elbowTimer.deltaTime)
        val power = proportional + integral + derivative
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

    /*fun wait(
        tolerance: Double = DefaultElbowTolerance
    ) {
        while (error>tolerance) { telemetry.addData("waiting for elbow to go", state) }
    }

    fun wait(
        target: Double,
        tolerance: Double = DefaultElbowTolerance
    ) {
        while (calcElbowError(target)>tolerance) { telemetry.addData("waiting for elbow to reach", target) }
    }*/

    override fun periodic() {
        // Encoder is inverted-we negate the position to fix the range
        // to positive going up, and negative going down
        elbowMotor.power = -elbowPID()
//        calcElbowError()
        elbowTimer.update()
        //println("skibidi sliders")

        // Telemetry for debugging
        telemetry.addData("Current State", state)
        telemetry.addData("Target Position", targetPos)
        telemetry.addData("Elbow Error", calcElbowError())
        telemetry.update()
    }
    fun initPeriodic() {
        periodic()
    }
}