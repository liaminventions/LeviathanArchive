package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.command.CommandBase
import com.arcrobotics.ftclib.gamepad.GamepadEx
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.teamcode.subsystem.MecanumDriveFieldCentric

class DriveCommand(val gamepad: GamepadEx, val drivetrain: MecanumDriveFieldCentric): CommandBase() {

    override fun execute() {
        val movement = Vector2D(-gamepad.leftY, -gamepad.leftX)
        val turning = gamepad.rightX

        drivetrain.drive(movement, turning)
    }

}
