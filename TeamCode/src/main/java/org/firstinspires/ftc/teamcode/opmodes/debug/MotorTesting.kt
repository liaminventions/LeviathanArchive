package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.InstantCommand
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.Vector2D.Extensions.left_stick_vector
import org.firstinspires.ftc.teamcode.subsystem.MecanumDrive

@TeleOp(name = "DriveMotorTesting", group = "testing")
class MotorTesting: TurtlesOpMode() {
    lateinit var robot: Leviathan


    override fun initialize() {
        robot = Leviathan(
            hardwareMap,
            telemetry
        )

        robot.init()

        driver.getGamepadButton(SQUARE).toggleWhenPressed(
            InstantCommand({
                robot.frontLeft.power = 1.0
            }),
            InstantCommand({
                robot.frontLeft.power = 0.0
            })
        )

        driver.getGamepadButton(TRIANGLE).toggleWhenPressed(
            InstantCommand({
                robot.frontRight.power = 1.0
            }),
            InstantCommand({
                robot.frontRight.power = 0.0
            })
        )

        driver.getGamepadButton(CIRCLE).toggleWhenPressed(
            InstantCommand({
                robot.backLeft.power = 1.0
            }),
            InstantCommand({
                robot.backLeft.power = 0.0
            })
        )

        driver.getGamepadButton(CROSS).toggleWhenPressed(
            InstantCommand({
                robot.backRight.power = 1.0
            }),
            InstantCommand({
                robot.backRight.power = 0.0
            })
        )

    }

    override fun cycle() {
    }
}