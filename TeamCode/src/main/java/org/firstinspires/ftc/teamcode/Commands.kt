package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.command.ConditionalCommand
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.RepeatCommand
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.hardware.ams.AMSColorSensor.Wait
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.EndEffectorState
import org.firstinspires.ftc.teamcode.states.EndEffectorState.ClawState
import org.firstinspires.ftc.teamcode.states.EndEffectorState.SkewState
import org.firstinspires.ftc.teamcode.states.EndEffectorState.RailState
import org.firstinspires.ftc.teamcode.states.HighLow
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.states.TelescopeState
import org.firstinspires.ftc.teamcode.tuning.EndEffectorTuning
import org.firstinspires.ftc.teamcode.tuning.TelescopeTuning
import org.firstinspires.ftc.teamcode.util.DelayedCmd

class Commands(
    private val robot: Leviathan,
    private val driver: GamepadEx,
    private val alliance: Alliance? = null,
    private val side: Side? = null
) {
    var intakeSuccess = true

    val elbow = robot.elbow
    val ee = robot.endEffector
    val telescope = robot.telescope
    val eeconfig = EndEffectorTuning

    fun setElbow(position: Double) = elbow.setCmd(position)
    fun setElbow(preset: ElbowState) = elbow.setCmd(preset)

    fun openClaw() = DelayedCmd({
        ee.claw.set(EndEffectorState.ClawState.OPEN)
    }, eeconfig.clawToggleTime)

    fun closeClaw() = DelayedCmd({
        ee.claw.set(EndEffectorState.ClawState.CLOSED)
    }, eeconfig.clawToggleTime)

    fun setRail(position: Double) = DelayedCmd({
        ee.rail.set(position)
    }, eeconfig.railToggleTime)

    fun setRail(linearState: EndEffectorState.RailState) = DelayedCmd({
        ee.rail.set(linearState)
    }, eeconfig.railToggleTime)

    fun setWrist(state: EndEffectorState.WristState) = DelayedCmd({
        ee.wrist.set(state)
    }, eeconfig.wristToggleTime)

    fun setSkew(state: EndEffectorState.SkewState) = DelayedCmd({
        ee.skew.set(state)
    }, eeconfig.skewToggleTime)

    fun railUp() = setRail(RailState.UP)
    fun railDown() = setRail(RailState.DOWN)
    fun wristHorizontal() = setWrist(EndEffectorState.WristState.HORIZONTAL)
    fun wristVertical() = setWrist(EndEffectorState.WristState.VERTICAL)
    fun skewDown() = setSkew(SkewState.DOWN)
    fun skewMid() = setSkew(SkewState.MID)
    fun skewUp() = setSkew(SkewState.UP)
    fun skewSpecimen() = setSkew(SkewState.SPECIMEN)

    fun setTelescope(position: Double) = telescope.setCmd(position)
    fun setTelescope(preset: TelescopeState) = telescope.setCmd(preset)

    fun adjustArm(adjustment: Double) = cmd {
        onInitialize {
            telescope.adjust(adjustment)
        }
        isFinished {
            telescope.isFinished()
        }
    }

//    var clawHasSample = false
//    lateinit var color: BLColor.Color
//    var colorSensorEnabled = true

//    fun enableWristControl() {
//        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(
//            wristHorizontalCommand()
//        )
//        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(
//            wristVerticalCommand()
//        )
//    }
//    fun disableWristControl() {
//        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).cancelWhenActive(
//            wristHorizontalCommand()
//        )
//        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).cancelWhenActive(
//            wristVerticalCommand()
//        )
//    }
//}
//
//fun wristHorizontalCommand(robot: Leviathan) = InstantCommand({
//    println("left bumper pressed")
//    robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)
//},robot.endEffector)
//
//fun wristVerticalCommand(robot: Leviathan) = InstantCommand({
//    println("right bumper pressed")
//    robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL)
//},robot.endEffector)

    fun basketCommand(highLow: HighLow) = InstantCommand({
        //TODO
    },robot.endEffector,robot.elbow,robot.telescope)

    fun chamberCommand(highLow: HighLow) = InstantCommand({
        //TODO
    },robot.endEffector,robot.elbow,robot.telescope)

    fun initCommand() = robot.endEffector.ready()

    fun initPreloadCmd() = ParallelCommandGroup(
        setElbow(ElbowState.SPECIMEN),
        railUp(),
        closeClaw(),
//        robot.endEffector.diff.setCmd(SkewState.UP,EndEffectorState.WristState.HORIZONTAL),
        skewMid(),
        wristHorizontal()
    ) //.alongWith(WaitCommand(1000))

    fun preloadInit() = ParallelCommandGroup(
        closeClaw(),
        railUp(),
        skewDown(),
        wristHorizontal()
    )

    fun telescopeAdjustCommand(
        scale: Double
    ) = RepeatCommand(InstantCommand( {
            val vector =
                driver.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) - TelescopeTuning.TelescopeRetractMult * driver.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER)
            robot.telescope.adjust(vector * scale)
    }, robot.telescope))

    fun travelCommand() = InstantCommand({
        robot.elbow.set(ElbowState.READY)
//        robot.telescope.set(TelescopeState.IN)
    }, robot.elbow)

    fun intakeCommand() = InstantCommand({
        robot.endEffector.skew.set(SkewState.UP)
        robot.endEffector.rail.set(RailState.UP)
        robot.elbow.set(ElbowState.DOWN)
    //    robot.telescope.set(TelescopeState.INTAKE)
    //    robot.telescope.wait()
        //robot.telescope.wait(target = TelescopeIntakePosition)
        robot.endEffector.skew.set(SkewState.DOWN)
    },robot.endEffector,robot.elbow //,robot.telescope)
    )

    fun grabCommand() = InstantCommand({
        robot.endEffector.apply {
            skew.set(SkewState.DOWN)
            //pivot.wait()
            claw.set(ClawState.CLOSED)
            //claw.wait()
            skew.set(SkewState.UP)
        }
    //    robot.telescope.set(TelescopeState.IN)
    //    robot.telescope.wait(target = TelescopeIntakePosition)
    },robot.endEffector//,robot.telescope)
    )

    fun gotoHighBasketCommand() = SequentialCommandGroup(
        skewMid(),
        closeClaw(),
        railDown(),
        wristHorizontal(),
        setElbow(ElbowState.UP),
//        WaitCommand(2000),
        setTelescope(TelescopeState.HIGH)
    )

    fun getDownFromBasketCommand() = SequentialCommandGroup(
        skewUp(),
        openClaw(),
        ParallelCommandGroup(
            skewDown(),
            setTelescope(TelescopeState.IN),
        ),
        ParallelCommandGroup(
//            skewUp(),
            setElbow(ElbowState.DOWN)
        ),
        skewDown()
    )

//    fun updateColor() = InstantCommand({ color = BLColor(robot.pin0,robot.pin1).color })

//    fun rightColor(): Boolean =
//        when(alliance) {
//            Alliance.RED -> color != BLColor.Color.BLUE
//            Alliance.BLUE -> color != BLColor.Color.RED
//            null -> true
//        }

    fun runIntake() = ConditionalCommand(
            intake(), grabFromSub()
    ) { intakeSuccess }

    fun intakeReady() = SequentialCommandGroup(
        railUp(),
        openClaw(),
        skewDown()
    )

    fun intake() = SequentialCommandGroup(
        setTelescope(TelescopeState.IN),
        ParallelCommandGroup(
            setElbow(ElbowState.DOWN),
//            railUp(),
            wristHorizontal(),
        ),
        intakeReady(),
        InstantCommand({ intakeSuccess=false })
    )

    fun getBackFromSub() = ParallelCommandGroup(
        skewUp(),
        railUp(),
        setTelescope(TelescopeState.IN)
    )

    // wait until the claw has closed
    // (without a sample)
//    fun waitClaw() = WaitUntilCommand {
//        robot.clawEncoder.position in
//                EndEffectorTuning.clawClosedPosition - EndEffectorTuning.closedMargin..
//                EndEffectorTuning.clawClosedPosition + EndEffectorTuning.closedMargin
//    }

//    fun disableColorSensor() = InstantCommand({ colorSensorEnabled = false })

    // attempt to grab a sample
    // if it was the wrong color or if it was not grabbed,
    // this will reset back to the intake ready pos
    // otherwise it'll come back from the sub
    fun grabFromSub() = SequentialCommandGroup(
//        InstantCommand({ clawHasSample=false }),
//        ParallelCommandGroup(
//            closeClaw(),
//            ParallelRaceGroup(
//                waitClaw(),
//                WaitCommand(EndEffectorTuning.clawToggleTime).andThen(InstantCommand({ clawHasSample=true }))
//            ),
//        ),
        grab(),
        getBackFromSub()
//        updateColor(),
//        ConditionalCommand(
//            getBackFromSub().andThen(InstantCommand({ intakeSuccess=true })),
//            intakeReady().andThen(InstantCommand({ intakeSuccess=false }))
//        ) { (if(colorSensorEnabled) color != BLColor.Color.NONE && rightColor() else true) } // && clawHasSample }
    )

    fun grab() = SequentialCommandGroup(
        railDown(),
        closeClaw(),
    )

    fun letGo() = SequentialCommandGroup(
        openClaw(),
        railUp()
    )

    var specimenToggle = true

    fun getSpecimen() = ParallelCommandGroup(
        openClaw(),
        railUp(),
        skewSpecimen(),
        wristHorizontal(),
        setElbow(ElbowState.SPECIMEN),
        setTelescope(TelescopeState.SPECIMEN),
        InstantCommand({ specimenToggle=true })
    )
//    ).raceWith(WaitCommand(200))

    fun toggleSpecimen() = ConditionalCommand(
            depositSpecimen(), clipSpecimen().andThen(getSpecimen())
    ) { specimenToggle }

    fun depositSpecimen() = closeClaw().andThen(ParallelCommandGroup(
        setElbow(ElbowState.UP),
        setTelescope(TelescopeState.SPECIMEN),
        railUp(),
        skewUp(),
        wristHorizontal(),
        InstantCommand({ specimenToggle=false })
    ))

    fun clipSpecimen() = setTelescope(TelescopeState.CLIP).raceWith(WaitCommand(200))
//        .andThen(ParallelCommandGroup(
//        initCommand(),
//        setElbow(ElbowState.DOWN),
//        setTelescope(TelescopeState.IN)
//    ))

    fun toggleLowSpecimen() = ConditionalCommand(
        depositLowSpecimen(), clipLowSpecimen().andThen(getSpecimen())
    ) { specimenToggle }

    fun depositLowSpecimen() = closeClaw().andThen(ParallelCommandGroup(
        setTelescope(TelescopeState.IN),
        setElbow(ElbowState.LOWCHAMBER),
        skewMid(),
        railUp(),
        wristHorizontal(),
        InstantCommand({ specimenToggle=false })
    ))

    fun clipLowSpecimen() = setElbow(ElbowState.DOWN).alongWith(WaitCommand(500))
//    .andthen(parallelcommandgroup(
//        initcommand(),
//        settelescope(telescopestate.in)
//    ))
}