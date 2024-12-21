package org.firstinspires.ftc.teamcode.lib

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry
import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.qualcomm.robotcore.eventloop.opmode.OpMode
import org.firstinspires.ftc.teamcode.Leviathan

// Abstract Class
// a mix between an interface and a class

abstract class TurtlesOpMode: OpMode() {
    // gamepad1 = driver
    lateinit var driver: GamepadEx
    // gamepad2 = gunner
    lateinit var gunner: GamepadEx

    private var loopTime = 0.0

    abstract fun initialize()

    override fun init() {
        driver = GamepadEx(gamepad1)
        gunner = GamepadEx(gamepad2)

        CommandScheduler.getInstance().reset()
        this.telemetry = MultipleTelemetry(FtcDashboard.getInstance().telemetry, telemetry)

        initialize()
    }

    abstract fun cycle()

    override fun loop() {
        CommandScheduler.getInstance().run()

        Leviathan.instance.clearBulkCache()
        Leviathan.instance.read()

        cycle()

        Leviathan.instance.update()
        Leviathan.instance.write()

        val loop = System.nanoTime()
        telemetry.addData("hz (updates per/sec)", 1000000000 / (loop - loopTime))
        loopTime = loop.toDouble()

        telemetry.update()
    }
}