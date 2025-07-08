package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import com.qualcomm.robotcore.hardware.PIDCoefficients

@Config
object ElbowTuning {
    @JvmField var speed: Double = 0.25
    @JvmField var clawtranspos: Double = 5.0
    @JvmField var getSpecimenPos: Double = 15.0
    @JvmField var upPosition: Double = 95.0
    @JvmField var downPosition: Double = 0.0 // used to be 8.0
    @JvmField var midPosition: Double = 45.0
    @JvmField var readyPosition: Double = 15.0
    @JvmField var lowChamberPos: Double = 25.0
    //Elbow PID
    @JvmField var PID = PIDCoefficients(0.032,0.0,0.0)

    // Degrees per second
    @JvmField var freeSpeed: Double =
        (5900.0 / 19.2) * (24.0 / 26.0) * (30.0 / 150.0) * (1 / 60.0) * 360.0

    @JvmField var maxV: Double = freeSpeed
    @JvmField var maxA: Double = 600.0

    @JvmField var baseKG: Double = -0.2
    @JvmField var farKG: Double = -0.5
    @JvmField var farKGTelescopePosition: Double = 21.761119661566486

    @JvmField var tolerance: Double = 5.0
}