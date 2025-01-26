package org.firstinspires.ftc.teamcode.opmodes

import com.acmerobotics.dashboard.config.Config
import com.acmerobotics.roadrunner.Pose2d
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.cmd.auto.goto
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.util.Alliance
import org.firstinspires.ftc.teamcode.util.OpModeType

@Config
object GotoTestProps {
    @JvmField var x: Double = 0.0
    @JvmField var y: Double = 0.0
    @JvmField var h: Double = 0.0
}

@Autonomous(name = "goto testing!!!", group = "testing")
class GotoTest: TurtlesOpMode() {
    lateinit var leviathan: Leviathan

    companion object {
        val global = GotoTestProps
    }

    override fun initialize() {
        leviathan = Leviathan(hardwareMap, telemetry, Alliance.RED, OpModeType.AUTO)

        leviathan.init()

        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(goto(Pose2D(24.0, 0.0, 0.0), false))
        driver.getGamepadButton(GamepadKeys.Button.DPAD_RIGHT).whenPressed(goto(Pose2D(0.0, 24.0, 0.0), false))
        driver.getGamepadButton(GamepadKeys.Button.DPAD_LEFT).whenPressed(goto(Pose2D(0.0, 0.0, Math.PI), false))
        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(goto(Pose2D(0.0, 0.0, 0.0), false))
    }

    override fun cycle() {
        telemetry.addData("x", leviathan.localizer.estimatedPosition.x)
        telemetry.addData("y", leviathan.localizer.estimatedPosition.y)
        telemetry.addData("h", leviathan.localizer.estimatedPosition.rotation.radians)

        telemetry.addData("tX", global.x)
        telemetry.addData("tY", global.y)
        telemetry.addData("tH", global.h)
    }

    override fun runDuringInit() {
        TODO("Not yet implemented")
    }
}