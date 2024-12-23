package org.firstinspires.ftc.teamcode.subsystem

import com.arcrobotics.ftclib.command.SubsystemBase
import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.robotcore.external.Telemetry

class Telescope(val armMotor: DcMotorEx, val extensionMotor1: DcMotorEx, val extensionMotor2: DcMotorEx, val armEncoder: DcMotorEx, val extensionEncoder: DcMotorEx, val telemetry: Telemetry): SubsystemBase() {

    override fun periodic() {
        // Encoder is inverted- we negate the position to fix the range
        // to positive going up, and negative going down
        val armTicks = -armEncoder.currentPosition // [ticks]
        val armDegrees = (armTicks / 8192.0) * 360.0 // [deg]

        telemetry.addData("arm degrees", armDegrees)
    }

}