package org.firstinspires.ftc.teamcode.util

import com.qualcomm.hardware.limelightvision.Limelight3A
import org.firstinspires.ftc.robotcore.external.Telemetry

// Limelight should not be configured prior to passing the argument
class LimelightManager(private val limelight: Limelight3A) {
    fun init() {
        limelight.pipelineSwitch(0)
        limelight.start()
    }

    fun getLLYaw(): Double? {
        val result = limelight.latestResult
        if (result == null || !result.isValid()) return null
        return result.botpose.orientation.yaw
    }
}