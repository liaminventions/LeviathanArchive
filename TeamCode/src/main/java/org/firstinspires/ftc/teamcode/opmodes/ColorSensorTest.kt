package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.NormalizedRGBA
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance
import kotlin.math.round

@TeleOp(name = "Color Sensor Test")
class ColorSensorTest: TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var colors: NormalizedRGBA

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry)
        robot.init()
    }

    override fun cycle() {
        colors = robot.colorSensor.normalizedColors
        telemetry.addLine("rgb: $colors.red $colors.blue $colors.green")
        telemetry.update()
    }

    override fun runDuringInit() { }
}