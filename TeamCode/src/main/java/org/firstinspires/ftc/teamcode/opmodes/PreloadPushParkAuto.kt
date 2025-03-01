package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.Traj
import org.firstinspires.ftc.teamcode.cmd.auto.goto
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.EndEffectorState
import org.firstinspires.ftc.teamcode.states.OpModeType
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.tuning.PoseTuning
import java.lang.Math.toRadians

open class PreloadPushParkAuto(val alliance: Alliance, val side: Side): TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands
    lateinit var traj: Traj

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry, alliance, OpModeType.AUTO, side)
        robot.init()

        cmds = Commands(robot, driver, alliance)
        traj = Traj(robot, alliance, side)

        val config = PoseTuning

        fun go(target: Pose2D) = goto(target, false)

        commandScheduler.schedule(cmds.setElbow(ElbowState.DOWN).alongWith(
            SequentialCommandGroup(
                go(Pose2D(config.startLeftX+10.0, config.startY, config.startH)),
                go(config.startTurnPose),
                go(Pose2D(config.startTurnPose.x,config.startTurnPose.y,toRadians(-90.0))),
                go(config.readyPushPose),
                go(config.pushFirstSamplePose),
                go(config.readyPushFirstInNetPose),
                go(config.pushFirstInNetPose),
                go(config.readyPushSecondSamplePose),
                go(config.pushSecondSamplePose),
                go(config.readyPushFirstInNetPose),
                go(config.pushFirstInNetPose),
                go(config.pushSecondSamplePose),
                go(config.pushThirdSamplePose),
                go(config.pushFirstInNetPose),

//                goto(Pose2D(config.startLeftX+10.0, config.startY, config.startH), false),
//                WaitCommand(200),
//                goto(Pose2D(config.startLeftX, config.startY-15.0, config.startH+Math.toRadians(90.0)), false),
                cmds.setElbow(ElbowState.UP).alongWith(go(Pose2D(config.startLeftX, config.startY-52.0, toRadians(180.0)))),
                WaitCommand(200),
                go(Pose2D(config.startLeftX-18.0, config.startY-52.0, toRadians(180.0)))
            )
        ))
    }

    override fun cycle() {  }

    override fun runDuringInit() {
        if (gamepad1.left_bumper) {
            robot.endEffector.claw.set(EndEffectorState.ClawState.CLOSED)
        }
    }
}

@Autonomous(name = "RED 1+3 PUSH PARK LEFT")
class RedAutoPushLeft : PreloadPushParkAuto(Alliance.RED, Side.LEFT)

@Autonomous(name = "BLUE 1+3 PUSH PARK LEFT")
class BlueAutoPushLeft : PreloadPushParkAuto(Alliance.RED, Side.LEFT)

@Autonomous(name = "RED 1+3 PUSH PARK RIGHT")
class RedAutoPushRight : PreloadPushParkAuto(Alliance.RED, Side.RIGHT)

@Autonomous(name = "BLUE 1+3 PUSH PARK RIGHT")
class BlueAutoPushRight : PreloadPushParkAuto(Alliance.RED, Side.RIGHT)
