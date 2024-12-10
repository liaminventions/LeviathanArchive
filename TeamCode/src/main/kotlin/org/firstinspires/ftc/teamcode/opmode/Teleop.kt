package org.firstinspires.ftc.teamcode.opmode

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import net.unnamedrobotics.lib.command.forever
import net.unnamedrobotics.lib.opmode.DSLOpModeEx
import org.firstinspires.ftc.teamcode.Leviathan

@TeleOp(name = "Teleop")
class Teleop: DSLOpModeEx(true, {
    val robot = Leviathan(hardwareManager,hardwareMap)
    robot.init()

    val dt = robot.dt

    + forever {
        val vector = driver.leftStick.position
        val turn = driver.rightStick.xAxis
        telemetry.addData("heading:",robot.heading());
        telemetry.update()
        dt.drive(vector,turn)
        true
    }
})