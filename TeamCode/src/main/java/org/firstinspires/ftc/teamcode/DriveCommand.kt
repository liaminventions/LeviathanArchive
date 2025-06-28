package org.firstinspires.ftc.teamcode

import com.arcrobotics.ftclib.command.CommandBase
import com.arcrobotics.ftclib.gamepad.GamepadEx
import org.firstinspires.ftc.teamcode.math.Vector2D
import org.firstinspires.ftc.teamcode.subsystems.MecanumDriveFieldCentric
import org.firstinspires.ftc.teamcode.states.Alliance

class DriveCommand(val gamepad: GamepadEx, val drivetrain: MecanumDriveFieldCentric, var alliance: Alliance?) :
    CommandBase() {

    override fun execute() {
        // if alliance is null default to red
        alliance ?: Alliance.RED
        // Movement is in field-relative WPI non-always-blue-origin, NOT robot relative
        var movement: Vector2D = if (alliance == Alliance.RED) {
            Vector2D(gamepad.leftY, gamepad.leftX)
        } else {
            Vector2D(-gamepad.leftY, -gamepad.leftX)
        }

        val turning = gamepad.rightX

        drivetrain.drive(movement, turning, 1.0, false) // gamepad.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) * 2.5)
    }
}
