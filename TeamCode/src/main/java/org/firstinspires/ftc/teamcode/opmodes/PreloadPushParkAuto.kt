package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.Traj
import org.firstinspires.ftc.teamcode.cmd.auto.goto
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.EndEffectorState
import org.firstinspires.ftc.teamcode.states.OpModeType
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.tuning.PoseTuning

open class PreloadPushParkAuto(val alliance: Alliance, val side: Side): TurtlesOpMode() {
    lateinit var robot: Leviathan

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry, alliance, OpModeType.AUTO, side)
        val config = PoseTuning
        val traj = Traj

        robot.init()

        commandScheduler.schedule(
            SequentialCommandGroup(
                goto(Pose2D(config.startLeftX+10.0, config.startY, config.startH), false),
                WaitCommand(200),
                goto(Pose2D(config.startLeftX, config.startY-15.0, config.startH+Math.toRadians(90.0)), false),
                traj.park()
            )
        )
    }

    override fun cycle() {  }

    override fun runDuringInit() {
        if (gamepad1.left_bumper) {
            robot.endEffector.claw.set(EndEffectorState.ClawState.CLOSED)
        }
    }
}

@Autonomous(name = "RED 1+3 PUSH PARK LEFT")
class RedAutoPushLeft : PreloadParkAuto(Alliance.RED, Side.LEFT)

@Autonomous(name = "BLUE 1+3 PUSH PARK LEFT")
class BlueAutoPushLeft : PreloadParkAuto(Alliance.RED, Side.LEFT)

@Autonomous(name = "RED 1+3 PUSH PARK RIGHT")
class RedAutoPushRight : PreloadParkAuto(Alliance.RED, Side.RIGHT)

@Autonomous(name = "BLUE 1+3 PUSH PARK RIGHT")
class BlueAutoPushRight : PreloadParkAuto(Alliance.RED, Side.RIGHT)
