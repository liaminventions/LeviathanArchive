package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.AutoCmds
import org.firstinspires.ftc.teamcode.AutoCmdsP2P
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.Traj
import org.firstinspires.ftc.teamcode.Trajectories
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.HighLow
import org.firstinspires.ftc.teamcode.states.OpModeType
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.tuning.PoseTuning

open class RightAutoRR(val alliance: Alliance, val highLow: HighLow, val side: Side = Side.RIGHT): TurtlesOpMode() {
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

        val config = PoseTuning

        commandScheduler.schedule(cmds.initPreloadCmd().alongWith(
            SequentialCommandGroup(
                aCmds.chamber(0, highLow),
                traj.pushRightSpikes(),
//                aCmds.getSpecimen(),
//                aCmds.chamber(-1, highLow),
                aCmds.cycleSpecimen(-1, highLow),
                aCmds.cycleSpecimen(-2, highLow),
                aCmds.cycleSpecimen(-3, highLow),
//                aCmds.cycleSpecimen(-4, highLow),
                aCmds.parkRight()
            )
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

@Autonomous(name = "RR RED 1+3 LOW SPEC RIGHT")
class RRRedRightAutoLow : RightAuto(Alliance.RED, HighLow.LOW)

@Autonomous(name = "RR BLUE 1+3 LOW SPEC RIGHT")
class RRBlueRightAutoLow : RightAuto(Alliance.BLUE, HighLow.LOW)

@Autonomous(name = "RR RED 1+3 HIGH SPEC RIGHT (untested)")
class RRRedRightAuto : RightAuto(Alliance.RED, HighLow.HIGH)

@Autonomous(name = "RR BLUE 1+3 HIGH SPEC RIGHT (untested)")
class RRBlueRightAuto : RightAuto(Alliance.BLUE, HighLow.HIGH)