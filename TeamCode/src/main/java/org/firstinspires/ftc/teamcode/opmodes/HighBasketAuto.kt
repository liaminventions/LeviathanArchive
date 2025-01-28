package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.ParallelCommandGroup
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand
import com.arcrobotics.ftclib.command.WaitUntilCommand
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.builder.cmd
import org.firstinspires.ftc.teamcode.cmd.auto.goto
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.util.Alliance
import org.firstinspires.ftc.teamcode.util.EndEffectorState
import org.firstinspires.ftc.teamcode.util.OpModeType

open class HighBasketAuto(val alliance: Alliance): TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var commands: Commands

    fun parkCmd() = cmd {
        goto(Pose2D(22.0, -5.0, Math.toRadians(-45.0)), false)
    }

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry, alliance, OpModeType.AUTO)
        commands = Commands(robot, commandScheduler, driver, this)

        robot.init()
        commandScheduler.schedule(
            SequentialCommandGroup(
                // go to high basket with preload
                ParallelCommandGroup(
                    commands.gotoHighBasketCommand(),
                    SequentialCommandGroup(
                        parkCmd(),
                        WaitCommand(200)
                    )
                ),

                commands.getDownFromBasketCommand(),
                commands.initCommand(),
                goto(Pose2D(-32.0,-52.0,Math.toRadians(45.0)), false),
                WaitCommand(5000)
//                goto(Pose2D(0.0, -15.0, Math.toRadians(90.0)), false),
//                goto(Pose2D(0.0, -50.0, Math.toRadians(90.0)), false),
//                WaitCommand(200),
//                goto(Pose2D(-10.0, -50.0, Math.toRadians(0.0)), false),

            )
        )
    }

    override fun cycle() {
    }

    override fun runDuringInit() {
        if (gamepad1.left_bumper) {
            robot.endEffector.claw.set(EndEffectorState.ClawState.CLOSED)
        }
    }
}

@Autonomous(name = "RED 1+0 HB PARK")
class RedAutoHB(): PreloadParkAuto(Alliance.RED)


@Autonomous(name = "BLUE 1+0 HB PARK")
class BlueAutoHB(): PreloadParkAuto(Alliance.RED)