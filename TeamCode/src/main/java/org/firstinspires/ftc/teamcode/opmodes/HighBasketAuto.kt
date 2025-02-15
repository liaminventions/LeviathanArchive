package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.Traj
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.cmd.auto.goto
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.EndEffectorState
import org.firstinspires.ftc.teamcode.states.OpModeType
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.states.TelescopeState
import org.firstinspires.ftc.teamcode.tuning.PoseTuning

open class HighBasketAuto(val alliance: Alliance, val side: Side): TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands
    val traj = Traj

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry, alliance, side, OpModeType.AUTO)
        cmds = Commands(robot, commandScheduler, driver, this, alliance)
        val config = PoseTuning

        fun goBasket() = cmds.gotoHighBasketCommand().alongWith(SequentialCommandGroup(
            goto(config.highbasketPose, false),
            WaitCommand(200)
        ))

        fun placeInBasket() = SequentialCommandGroup(
            cmds.skewUp(),
            cmds.openClaw(),
        )

        fun getDown(target: Pose2D) = SequentialCommandGroup(
            placeInBasket(),
            SequentialCommandGroup(
                ParallelCommandGroup(
                    cmds.skewDown(),
                    cmds.setTelescope(TelescopeState.IN)
                ),
                ParallelCommandGroup(
                    cmds.initCommand(),
                    cmds.setElbow(ElbowState.DOWN)
            )).alongWith(goto(target, false))
        )

        fun parkFromBasket() = SequentialCommandGroup(
            placeInBasket(),
            ParallelCommandGroup(
                cmds.skewDown(),
                cmds.setTelescope(TelescopeState.IN),
                traj.park()
            )
        )

        robot.init()
        commandScheduler.schedule(
            cmds.preloadInit().andThen(
            SequentialCommandGroup(
                // go to high basket with preload
                goBasket(),
                getDown(config.firstSamplePose),
                cmds.grab(),
                goBasket(),
                getDown(config.firstSamplePose),
                parkFromBasket()
            )
        ))
    }

    override fun cycle() {
    }

    override fun runDuringInit() {
        if (gamepad1.left_bumper) {
            robot.endEffector.claw.set(EndEffectorState.ClawState.CLOSED)
        }
    }
}

@Autonomous(name = "RED 1+1 LEFT)")
class HBRedAutoLeft : PreloadParkAuto(Alliance.RED, Side.LEFT)

@Autonomous(name = "BLUE 1+1 LEFT")
class HBBlueAutoLeft : PreloadParkAuto(Alliance.RED, Side.LEFT)

@Autonomous(name = "RED 1+1 RIGHT")
class HBRedAutoRight : PreloadParkAuto(Alliance.RED, Side.RIGHT)

@Autonomous(name = "BLUE 1+1 RIGHT")
class HBBlueAutoRight : PreloadParkAuto(Alliance.RED, Side.RIGHT)
