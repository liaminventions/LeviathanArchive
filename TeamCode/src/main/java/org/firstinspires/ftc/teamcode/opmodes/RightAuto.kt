package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.AutoCmds
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.Traj
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.ElbowState
import org.firstinspires.ftc.teamcode.states.EndEffectorState
import org.firstinspires.ftc.teamcode.states.HighLow
import org.firstinspires.ftc.teamcode.states.OpModeType
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.tuning.PoseTuning

open class RightAuto(val alliance: Alliance, val highLow: HighLow, val side: Side = Side.RIGHT): TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands
    lateinit var aCmds: AutoCmds
    lateinit var traj: Traj

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry, alliance, OpModeType.AUTO, side)
        robot.init()

        cmds = Commands(robot, driver, alliance)
        traj = Traj(robot, alliance, side)
        aCmds = AutoCmds(robot, cmds, traj)

        val config = PoseTuning

        commandScheduler.schedule(cmds.setElbow(ElbowState.MID).alongWith(
            SequentialCommandGroup(
                aCmds.chamber(0, highLow),
                traj.pushRightSpikes(),
                aCmds.getSpecimen(),
                aCmds.chamber(-1, highLow),
                aCmds.cycleSpecimen(-2, highLow),
                aCmds.cycleSpecimen(-3, highLow),
                aCmds.cycleSpecimen(-4, highLow),
                aCmds.parkRight()
            )
        ))
    }

    override fun cycle() {
    }

    override fun runDuringInit() {
        if (gamepad1.left_bumper) {
            robot.endEffector.claw.set(EndEffectorState.ClawState.CLOSED)
        }
    }
}

@Autonomous(name = "RED 1+4 LOW SPEC RIGHT")
class RedRightAutoLow : RightAuto(Alliance.RED, HighLow.LOW)

@Autonomous(name = "BLUE 1+4 LOW SPEC RIGHT")
class BlueRightAutoLow : RightAuto(Alliance.BLUE, HighLow.LOW)

@Autonomous(name = "RED 1+4 HIGH SPEC RIGHT (untested)")
class RedRightAuto : RightAuto(Alliance.RED, HighLow.HIGH)

@Autonomous(name = "BLUE 1+4 HIGH SPEC RIGHT (untested)")
class BlueRightAuto : RightAuto(Alliance.BLUE, HighLow.HIGH)