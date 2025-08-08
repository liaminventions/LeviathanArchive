package org.firstinspires.ftc.teamcode

import com.acmerobotics.roadrunner.geometry.Pose2d
import com.acmerobotics.roadrunner.trajectory.Trajectory
import com.arcrobotics.ftclib.command.CommandBase
import com.arcrobotics.ftclib.command.ConditionalCommand
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.RepeatCommand
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import kotlinx.coroutines.delay
import org.firstinspires.ftc.teamcode.Globals.instant
import org.firstinspires.ftc.teamcode.Globals.noop
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.EndEffectorState.ClawState
import org.firstinspires.ftc.teamcode.states.EndEffectorState.SkewState
import org.firstinspires.ftc.teamcode.states.EndEffectorState.RailState
import org.firstinspires.ftc.teamcode.states.EndEffectorState.WristState
import org.firstinspires.ftc.teamcode.states.HighLow
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.states.SlideState
import org.firstinspires.ftc.teamcode.subsystems.Climb
import org.firstinspires.ftc.teamcode.trajectorysequence.TrajectorySequence
import org.firstinspires.ftc.teamcode.tuning.CmdsTuning
import org.firstinspires.ftc.teamcode.tuning.ElbowTuning
import org.firstinspires.ftc.teamcode.tuning.PoseTuning
import org.firstinspires.ftc.teamcode.tuning.SlideTuning
import org.firstinspires.ftc.teamcode.util.DelayedCmd

class Commands(
    private val robot: Leviathan,
    private val driver: GamepadEx,
    private val alliance: Alliance? = null,
    private val side: Side? = null
) {
    val config = CmdsTuning

    var intakeSuccess = true

    val elbow = robot.elbow
    val ee = robot.endEffector
    val slide = robot.slide

    // basic cmds

    fun setElbow(position: Double) = elbow.setCmd(position)
    fun setElbow(preset: ElbowState) = elbow.setCmd(preset)

    fun openClaw() = DelayedCmd({
        ee.claw.set(ClawState.OPEN)
        hasSample = false
    }, ee.config.clawToggleTime)

    fun closeClaw() = DelayedCmd({
        ee.claw.set(ClawState.CLOSED)
        hasSample = true
    }, ee.config.clawToggleTime)

    fun setRail(position: Double) = DelayedCmd({
        ee.rail.set(position)
    }, ee.config.railToggleTime)

    fun setRail(linearState: RailState) = DelayedCmd({
        ee.rail.set(linearState)
    }, ee.config.railToggleTime)

    fun setWrist(state: WristState) = DelayedCmd({
        ee.wrist.set(state)
    }, ee.config.wristToggleTime)

    fun setSkew(state: SkewState) = DelayedCmd({
        ee.skew.set(state)
    }, ee.config.skewToggleTime)

    fun railUp() = setRail(RailState.UP)
    fun railDown() = setRail(RailState.DOWN)
    fun wristHorizontal() = setWrist(WristState.HORIZONTAL)
    fun wristVertical() = setWrist(WristState.VERTICAL)
    fun skewDown() = setSkew(SkewState.DOWN)
    fun skewMid() = setSkew(SkewState.MID)
    fun skewUp() = setSkew(SkewState.UP)
    fun skewSpecimen() = setSkew(SkewState.SPECIMEN)

    fun setSlide(position: Double) = slide.setCmd(position)
    fun setSlide(preset: SlideState) = slide.setCmd(preset)
    fun setSlide(basket: HighLow) =
        ConditionalCommand(
            setSlide(SlideState.HIGH),
            setSlide(SlideState.LOW)
        ) { basket == HighLow.HIGH }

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

    // init

    fun initCommand() = robot.endEffector.ready()

    fun initPreloadCmd() = ParallelCommandGroup(
//        setElbow(ElbowState.SPECIMEN),
        railUp(),
        closeClaw(),
//        robot.endEffector.diff.setCmd(SkewState.UP,EndEffectorState.WristState.HORIZONTAL),
//        skewMid(),
        skewDown(),
        wristHorizontal()
    ) //.alongWith(WaitCommand(1000))

    fun preloadInit2() = ParallelCommandGroup(
//        setElbow(ElbowState.SPECIMEN),
        railUp(),
        closeClaw(),
//        robot.endEffector.diff.setCmd(SkewState.UP,EndEffectorState.WristState.HORIZONTAL),
//        skewMid(),
        skewUp(),
        wristHorizontal()
    ) //.alongWith(WaitCommand(1000))

    fun preloadInit() = ParallelCommandGroup(
        closeClaw(),
        railUp(),
        skewDown(),
        wristHorizontal()
    )

    // cmds

    var atBasket = false
    var hasSample = false

    fun telescopeAdjustCommand(
        scale: Double
    ) = RepeatCommand(InstantCommand({
        val vector =
            driver.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) - SlideTuning.TelescopeRetractMult * driver.getTrigger(
                GamepadKeys.Trigger.LEFT_TRIGGER
            )
        robot.slide.adjust(vector * scale)
    }, robot.slide))

    fun hangLift() = InstantCommand({ robot.climb.state = Climb.State.LIFTING }, robot.climb).perpetually()
    fun hangRetract() = InstantCommand({ robot.climb.state = Climb.State.RETRACTING }, robot.climb).perpetually()

    fun gotoBasket(basket: HighLow) =
        SequentialCommandGroup(
        ParallelCommandGroup(
            skewMid(),
            closeClaw(),
//            railDown(),
            railUp(),
            wristHorizontal()
        ),
        setElbow(ElbowState.UP),
        setSlide(basket),
        instant { atBasket = true }
    )

    /**
     * drop sample in basket (ee only)
     */
    fun placeInBasket() = skewUp().andThen(openClaw())

    /**
     * get down from basket after placing
     */
    fun getDown() = SequentialCommandGroup(
        ParallelCommandGroup(
            skewDown(),
            railDown(),
            setSlide(SlideState.IN),
        ),
        instant { atBasket = false; hasSample = false },
        setElbow(ElbowState.DOWN).alongWith(railUp()),
        idle()
    )

    /**
     * place in basket then come down
     */
    fun getDownFromBasket() = placeInBasket().andThen(WaitCommand(config.basketWaitMS)).andThen(getDown())

    fun toggleBasket(basket: HighLow) =
        ConditionalCommand(
            ConditionalCommand(
                getBackFromSub().andThen(gotoBasket(basket)).andThen(instant{getBack=false}),
                gotoBasket(basket).andThen(instant{getBack=true})
            ) { getBack },  
            getDownFromBasket()
        ) { !atBasket }

    // intake

    var getBack = false

    fun toggleIntake() = ConditionalCommand(
        getBackFromSub(), intake()
    ) { getBack }

    fun hozSafe(): Boolean {
        return robot.elbow.pid.position < ElbowTuning.clawtranspos && !atBasket
    }

    fun idle() = railUp().alongWith(skewDown())

    fun intake() = ConditionalCommand(
        noop(), ConditionalCommand(
            SequentialCommandGroup(
                instant{ specimenToggle=false },
                setSlide(SlideState.IN),
                setElbow(ElbowState.DOWN),
                idle()
            ), idle()
        ) { !hozSafe() }.andThen(instant{ getBack = true })
    ) { atBasket }

    fun getBackFromSub() = ParallelCommandGroup(
        skewUp(),
        railUp(),
        setSlide(SlideState.IN),
//        instant{hasSample=false}
        instant{getBack=false}
    )

    fun toggleClaw() = ConditionalCommand(
        ConditionalCommand(
            letGo(), openClaw()
        ) { hozSafe() },
        ConditionalCommand(
            grab(), closeClaw()
        ) { hozSafe() }
    ) { hasSample }

    fun grab() = railDown().andThen(closeClaw())
    fun letGo() = openClaw().alongWith(railUp())

    // specimen stuff
    var specimenToggle = true
    var getSpec = true

    fun getSpecimen() = ParallelCommandGroup(
        openClaw(),
        railUp(),
        skewSpecimen(),
        wristHorizontal(),
        setElbow(ElbowState.SPECIMEN),
        setSlide(SlideState.SPECIMEN),
        InstantCommand({ specimenToggle = true })
    )

    fun toggleSpecimen(highLow: HighLow) = ConditionalCommand(
        getSpecimen().alongWith(instant{ getSpec=false }),
        ConditionalCommand(
            ConditionalCommand(
                depositSpecimen(HighLow.HIGH), clipSpecimen(HighLow.HIGH).andThen(getSpecimen())
            ) { specimenToggle },
            ConditionalCommand(
                depositSpecimen(HighLow.LOW), clipSpecimen(HighLow.LOW).andThen(getSpecimen())
            ) { specimenToggle }
        ) { highLow == HighLow.HIGH }
    ) { getSpec }

    fun depositSpecimen(highLow: HighLow) = ConditionalCommand(
        closeClaw().andThen(WaitCommand(config.grabSpecWaitMS)).andThen(
            ParallelCommandGroup(
                setElbow(ElbowState.UP),
                setSlide(SlideState.HIGHCHAMBER),
                railUp(),
                wristHorizontal(),
                InstantCommand({ specimenToggle = false })
            ).andThen(skewUp())
        ),
        closeClaw().andThen(WaitCommand(config.grabSpecWaitMS)).andThen(
            ParallelCommandGroup(
                setSlide(SlideState.IN),
                setElbow(ElbowState.LOWCHAMBER),
                skewMid(),
                railUp(),
                wristHorizontal(),
                InstantCommand({ specimenToggle = false })
            )
        )
    ) { highLow == HighLow.HIGH }

//    fun descoreHighSpec()

    fun clipSpecimen(highLow: HighLow) = ConditionalCommand(
        setSlide(SlideState.CLIP).raceWith(WaitCommand(PoseTuning.highSpecRaceMS)),
        setElbow(ElbowState.DOWN).alongWith(WaitCommand(PoseTuning.lowSpecRaceMS))
    ) { highLow == HighLow.HIGH }

    // intake control stuff

//    fun updateColor() = InstantCommand({ color = BLColor(robot.pin0,robot.pin1).color })

//    fun rightColor(): Boolean =
//        when(alliance) {
//            Alliance.RED -> color != BLColor.Color.BLUE
//            Alliance.BLUE -> color != BLColor.Color.RED
//            null -> true
//        }

//    fun runIntake() = ConditionalCommand(
//            intake(), grabFromSub()
//    ) { intakeSuccess }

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
//    fun grabFromSub() = SequentialCommandGroup(
//        InstantCommand({ clawHasSample=false }),
//        ParallelCommandGroup(
//            closeClaw(),
//            ParallelRaceGroup(
//                waitClaw(),
//                WaitCommand(EndEffectorTuning.clawToggleTime).andThen(InstantCommand({ clawHasSample=true }))
//            ),
//        ),
//        grab(),
//        getBackFromSub()
//        updateColor(),
//        ConditionalCommand(
//            getBackFromSub().andThen(InstantCommand({ intakeSuccess=true })),
//            intakeReady().andThen(InstantCommand({ intakeSuccess=false }))
//        ) { (if(colorSensorEnabled) color != BLColor.Color.NONE && rightColor() else true) } // && clawHasSample }
//    )

    // old cmds

    fun travelCommand() = InstantCommand({
        robot.elbow.set(ElbowState.READY)
//        robot.telescope.set(TelescopeState.IN)
    }, robot.elbow)

    fun intakeCommand() = InstantCommand(
        {
            robot.endEffector.skew.set(SkewState.UP)
            robot.endEffector.rail.set(RailState.UP)
            robot.elbow.set(ElbowState.DOWN)
            //    robot.telescope.set(TelescopeState.INTAKE)
            //    robot.telescope.wait()
            //robot.telescope.wait(target = TelescopeIntakePosition)
            robot.endEffector.skew.set(SkewState.DOWN)
        }, robot.endEffector, robot.elbow //,robot.telescope)
    )

    fun grabCommand() = InstantCommand(
        {
            robot.endEffector.apply {
                skew.set(SkewState.DOWN)
                //pivot.wait()
                claw.set(ClawState.CLOSED)
                //claw.wait()
                skew.set(SkewState.UP)
            }
            //    robot.telescope.set(TelescopeState.IN)
            //    robot.telescope.wait(target = TelescopeIntakePosition)
        }, robot.endEffector//,robot.telescope)
    )

    // rr stuffs
    //

    class FollowTrajectorySequence(val trajectorySequence: TrajectorySequence) :
        CommandBase() {
        private val robot: Leviathan = Leviathan.instance

        override fun initialize() {
            robot.odometry.followTrajectorySequenceAsync(trajectorySequence)
        }

        override fun execute() {
            robot.odometry.update()
        }

        override fun end(interrupted: Boolean) {
            val robot = Leviathan.instance
            robot.frontLeft.power=0.0
            robot.frontRight.power=0.0
            robot.backLeft.power=0.0
            robot.backRight.power=0.0
        }

        override fun isFinished(): Boolean {
            return !robot.odometry.isBusy
        }
    }

    class FollowTrajectory(val trajectory: Trajectory) :
        CommandBase() {
        private val robot: Leviathan = Leviathan.instance

        override fun initialize() {
            robot.odometry.followTrajectoryAsync(trajectory)
        }

        override fun execute() {
            robot.odometry.update()
        }

        override fun end(interrupted: Boolean) {
            val robot = Leviathan.instance
            robot.frontLeft.power=0.0
            robot.frontRight.power=0.0
            robot.backLeft.power=0.0
            robot.backRight.power=0.0
        }

        override fun isFinished(): Boolean {
            return !robot.odometry.isBusy
        }
    }

    class Run(val traj: (Pose2d) -> TrajectorySequence): CommandBase() {
        private lateinit var innerCommand: FollowTrajectorySequence

        override fun initialize() {
            // Get the current pose at the moment the command is initialized.
            val currentPose = Leviathan.instance.odometry.poseEstimate
            // Build the trajectory using the lambda.
            val trajectorySequence = traj(currentPose)
            // Create the inner command with the freshly built trajectory.
            innerCommand = FollowTrajectorySequence(trajectorySequence)
            innerCommand.initialize()
        }

        override fun execute() {
            innerCommand.execute()
        }

        override fun end(interrupted: Boolean) {
//            val robot = Leviathan.instance
//            robot.frontLeft.power=0.0
//            robot.frontRight.power=0.0
//            robot.backLeft.power=0.0
//            robot.backRight.power=0.0
            innerCommand.end(interrupted)
        }

        override fun isFinished(): Boolean {
            return innerCommand.isFinished()
        }
    }

    class RunTraj(val traj: (Pose2d) -> Trajectory): CommandBase() {
        private lateinit var innerCommand: FollowTrajectory

        override fun initialize() {
            // Get the current pose at the moment the command is initialized.
            val currentPose = Leviathan.instance.odometry.poseEstimate
            // Build the trajectory using the lambda.
            val trajectory = traj(currentPose)
            // Create the inner command with the freshly built trajectory.
            innerCommand = FollowTrajectory(trajectory)
            innerCommand.initialize()
        }

        override fun execute() {
            innerCommand.execute()
        }

        override fun end(interrupted: Boolean) {
//            val robot = Leviathan.instance
//            robot.frontLeft.power=0.0
//            robot.frontRight.power=0.0
//            robot.backLeft.power=0.0
//            robot.backRight.power=0.0
            innerCommand.end(interrupted)
        }

        override fun isFinished(): Boolean {
            return innerCommand.isFinished()
        }
    }

}