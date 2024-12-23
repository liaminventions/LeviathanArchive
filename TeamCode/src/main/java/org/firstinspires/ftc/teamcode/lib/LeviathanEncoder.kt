package org.firstinspires.ftc.teamcode.lib

import com.qualcomm.robotcore.hardware.DcMotorEx

class LeviathanEncoder(private val motor: DcMotorEx) {
    private var offset: Int = 0

    fun getCounts(): Int = motor.currentPosition + offset

    fun reset() {
        offset = -motor.currentPosition
    }
}