package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DigitalChannel
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode

@TeleOp(name = "Color Sensor Test")
class ColorSensorTest: TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var pin0: DigitalChannel
    lateinit var pin1: DigitalChannel

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry)
        robot.init()
        pin0 = hardwareMap.digitalChannel.get("digital0")
        pin1 = hardwareMap.digitalChannel.get("digital1")
    }

    override fun cycle() {
        val color = when(pin0.state) {
            true -> if (pin1.state) "yellow" else "blue"
            false -> if (pin1.state) "red" else null
        }
        telemetry.addData("color", color)
        telemetry.update() 
    }

    override fun runDuringInit() { }
}