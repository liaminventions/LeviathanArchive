package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import org.firstinspires.ftc.teamcode.util.TelescopeState
import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning.*
import org.firstinspires.ftc.teamcode.util.Timer
import kotlin.math.PI

class Telescope(
    val telescopeEncoder: LeviathanEncoder,
    val telescopeMotor1: DcMotorEx,
    val telescopeMotor2: DcMotorEx,
    val telemetry: Telemetry
): SubsystemBase() {
    var state: TelescopeState = TelescopeState.IN
    var telescopeAdjustablePos: Double = 0.0
    var targetPos: Double = TelescopeInPosition
    
    var telescopeTimer = Timer()
    
    var error = 0.0
    var lastError = 0.0

    /**
     * Diameter of the spool [in]
     */
    val spoolDiameter = 1.77165 // [inches]

    fun set(state: TelescopeState) {
        telescopeTimer.reset()
        telescopeTimer.update()
        targetPos = when (state) {
            TelescopeState.IN -> TelescopeInPosition
            TelescopeState.OUT -> TelescopeOutPosition
            TelescopeState.LOW -> TelescopeLowPosition
            TelescopeState.HIGH -> TelescopeHighPosition
            TelescopeState.INTAKE -> TelescopeIntakePosition
            else -> TelescopeInPosition
        }

        if(state != TelescopeState.ADJUSTABLE){
            telescopeAdjustablePos = targetPos
        }

        lastError = calcError()
        this.state = state
    }
    fun set(position: Double) {
        set(TelescopeState.ADJUSTABLE)
        targetPos = position
    }

    fun adjust(change: Double) {
        if (telescopeAdjustablePos+change in TelescopeInPosition..TelescopeOutPosition) {
            set(TelescopeState.ADJUSTABLE)
            telescopeAdjustablePos += change
        } else {
            telemetry.addLine("Cannot extend any further")
        }
    }

    fun calcError(): Double {
        val ticks = -telescopeEncoder.getCounts() // [ticks]
        val extensionInches = (ticks / 8192.0) * spoolDiameter * PI // [inches]
        telemetry.addData("telescope inches", extensionInches)
        telemetry.addData("telescope target", targetPos)
        return targetPos - extensionInches
    }
    fun calcError(target: Double): Double {
        val ticks = -telescopeEncoder.getCounts() // [ticks]
        val extensionInches = (ticks / 8192.0) * spoolDiameter * PI // [inches]
        return target - extensionInches
    }

    /*fun wait(
        tolerance: Double = DefaultTelescopeTolerance
    ) {
        while (error>tolerance) { telemetry.addData("waiting for telescope to go", state) }
    }*/
    /*fun wait(
        target: Double,
        tolerance: Double = DefaultTelescopeTolerance
    ) {
        while (calcError(target)>tolerance) { telemetry.addData("waiting for telescope to reach", target) }
    }*/

    override fun periodic() {
        if(state == TelescopeState.ADJUSTABLE){
            targetPos = telescopeAdjustablePos
        }
        val telescopeMotorPower = telescopePID()
        telescopeMotor1.power = telescopeMotorPower
        telescopeMotor2.power = telescopeMotorPower
        telescopeTimer.update()
    }

    fun telescopePID(): Double {
        error = calcError()
        val proportional = (TelescopeKP * error)
        val integral = TelescopeKI * (error * telescopeTimer.deltaTime)
        val derivative = TelescopeKD * ((error - lastError) / telescopeTimer.deltaTime)
        val power = proportional + integral + derivative
        lastError = error
        return power
    }
}