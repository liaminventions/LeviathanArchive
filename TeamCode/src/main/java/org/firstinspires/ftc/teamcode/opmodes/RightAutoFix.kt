package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.AutoCmds
import org.firstinspires.ftc.teamcode.AutoCmdsP2P
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.Globals.instant
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.Traj
import org.firstinspires.ftc.teamcode.Trajectories
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.HighLow
import org.firstinspires.ftc.teamcode.states.OpModeType
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.tuning.PoseTuning

@Autonomous(name = "simple right auto")
class RightAutoFix(
    val alliance: Alliance = Alliance.RED,
    val highLow: HighLow=HighLow.HIGH,
    val side: Side = Side.RIGHT)
    : TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry, alliance, OpModeType.AUTO, side)
        robot.init()

        cmds = Commands(robot, driver, alliance)
//        traj = Trajectories(robot, alliance, side)
//        aCmds = AutoCmds(robot, cmds, traj)

        val config = PoseTuning

        commandScheduler.schedule(cmds.preloadInit2().andThen(
            SequentialCommandGroup(
                cmds.depositSpecimen(HighLow.HIGH).alongWith(
                    InstantCommand({
                        robot.frontLeft.power = cmds.config.right
                        robot.frontRight.power = cmds.config.right
                        robot.backLeft.power = cmds.config.right
                        robot.backRight.power = cmds.config.right
                    })
                ),
                WaitCommand(cmds.config.rightWait),
                InstantCommand({
                    robot.frontLeft.power = 0.0
                    robot.frontRight.power = 0.0
                    robot.backLeft.power = 0.0
                    robot.backRight.power = 0.0
                }),
                cmds.clipSpecimen(HighLow.HIGH),
                cmds.intake()
            )
        ))

    }

    override fun cycle() {
    }

    override fun runDuringInit() {
        super.preloadLoop()
    }
}