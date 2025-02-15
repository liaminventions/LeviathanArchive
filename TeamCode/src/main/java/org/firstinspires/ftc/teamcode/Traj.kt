package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import org.firstinspires.ftc.teamcode.cmd.auto.goto
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.tuning.PoseTuning

object Traj {
    val config = PoseTuning

    fun park() = SequentialCommandGroup(
        goto(Pose2D(config.startLeftX, config.startY-50.0, config.startH+Math.toRadians(90.0)), false),
        WaitCommand(200),
        goto(Pose2D(config.startLeftX-10.0, config.startY-50.0, config.startH), false)
    )
}