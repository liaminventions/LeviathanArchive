package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.arcrobotics.ftclib.controller.PIDFController
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import org.firstinspires.ftc.teamcode.math.Pose2D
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
    var telescopeState: TelescopeState = TelescopeState.IN
    var telescopeAdjustablePos: Double = 0.0
    var telescopeTargetPos: Double = TelescopeInPosition
    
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
        telescopeTargetPos = when (state) {
            TelescopeState.IN -> TelescopeInPosition
            TelescopeState.OUT -> TelescopeOutPosition
            TelescopeState.LOW -> TelescopeLowPosition
            TelescopeState.HIGH -> TelescopeHighPosition
            TelescopeState.INTAKE -> TelescopeIntakePosition
            else -> TelescopeInPosition
        }

        if(state != TelescopeState.ADJUSTABLE){
            telescopeAdjustablePos = telescopeTargetPos
        }

        lastError = calcTelescopeError()
        telescopeState = state
    }
    fun set(position: Double) {
        set(TelescopeState.ADJUSTABLE)
        telescopeTargetPos = position
    }

    fun adjust(change: Double) {
        set(TelescopeState.ADJUSTABLE)
        telescopeAdjustablePos+=change
    }

    fun calcTelescopeError(): Double {
        val ticks = -telescopeEncoder.getCounts() // [ticks]
        val extensionInches = (ticks / 8192.0) * spoolDiameter * PI // [inches]
        telemetry.addData("telescope inches", extensionInches)
        telemetry.addData("telescope target", telescopeTargetPos)
        return telescopeTargetPos - extensionInches
    }

    override fun periodic() {
        if(telescopeState == TelescopeState.ADJUSTABLE){
            telescopeTargetPos = telescopeAdjustablePos
        }

        val telescopeMotorPower = telescopePID()
        telescopeMotor1.power = telescopeMotorPower
        telescopeMotor2.power = telescopeMotorPower
        telescopeTimer.update()
    }

    fun telescopePID(): Double {
        error = calcTelescopeError()
        val proportional = (TelescopeKP * error)
        val integral = TelescopeKI * (error * telescopeTimer.deltaTime)
        val derivative = TelescopeKD * ((error - lastError) / telescopeTimer.deltaTime)
        val power = proportional + integral + derivative
        lastError = error
        return power
    }
}