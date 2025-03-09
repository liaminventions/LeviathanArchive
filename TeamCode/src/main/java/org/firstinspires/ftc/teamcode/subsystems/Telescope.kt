package org.firstinspires.ftc.teamcode.subsystems

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.lib.Encoder
import org.firstinspires.ftc.teamcode.util.PID
import org.firstinspires.ftc.teamcode.states.TelescopeState
import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning

import kotlin.math.PI

class Telescope(
    val telescopeEncoder: Encoder,
    val telescopeMotor1: DcMotorEx,
    val telescopeMotor2: DcMotorEx,
    val telemetry: Telemetry
): SubsystemBase() {
    val config = TelescopeTuning
    lateinit var elbow: Elbow

    fun init() {
        elbow = Leviathan.instance.elbow
    }

    var motorPower = 0.0

    /**
     * current state
     */
    var state: TelescopeState? = TelescopeState.IN

    /**
     * Diameter of the spool [in]
     */
    val spoolDiameter = 34.5 / 25.4 // [inches]

    val pid = PID(
        telescopeEncoder, config.inPosition, 145.1, false) { x -> x * spoolDiameter * PI * (20.0 / 60.0) * (16.0 / 26.0) * (48.0 / 24.0) }

    /**
     * target position [in]
     */
    val targetPos = pid.targetPos

    /**
     * boolean that is true if the pid has reached the target
     */
    fun isFinished() = pid.isFinished(config.tolerance)

    /**
     * set the position of the slide
     *
     * @param position target length in inches
     */
    fun set(position: Double) {
        pid.setTarget(position)
        update()
    }
    /**
     * set the position of the slide
     *
     * @param state the desired state
     */
    fun set(state: TelescopeState) {
        set(when (state) {
            TelescopeState.IN -> config.inPosition
            TelescopeState.OUT -> config.outPosition
            TelescopeState.LOW -> config.lowPosition
            TelescopeState.HIGH -> config.highPosition
            TelescopeState.INTAKE -> config.intakePosition
            TelescopeState.SPECIMEN -> config.getSpecimenPos
            TelescopeState.CLIP -> config.clipSpecimenPos
        })
        this.state = state
    }

    fun setCmd(position: Double) = cmd {
        onInitialize { set(position) }
        isFinished { isFinished() }
    }
    fun setCmd(state: TelescopeState) = cmd {
        onInitialize { set(state) }
        isFinished { isFinished() }
    }

    fun compressed() = setCmd(TelescopeState.IN)
    fun out() = setCmd(TelescopeState.OUT)
    fun low() = setCmd(TelescopeState.LOW)
    fun high() = setCmd(TelescopeState.HIGH)
    fun intake() = setCmd(TelescopeState.INTAKE)
    fun specimen() = setCmd(TelescopeState.SPECIMEN)
    fun clip() = setCmd(TelescopeState.CLIP)

    /**
     * adjust the telescope position
     *
     * @param change amount to change current position by
     */
    fun adjust(change: Double) {
        val pos = pid.targetPos + change
        val withinExtendedRange = pos in config.inPosition..config.outPosition
        val withinIntakeRange = pos in config.inPosition..config.intakeOutPosition
        val isElbowRaised = elbow.targetPos >= elbow.config.midPosition
        val isElbowLowered = elbow.targetPos <= elbow.config.midPosition

        if ((withinExtendedRange && isElbowRaised) || (withinIntakeRange && isElbowLowered)) {
            state = null
            set(pos)
        } else {
            telemetry.addLine("Cannot extend any further")
        }
    }
    fun update() {
        motorPower = pid.power(config.pidCoeff.p, config.pidCoeff.i, config.pidCoeff.d)

        telescopeMotor1.power = motorPower
        telescopeMotor2.power = motorPower
    }

    override fun periodic() {
        update()

        telemetry.addData("telescope isFinished", isFinished())
        telemetry.addData("telescope current", pid.position)
        telemetry.addData("telescope state", state)
        telemetry.addData("telescope target", pid.targetPos)
        telemetry.addData("telescope error", pid.error)
        telemetry.addData("telescope power", motorPower)
    }


}