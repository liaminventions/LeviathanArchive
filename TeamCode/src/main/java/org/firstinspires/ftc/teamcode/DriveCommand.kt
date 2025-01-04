package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.command.CommandBase
import com.arcrobotics.ftclib.gamepad.GamepadEx
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.teamcode.subsystem.MecanumDriveFieldCentric

class DriveCommand(val gamepad: GamepadEx, val drivetrain: MecanumDriveFieldCentric): CommandBase() {

    override fun execute() {
        // Movement is in field-relative WPI non-always-blue-origin, NOT robot relative
        val movement = Vector2D(-gamepad.leftY, -gamepad.leftX)
        val turning = gamepad.rightX

        drivetrain.drive(movement, turning)
    }

}
