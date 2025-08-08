package org.firstinspires.ftc.teamcode.opmodes

import com.acmerobotics.roadrunner.geometry.Pose2d
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.AutoCmds
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.Trajectories
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.OpModeType
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.tuning.PoseTuning
import org.firstinspires.ftc.teamcode.tuning.PushTuning
import org.firstinspires.ftc.teamcode.util.run
import org.firstinspires.ftc.teamcode.util.tSBuilder
import java.lang.Math.toRadians

@Autonomous(name = "push left auto")
open class PushLeftAuto(val alliance: Alliance = Alliance.RED, val side: Side = Side.LEFT): TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands
    lateinit var aCmds: AutoCmds
    lateinit var traj: Trajectories

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry, alliance, OpModeType.AUTO, side)
        robot.init()

        cmds = Commands(robot, driver, alliance)
        traj = Trajectories(robot, alliance, side)
        aCmds = AutoCmds(robot, cmds, traj)

        val config = PushTuning

        commandScheduler.schedule(cmds.initPreloadCmd().alongWith(
            tSBuilder {
                lineToLinearHeading(config.startTurnPose)
                .turn(toRadians(-90.0))
                .lineToLinearHeading(config.readyPushPose)
                .lineToLinearHeading(config.pushFirstSamplePose)
                .lineToLinearHeading(config.readyPushFirstInNetPose)
                .lineToLinearHeading(config.pushFirstInNetPose)
                .lineToLinearHeading(config.readyPushSecondSamplePose)
                .lineToLinearHeading(config.pushSecondSamplePose)
                .lineToLinearHeading(config.pushInNetPose)
                .lineToLinearHeading(config.pushSecondSamplePose)
                .lineToLinearHeading(config.pushThirdSamplePose)
                .lineToLinearHeading(config.pushThirdInNetPose)
                .lineToLinearHeading(Pose2d(config.pushThirdInNetPose.x-22, config.startY-50.0, config.startH))
                .lineToLinearHeading(Pose2d(config.startLeftX-10.0, config.startY-50.0, config.startH))
                .build()
            }.run()
        ))
    }

    override fun cycle() {
        val poseEstimate = robot.odometry.poseEstimate
        telemetry.addData("x", poseEstimate.x)
        telemetry.addData("y", poseEstimate.y)
        telemetry.addData("h", poseEstimate.heading)
    }

    override fun runDuringInit() {
        super.preloadLoop()
    }
}
