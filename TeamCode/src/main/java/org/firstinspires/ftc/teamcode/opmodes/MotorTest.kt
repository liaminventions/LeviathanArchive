package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.InstantCommand
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance

@TeleOp(name = "DT Motor Test", group = "Tuning")
class MotorTest(
    //private val alliance: Alliance? = null
): TurtlesOpMode() {
    lateinit var robot: Leviathan

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry, null, side = null)
//        robot.init()

        driver.getGamepadButton(TRIANGLE).whenPressed(InstantCommand({robot.drive.frontLeft.power=1.0;}))
        driver.getGamepadButton(TRIANGLE).whenReleased(InstantCommand({robot.drive.frontLeft.power=0.0;}))
        driver.getGamepadButton(CIRCLE).whenPressed(InstantCommand({robot.drive.frontRight.power=1.0;}))
        driver.getGamepadButton(CIRCLE).whenReleased(InstantCommand({robot.drive.frontRight.power=0.0;}))
        driver.getGamepadButton(SQUARE).whenPressed(InstantCommand({robot.drive.backLeft.power=1.0;}))
        driver.getGamepadButton(SQUARE).whenReleased(InstantCommand({robot.drive.backLeft.power=0.0;}))
        driver.getGamepadButton(CROSS).whenPressed(InstantCommand({robot.drive.backRight.power=1.0;}))
        driver.getGamepadButton(CROSS).whenReleased(InstantCommand({robot.drive.backRight.power=0.0;}))
    }

    override fun cycle() {
    }

    override fun runDuringInit() {
    }
}