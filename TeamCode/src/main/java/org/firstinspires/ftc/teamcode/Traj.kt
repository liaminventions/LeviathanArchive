package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import org.firstinspires.ftc.teamcode.Globals.startPose
import org.firstinspires.ftc.teamcode.cmd.auto.go
import org.firstinspires.ftc.teamcode.cmd.auto.goto
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.opmodes.GotoTestProps
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.tuning.PoseTuning
import java.lang.Math.toRadians

class Traj(val robot: Leviathan, val alliance: Alliance?, val side: Side?) {
    val config = PoseTuning
    val initHeading = config.startH

    init {
        startPose = when (side) {
            Side.LEFT -> Pose2D(config.startLeftX, config.startY, initHeading)
            Side.RIGHT -> Pose2D(config.startRightX, config.startY, initHeading)
            null -> Pose2D(0.0,0.0, if (alliance == Alliance.RED) 0.0 else Math.PI)
        }
        robot.otos.position = SparkFunOTOS.Pose2D(startPose.x, startPose.y, startPose.heading)
        GotoTestProps.x = startPose.x
        GotoTestProps.y = startPose.y
        GotoTestProps.h = startPose.heading
    }

    fun parkLeftOld() = SequentialCommandGroup(
        goto(Pose2D(config.startLeftX, config.startY-50.0, config.startH+Math.toRadians(90.0)), false),
        WaitCommand(200),
        goto(Pose2D(config.startLeftX-10.0, config.startY-50.0, config.startH), false)
    )

    fun pushRightSpikes() = SequentialCommandGroup(
        go(Pose2D(-35.0,45.0, toRadians(90.0))),
        go(Pose2D(-35.0,12.0, toRadians(90.0))),
        go(Pose2D(config.fSampleX,12.0, toRadians(90.0))),
        go(Pose2D(config.fSampleX,config.dPush+5, toRadians(90.0))),
        go(Pose2D(config.fSampleX,12.0, toRadians(90.0))),
        go(Pose2D(config.sSampleX,12.0, toRadians(90.0))),
        go(Pose2D(config.sSampleX, config.dPush, toRadians(90.0))),
        go(Pose2D(config.sSampleX,12.0, toRadians(90.0))),
        go(Pose2D(config.tSampleX, 12.0, toRadians(90.0))),
        go(Pose2D(config.tSampleX, config.dPush, toRadians(90.0)))
    )

    fun parkRight() = go(config.getSpecimenPose)
}