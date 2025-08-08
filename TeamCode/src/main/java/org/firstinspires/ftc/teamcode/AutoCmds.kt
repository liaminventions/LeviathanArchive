package org.firstinspires.ftc.teamcode

import com.acmerobotics.roadrunner.geometry.Pose2d
import com.arcrobotics.ftclib.command.ConditionalCommand
import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.EndEffectorState
import org.firstinspires.ftc.teamcode.states.HighLow
import org.firstinspires.ftc.teamcode.tuning.CmdsTuning
import org.firstinspires.ftc.teamcode.tuning.PoseTuning.gsPose
import org.firstinspires.ftc.teamcode.tuning.PoseTuning.rgsPose
import org.firstinspires.ftc.teamcode.util.rrGo
import org.firstinspires.ftc.teamcode.util.run
import org.firstinspires.ftc.teamcode.util.tSBuilder
import java.lang.Math.toRadians

class AutoCmds(val robot: Leviathan, val cmds: Commands, val traj: Trajectories) {
    val p = traj.config

    fun chamber(specimen: Int, highLow: HighLow) = ConditionalCommand(
        SequentialCommandGroup(
            cmds.depositSpecimen(HighLow.LOW).alongWith(rrGo(
                Pose2d(
                p.lowChamberPose.x + (specimen * p.specimenSpacing),
                    p.lcY+p.lcOffset, p.lowChamberPose.heading )
            )),
            rrGo(Pose2d(
                p.lowChamberPose.x + (specimen * p.specimenSpacing),
                p.lcY, p.lowChamberPose.heading )
            ),
            cmds.clipSpecimen(HighLow.LOW),
            cmds.openClaw()
        ),
        SequentialCommandGroup(
            cmds.depositSpecimen(HighLow.HIGH).alongWith(rrGo(
                Pose2d(
                p.chamberPose.x + (specimen * p.specimenSpacing),
                    p.chamberPose.y, p.chamberPose.heading )
            )),
            cmds.clipSpecimen(HighLow.HIGH),
            cmds.openClaw()
        )) { highLow == HighLow.LOW }

    fun getSpecimen() = SequentialCommandGroup(
        rrGo(rgsPose).alongWith(cmds.getSpecimen()),
        rrGo(gsPose),
        cmds.closeClaw(),
//        cmds.setElbow(ElbowState.LOWCHAMBER),
//        WaitCommand(500)
    )

    fun cycleSpecimen(specimen: Int, highLow: HighLow) = SequentialCommandGroup(
        getSpecimen(), 
        chamber(specimen, highLow)
    )

    fun parkLeft() = SequentialCommandGroup(
        cmds.setElbow(ElbowState.UP).alongWith(rrGo(Pose2d(p.startLeftX, p.startY-52.0, toRadians(180.0)))),
        WaitCommand(200),
        rrGo(Pose2d(p.startLeftX-18.0, p.startY-52.0, toRadians(180.0)))
    )

    fun parkRight() = ParallelCommandGroup(
        cmds.initCommand(), cmds.setElbow(ElbowState.DOWN),
        traj.parkRight()
    )

    fun basket(basket: HighLow) = SequentialCommandGroup(
        cmds.grab(),
        ParallelCommandGroup(
        cmds.gotoBasket(basket),
        traj.toBasket()
    ), cmds.placeInBasket(),
        WaitCommand(cmds.config.basketWaitMS
        ))

    fun getNextSample(sample: Int) = ConditionalCommand(
        (cmds.getDown().andThen(cmds.setSlide(robot.slide.config.getNextSamplePos)))
            .alongWith(traj.getNextSample(sample).run()).andThen(WaitCommand(CmdsTuning.grabSampWaitMS)),
        SequentialCommandGroup(
            cmds.getDown().alongWith(traj.getLastSample()),
            cmds.setSlide(robot.slide.config.getLastSamplePos).alongWith(cmds.setWrist(EndEffectorState.WristState.VERTICAL)).andThen(WaitCommand(CmdsTuning.grabSampWaitMS))
        )
    ) { sample != 3 }

    fun returnFromLastCycle() = SequentialCommandGroup(
        cmds.placeInBasket(),
        cmds.getDown().alongWith(tSBuilder{back(5.0).build()}.run()
        ))
}