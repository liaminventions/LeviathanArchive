package org.firstinspires.ftc.teamcode

import net.unnamedrobotics.lib.hardware.HardwareManager

class HardwareMap(
    val hw: HardwareManager
) {
    // Drive
    val frontLeft = hw.motor("frontLeft").brake(true)
    val frontRight = hw.motor("frontRight").brake(true)
    val backLeft = hw.motor("backLeft").brake(true)
    val backRight = hw.motor("backRight").brake(true)

    // Claw
    val endEffectorServo = hw.servo("endEffector")
    val colorSensor = hw.colorsensor("colorSensor")

    val wristServo = hw.servo("wrist")

    val railServo = hw.servo("rail")
    val pivotServo = hw.servo("pivot")
}