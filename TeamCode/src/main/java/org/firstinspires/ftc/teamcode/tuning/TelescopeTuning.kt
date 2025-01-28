package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import com.qualcomm.robotcore.hardware.PIDCoefficients

@Config
object TelescopeTuning {
    var inPosition: Double = 0.2
    var outPosition: Double = 22.3
    var intakeOutPosition: Double = 18.0
    var lowPosition: Double = 14.0
    var highPosition: Double = outPosition
    var intakePosition: Double = 6.0
    //Telescope PID
    var pidCoeff = PIDCoefficients(0.5, 0.0 , 0.0)
    var TelescopeKP: Double = 0.5
    var TelescopeKI: Double = 0.0
    var TelescopeKD: Double = 0.0

    var tolerance: Double = 1.0
    var TelescopeRetractMult: Double = 1.3

}