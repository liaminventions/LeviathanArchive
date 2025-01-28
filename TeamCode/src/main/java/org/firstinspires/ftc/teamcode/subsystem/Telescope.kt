package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.lib.LeviathanEncoder
import org.firstinspires.ftc.teamcode.util.PID
import org.firstinspires.ftc.teamcode.util.TelescopeState
import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning.*
import kotlin.math.PI

class Telescope(
    val telescopeEncoder: LeviathanEncoder,
    val telescopeMotor1: DcMotorEx,
    val telescopeMotor2: DcMotorEx,
    val telemetry: Telemetry
): SubsystemBase() {
    /**
     * current state
     */
    var state = TelescopeState.IN

    /**
     * Diameter of the spool [in]
     */
    val spoolDiameter = 1.77165 // [inches]

    val pid = PID(telescopeEncoder, TelescopeInPosition, 8192.0) {x -> x * spoolDiameter * PI}

    /**
     * target position [in]
     */
    val targetPos = pid.targetPos

    /**
     * boolean that is true if the pid has reached the target
     */
    val isFinished = pid.isFinished(DefaultTelescopeTolerance)

    /**
     * set the position of the slide
     *
     * @param position target length in inches
     */
    fun set(position: Double) = pid.setTarget(position)
    /**
     * set the position of the slide
     *
     * @param state the desired state
     */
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

    fun compressed() = cmd { set(TelescopeState.IN) }
    fun out() = cmd { set(TelescopeState.OUT) }
    fun low() = cmd { set(TelescopeState.LOW) }
    fun high() = cmd { set(TelescopeState.HIGH) }
    fun intake() = cmd { set(TelescopeState.INTAKE) }

    /**
     * adjust the telescope position
     *
     * @param change amount to change current position by
     */
    fun adjust(change: Double) {
        val pos = pid.targetPos+change
        if (pos in TelescopeInPosition..TelescopeOutPosition && state != TelescopeState.INTAKE) {
            set(pos)
        } else if (state == TelescopeState.INTAKE && pos in TelescopeInPosition..TelescopeOutIntakePosition){
            telemetry.addLine("Cannot extend any further")
        }
    }

    override fun periodic() {
        val telescopeMotorPower = pid.power(TelescopeKP, TelescopeKI, TelescopeKD)

        telescopeMotor1.power = telescopeMotorPower
        telescopeMotor2.power = telescopeMotorPower

        telemetry.addData("telescope current", pid.position)
        telemetry.addData("telescope state", state)
        telemetry.addData("telescope target", pid.targetPos)
        telemetry.addData("elbow error", pid.error)
    }
}