package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.command.CommandBase
import com.arcrobotics.ftclib.gamepad.GamepadEx
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.teamcode.subsystem.MecanumDriveFieldCentric
import org.firstinspires.ftc.teamcode.util.Alliance

class DriveCommand(val gamepad: GamepadEx, val drivetrain: MecanumDriveFieldCentric, val alliance: Alliance) :
    CommandBase() {

    override fun execute() {
        // Movement is in field-relative WPI non-always-blue-origin, NOT robot relative
        var movement: Vector2D = if (alliance == Alliance.RED) {
            Vector2D(gamepad.leftY, gamepad.leftX)
        } else {
            Vector2D(-gamepad.leftY, -gamepad.leftX)
        }

        val turning = gamepad.rightX

        drivetrain.drive(movement, turning, 1.0, true) // gamepad.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) * 2.5)
    }
}
