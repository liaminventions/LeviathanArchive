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
import org.firstinspires.ftc.teamcode.util.run
import org.firstinspires.ftc.teamcode.util.tSBuilder

open class LeftAutoRR(val alliance: Alliance, val highLow: HighLow, val side: Side = Side.LEFT): TurtlesOpMode() {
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
                aCmds.basket(HighLow.HIGH),
                aCmds.getNextSample(1),
                aCmds.basket(HighLow.HIGH),
                aCmds.getNextSample(2),
                aCmds.basket(HighLow.HIGH),
                aCmds.getNextSample(3),
                aCmds.basket(HighLow.HIGH),
                aCmds.returnFromLastCycle() // temp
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
@Autonomous(name = "auto left low basket red")
class RRRedLeftAutoLow : LeftAutoRR(Alliance.RED, HighLow.LOW)

@Autonomous(name = "auto left low basket blue")
class RRBlueLeftAutoLow : LeftAutoRR(Alliance.BLUE, HighLow.LOW)

@Autonomous(name = "auto left high basket red")
class RRRedLeftAuto : LeftAutoRR(Alliance.RED, HighLow.HIGH)

@Autonomous(name = "auto left high basket blue")
class RRBlueLeftAuto : LeftAutoRR(Alliance.BLUE, HighLow.HIGH)
