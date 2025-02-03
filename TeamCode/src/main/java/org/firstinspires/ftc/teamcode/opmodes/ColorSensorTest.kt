package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DigitalChannel
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.util.BLColor

@TeleOp(name = "Color Sensor Test")
class ColorSensorTest: TurtlesOpMode() {
    lateinit var robot: Leviathan

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry)
        robot.init()
    }

    override fun cycle() {
        telemetry.addData("color", BLColor(robot.pin0,robot.pin1).color)
        telemetry.update()
    }

    override fun runDuringInit() { }
}