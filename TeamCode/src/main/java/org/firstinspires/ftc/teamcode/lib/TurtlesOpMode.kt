package org.firstinspires.ftc.teamcode.lib

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.canvas.Circle
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry
import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.OpMode
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.states.EndEffectorState

// Abstract Class
// a mix between an interface and a class

abstract class TurtlesOpMode: OpMode() {
    val wristChangeAmount = 0.01
    val telescopeChangeAmount = 0.5
    val adjamt = 0.01
    // gamepad1 = driver
    lateinit var driver: GamepadEx
    // gamepad2 = gunner
    lateinit var gunner: GamepadEx
    lateinit var commandScheduler: CommandScheduler

    private var loopTime = 0.0

    abstract fun initialize()

    override fun init() {
        driver = GamepadEx(gamepad1)
        gunner = GamepadEx(gamepad2)

        CommandScheduler.getInstance().reset()
        commandScheduler = CommandScheduler.getInstance()

        this.telemetry = MultipleTelemetry(FtcDashboard.getInstance().telemetry, telemetry)

        initialize()
    }

    abstract fun cycle()

    override fun loop() {
        Leviathan.instance.clearBulkCache()
        Leviathan.instance.read()

        commandScheduler.run()
        cycle()

        Leviathan.instance.update()
        Leviathan.instance.write()

        val loop = System.nanoTime()
        telemetry.addData("hz (updates per/sec)", 1000000000 / (loop - loopTime))
        loopTime = loop.toDouble()

        telemetry.update()
    }

    abstract fun runDuringInit()

    override fun init_loop() {
        Leviathan.instance.clearBulkCache()
        Leviathan.instance.read()
        Leviathan.instance.initLoop()
        Leviathan.instance.update()
        runDuringInit()
        Leviathan.instance.write()
        val loop = System.nanoTime()
        telemetry.addData("hz (updates per/sec)", 1000000000 / (loop - loopTime))
        loopTime = loop.toDouble()

        telemetry.update()

    }

    fun preloadLoop() {
        if (gamepad1.a) {
            Leviathan.instance.endEffector.claw.set(EndEffectorState.ClawState.CLOSED)
        }
        if (gamepad1.b) {
            Leviathan.instance.endEffector.claw.set(EndEffectorState.ClawState.OPEN)
        }
    }

    open fun done() {}

    override fun stop() {
        Leviathan.instance.reset()
        done()
    }

    companion object {
        val CROSS = GamepadKeys.Button.A
        val CIRCLE = GamepadKeys.Button.B
        val TRIANGLE = GamepadKeys.Button.Y
        val SQUARE = GamepadKeys.Button.X
    }
}