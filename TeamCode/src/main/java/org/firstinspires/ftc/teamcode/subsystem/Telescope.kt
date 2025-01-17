package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import org.firstinspires.ftc.teamcode.util.TelescopeState
import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning.*
import org.firstinspires.ftc.teamcode.util.Timer
import kotlin.math.PI
import kotlin.math.abs

class Telescope(
    val telescopeEncoder: LeviathanEncoder,
    val telescopeMotor1: DcMotorEx,
    val telescopeMotor2: DcMotorEx,
    val telemetry: Telemetry
): SubsystemBase() {
    public var isFinished = true

    var state = TelescopeState.IN
    var targetPos = TelescopeInPosition
    
    var telescopeTimer = Timer()
    
    var error = 0.0
    var lastError = 0.0

    var integral = 0.0

    /**
     * Diameter of the spool [in]
     */
    val spoolDiameter = 1.77165 // [inches]

    fun set(position: Double) {
        telescopeTimer.reset()
        telescopeTimer.update()
        targetPos = position
        lastError = calcError()
    }
    fun set(state: TelescopeState) {
        set(when (state) {
            TelescopeState.IN -> TelescopeInPosition
            TelescopeState.OUT -> TelescopeOutPosition
            TelescopeState.LOW -> TelescopeLowPosition
            TelescopeState.HIGH -> TelescopeHighPosition
            TelescopeState.INTAKE -> TelescopeIntakePosition
            else -> TelescopeInPosition
        })
        this.state = state
    }

    fun adjust(change: Double) {
        val pos = targetPos+change
        if (pos in TelescopeInPosition..TelescopeOutPosition) {
            set(pos)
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

    override fun periodic() {
        val telescopeMotorPower = pid()

        telescopeMotor1.power = telescopeMotorPower
        telescopeMotor2.power = telescopeMotorPower

        isFinished = abs(error) <= DefaultTelescopeTolerance

        telescopeTimer.update()
    }

    fun pid(): Double {
        error = calcError()
        val proportional = (TelescopeKP * error)
        integral += (error * telescopeTimer.deltaTime)
        val derivative = TelescopeKD * ((error - lastError) / telescopeTimer.deltaTime)
        val power = proportional + (TelescopeKI * integral) + derivative
        lastError = error
        return power
    }
}