package org.firstinspires.ftc.teamcode.opmodes

import com.acmerobotics.dashboard.config.Config
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.Traj
import org.firstinspires.ftc.teamcode.cmd.auto.goto
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.states.Alliance
import org.firstinspires.ftc.teamcode.states.OpModeType
import org.firstinspires.ftc.teamcode.states.Side
import org.firstinspires.ftc.teamcode.tuning.PoseTuning
import kotlin.math.PI

@Config
object GotoTestProps {
    @JvmField var x: Double = 0.0
    @JvmField var y: Double = 0.0
    @JvmField var h: Double = 0.0
}

//@Autonomous(name = "goto testing!!!", group = "testing")
@Autonomous(name = "Auto Test")
class GotoTest: TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var traj: Traj
    val config = PoseTuning

    companion object {
        val global = GotoTestProps
    }

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry, Alliance.RED, OpModeType.AUTO, Side.LEFT)
        robot.init()
        traj = Traj(robot, null, Side.LEFT)

        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(goto(Pose2D(config.startLeftX, config.startY-10, traj.initHeading), false))
        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT).whenPressed(goto(Pose2D(config.startLeftX-10, config.startY, traj.initHeading), false))
        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenPressed(goto(Pose2D(config.startLeftX,config.startY-10, PI), false))
        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(goto(Pose2D(config.startLeftX,config.startY,traj.initHeading), false))
    }

    override fun cycle() {
        telemetry.addData("x", robot.localizer.estimatedPosition.x)
        telemetry.addData("y", robot.localizer.estimatedPosition.y)
        telemetry.addData("h", robot.localizer.estimatedPosition.rotation.radians)

        telemetry.addData("tX", global.x)
        telemetry.addData("tY", global.y)
        telemetry.addData("tH", global.h)
    }

    override fun runDuringInit() {
//        TODO("Not yet implemented")
    }
}