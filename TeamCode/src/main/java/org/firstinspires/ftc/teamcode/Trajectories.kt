package org.firstinspires.ftc.teamcode

import com.acmerobotics.roadrunner.geometry.Pose2d
import com.acmerobotics.roadrunner.geometry.Vector2d
import com.acmerobotics.roadrunner.trajectory.Trajectory
import org.firstinspires.ftc.teamcode.math.normalizeAngle
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.trajectorysequence.TrajectorySequence
import org.firstinspires.ftc.teamcode.tuning.PoseTuning
import org.firstinspires.ftc.teamcode.util.rrGo
import org.firstinspires.ftc.teamcode.util.run
import org.firstinspires.ftc.teamcode.util.tSBuilder
import org.firstinspires.ftc.teamcode.util.toRadians
import org.firstinspires.ftc.teamcode.util.trajSeqBuilder
import java.lang.Math.toRadians

// rr version of traj
class Trajectories(val robot: Leviathan, val alliance: Alliance?, val side: Side?) {
    val config = PoseTuning
    val initPose: Pose2d

    init {
        initPose = when (side) {
            Side.LEFT -> Pose2d(config.startLeftX, config.startY, config.startH)
            Side.RIGHT -> Pose2d(config.startRightX, config.startY, config.startH)
            null -> PoseStorage.pose
        }
        robot.odometry.poseEstimate = initPose
    }

    fun parkRight() = rrGo(config.gsPose)

    fun pushRightSpikes() = tSBuilder {
        splineTo(Vector2d(-22.0,45.0),toRadians(180.0))
        .splineTo(Vector2d(-35.0,34.0),toRadians(-90.0))
        .lineToConstantHeading(Vector2d(-35.0,22.0))
        .splineToConstantHeading(Vector2d(config.fSampleX,12.0),toRadians(90.0))
        .waitSeconds(0.0)
        .lineToConstantHeading(Vector2d(config.fSampleX,config.dPush))
        .lineToConstantHeading(Vector2d(config.fSampleX,12.0))
        .splineToConstantHeading(Vector2d(config.fSampleX-config.ss,12.0),toRadians(-270.0))
        .lineToConstantHeading(Vector2d(config.fSampleX-config.ss,config.dPush))
        .lineToConstantHeading(Vector2d(config.fSampleX-config.ss,12.0))
        .splineToConstantHeading(Vector2d(config.fSampleX-config.ss*2.0,12.0),toRadians(-270.0))
        .lineToConstantHeading(Vector2d(config.fSampleX-config.ss*2.0,config.dPush))
        .build()
    }.run()

    fun toBasket() = rrGo(config.highbasketPose())

    fun getNextSample(sample: Int): ((Pose2d) -> TrajectorySequence) = { x -> val space = config.ss*(sample-1); trajSeqBuilder(x)
        .lineToSplineHeading(
            Pose2d(
            config.fsX+space, config.fsY, config.fsH.toRadians().normalizeAngle()
        ))
        .build()
    }

    fun getLastSample() = rrGo(config.lastSamplePose())
}