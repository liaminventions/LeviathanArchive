package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.command.ConditionalCommand
import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import org.firstinspires.ftc.teamcode.cmd.auto.go
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.HighLow
import org.firstinspires.ftc.teamcode.tuning.PoseTuning.gsPose
import org.firstinspires.ftc.teamcode.tuning.PoseTuning.rgsPose
import java.lang.Math.toRadians

class AutoCmdsP2P(val robot: Leviathan, val cmds: Commands, val traj: Traj) {
    val p = traj.config

    fun chamber(specimen: Int, highLow: HighLow) = ConditionalCommand(
        SequentialCommandGroup(
            cmds.depositSpecimen(HighLow.LOW).alongWith(go(
                Pose2D(
                p.lowChamberPose.x + (specimen * p.specimenSpacing),
                    p.lcY+p.lcOffset, p.lowChamberPose.heading )
            )),
            go(Pose2D(
                p.lowChamberPose.x + (specimen * p.specimenSpacing),
                p.lcY, p.lowChamberPose.heading )
            ),
            cmds.clipSpecimen(HighLow.LOW),
            cmds.openClaw()
        ),
        SequentialCommandGroup(
            cmds.depositSpecimen(HighLow.HIGH).alongWith(go(
                Pose2D(
                p.chamberPose.x + (specimen * p.specimenSpacing),
                    p.chamberPose.y, p.chamberPose.heading )
            )),
            cmds.clipSpecimen(HighLow.HIGH),
            cmds.openClaw()
        )) { highLow == HighLow.LOW }

    fun getSpecimen() = SequentialCommandGroup(
        go(rgsPose()).alongWith(cmds.getSpecimen()),
        go(gsPose()),
        cmds.closeClaw(),
        cmds.setElbow(ElbowState.LOWCHAMBER),
        WaitCommand(500)
    )

    fun cycleSpecimen(specimen: Int, highLow: HighLow) = SequentialCommandGroup(
        getSpecimen(), 
        chamber(specimen, highLow)
    )

    fun parkLeft() = SequentialCommandGroup(
        cmds.setElbow(ElbowState.UP).alongWith(go(Pose2D(p.startLeftX, p.startY-52.0, toRadians(180.0)))),
        WaitCommand(200),
        go(Pose2D(p.startLeftX-18.0, p.startY-52.0, toRadians(180.0)))
    )

    fun parkRight() = ParallelCommandGroup(
        cmds.initCommand(), cmds.setElbow(ElbowState.DOWN),
        traj.parkRight()
    )
}