package org.firstinspires.ftc.teamcode.subsystems

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DigitalChannel
import com.qualcomm.robotcore.hardware.TouchSensor
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.Globals.REV_ENCODER_RES
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.lib.Encoder
import org.firstinspires.ftc.teamcode.util.PID
import org.firstinspires.ftc.teamcode.states.SlideState
import org.firstinspires.ftc.teamcode.tuning.SlideTuning

import kotlin.math.PI

class Slide(
    val encoder: Encoder,
    val m1: DcMotorEx,
    val m2: DcMotorEx,
    val telemetry: Telemetry,
    var limitswitch: DigitalChannel? = null
): SubsystemBase() {
    val config = SlideTuning
    lateinit var elbow: Elbow

    fun init() {
        elbow = Leviathan.instance.elbow
    }

    var motorPower = 0.0

    /**
     * current state
     */
    var state: SlideState = SlideState.IN

    /**
     * Diameter of the spool [in]
     */

    // collins spool
    //val spoolDiameter = 34.5 / 25.4 // [inches]

    // gobilda gt2 belt pulley
    val spoolDiameter = 1.503937008;

    val pid = PID(

        // collins gears
        //encoder, config.inPosition, 145.1, false)
        //    { x -> x * spoolDiameter * PI * (20.0 / 60.0) * (16.0 / 26.0) * (48.0 / 24.0) }

        // misumi/viper gears
        encoder, config.inPosition, 145.1, true)
            { x -> x * spoolDiameter * PI * (20.0 / 60.0) * (16.0 / 26.0) }

    /**
     * target position [in]
     */
    val targetPos = pid.targetPos

    /**
     * boolean that is true if the pid has reached the target
     */
    fun isFinished() = if(!rt) pid.isFinished(config.tolerance) else limitswitch!!.state


    var custom=false

    /**
     * set the position of the slide
     *
     * @param position target length in inches
     */
    fun set(position: Double, sc: Boolean=false) {
        custom=sc
        pid.setTarget(position)
        update()
    }
    /**
     * set the position of the slide
     *
     * @param state the desired state
     */
    fun set(state: SlideState) {
        custom=false
        if(this.state==state) {
            return
        }
        pid.setTarget(when (state) {
            SlideState.IN -> config.inPosition
            SlideState.OUT -> config.outPosition
            SlideState.LOW -> config.lowPosition
            SlideState.HIGH -> config.highPosition
            SlideState.INTAKE -> config.intakePosition
            SlideState.SPECIMEN -> config.getSpecimenPos
            SlideState.CLIP -> config.clipSpecimenPos
            SlideState.HIGHCHAMBER -> config.highChamberPos
            SlideState.CUSTOM -> return
        })
        this.state = state
        update()
    }

    fun setCmd(position: Double, cs: Boolean=true) = cmd {
        onInitialize { set(position,cs) }
        isFinished { isFinished() }
    }
    fun setCmd(state: SlideState) = cmd {
        onInitialize { set(state) }
        isFinished { isFinished() }
    }

    fun compressed() = setCmd(SlideState.IN)
    fun out() = setCmd(SlideState.OUT)
    fun low() = setCmd(SlideState.LOW)
    fun high() = setCmd(SlideState.HIGH)
    fun intake() = setCmd(SlideState.INTAKE)
    fun specimen() = setCmd(SlideState.SPECIMEN)
    fun clip() = setCmd(SlideState.CLIP)

    /**
     * adjust the telescope position
     *
     * @param change amount to change current position by
     */
    fun adjust(change: Double, cs:Boolean =true) {
        val pos = pid.targetPos + change
        val withinExtendedRange = pos in config.inPosition..config.outPosition
        val withinIntakeRange = pos in config.inPosition..config.intakeOutPosition
        val isElbowRaised = elbow.targetPos >= elbow.config.midPosition
        val isElbowLowered = elbow.targetPos <= elbow.config.midPosition

        if ((withinExtendedRange && isElbowRaised) || (withinIntakeRange && isElbowLowered)) {
            state = SlideState.CUSTOM
            set(pos,cs)
        } else {
            telemetry.addLine("Cannot extend any further")
        }
    }

    var rt = false
    var tpS = 0.0

    fun run() {
        motorPower = pid.power(config.pidCoeff.p, config.pidCoeff.i, config.pidCoeff.d)
    }

    fun update() {
        if(limitswitch==null && !rt)
        { run()
        } else {
            if (rt && (limitswitch!!.state)) {
                motorPower = 0.0
                rt=false
                encoder.reset()
                pid.setTarget(tpS)
            } else if((pid.targetPos > config.lsTp || custom) && !rt) {
                motorPower = 0.0
                rt=false
            }
            /* check if we are trying to go down within a range
                (and we are retracting already)
                if so, we will bring the slide all the way down
                once its down
                    * disable retracting mode
                    * reset encoder
                    * restore set point
                -however, if it hits the limit switch while doing that,
                treat it as if the target was reached (it was irl)
             */
            else if(pid.targetPos <= config.lsTp && !rt) {
                // set retracting
                tpS = pid.targetPos
                rt=true
                motorPower = -config.rtmt
            }

            if(!rt)
                run()
        }

        m1.power = motorPower
        m2.power = motorPower
    }

    override fun periodic() {
        update()

        telemetry.addData("slide isFinished", isFinished())
        telemetry.addData("slide current", pid.position)
        telemetry.addData("slide state", state)
        telemetry.addData("slide target", pid.targetPos)
        telemetry.addData("slide error", pid.error)
        telemetry.addData("slide power", motorPower)
        telemetry.addLine("limit switch " + if(limitswitch!=null) "enabled" else "disabled")
        telemetry.addData("rt: ", rt)
        telemetry.addData("tpS: ", tpS)
        telemetry.addData("custom: ", custom)
        if(limitswitch!=null)
            telemetry.addData("ls state", limitswitch!!.state)
    }


}