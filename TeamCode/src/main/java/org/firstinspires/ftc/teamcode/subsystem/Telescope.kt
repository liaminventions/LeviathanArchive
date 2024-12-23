package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning.ElbowKD
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning.ElbowKI
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning.ElbowKP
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

    fun changeState(state: TelescopeState) { // Renamed to avoid conflict
        telescopeTimer.reset()
        telescopeTimer.update()
        telescopeTargetPos = when (state) {
            TelescopeState.IN -> TelescopeInPosition
            TelescopeState.OUT -> TelescopeOutPosition
            TelescopeState.LOW -> TelescopeLowPosition
            TelescopeState.HIGH -> TelescopeHighPosition
            else -> TelescopeInPosition
            //TelescopeState.ADJUSTABLE -> telescopeAdjustablePos
        }

        if(state != TelescopeState.ADJUSTABLE){
            telescopeAdjustablePos = telescopeTargetPos
        }

        lastError = calcTelescopeError()
        telescopeState = state
    }


    fun calcTelescopeError(): Double {
        val ticks = -telescopeEncoder.getCounts() // [ticks]
        val extensionInches = (ticks / 8192.0) * spoolDiameter * PI // [inches]
        telemetry.addData("telescope inches:", extensionInches)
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
        val proportional = (ElbowKP * error)
        val integral = ElbowKI * (error * telescopeTimer.deltaTime)
        val derivative = ElbowKD * ((error - lastError) / telescopeTimer.deltaTime)
        val power = proportional + integral + derivative
        lastError = error
        return power
    }
}