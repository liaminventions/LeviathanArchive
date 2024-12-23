package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.command.CommandBase
import com.arcrobotics.ftclib.gamepad.GamepadEx
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.teamcode.subsystem.MecanumDrive

class DriveCommand(val gamepad: GamepadEx, val drivetrain: MecanumDrive): CommandBase() {

    override fun execute() {
        val movement = Vector2D(gamepad.leftX, gamepad.leftY)
        val turning = gamepad.rightX

        drivetrain.drive(movement, turning)
    }

}
