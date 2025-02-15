package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import com.qualcomm.robotcore.hardware.PIDCoefficients

@Config
object TelescopeTuning {
    @JvmField var inPosition: Double = 0.2
    @JvmField var outPosition: Double = 22.3
    @JvmField var intakeOutPosition: Double = 13.0
    @JvmField var lowPosition: Double = 14.0
    @JvmField var highPosition: Double = outPosition
    @JvmField var intakePosition: Double = 6.0
    //Telescope PID
    @JvmField var pidCoeff = PIDCoefficients(0.5, 0.0 , 0.0)
    @JvmField var TelescopeKP: Double = 0.5
    @JvmField var TelescopeKI: Double = 0.0
    @JvmField var TelescopeKD: Double = 0.0

    @JvmField var tolerance: Double = 1.0
    @JvmField var TelescopeRetractMult: Double = 1.3

}