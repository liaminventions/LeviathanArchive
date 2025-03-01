package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import edu.wpi.first.math.geometry.Pose2d
import edu.wpi.first.math.geometry.Rotation2d
import org.firstinspires.ftc.teamcode.Globals.startPose
import org.firstinspires.ftc.teamcode.cmd.auto.goto
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.opmodes.GotoTestProps
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.tuning.PoseTuning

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

    fun park() = SequentialCommandGroup(
        goto(Pose2D(config.startLeftX, config.startY-50.0, config.startH+Math.toRadians(90.0)), false),
        WaitCommand(200),
        goto(Pose2D(config.startLeftX-10.0, config.startY-50.0, config.startH), false)
    )

//    fun pushSpecimensFromChamber() = TrajectorySequence
}