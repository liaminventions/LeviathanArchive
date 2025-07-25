package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import com.qualcomm.robotcore.hardware.PIDCoefficients

@Config
object SlideTuning {
    @JvmField var inPosition: Double = 0.5
    @JvmField var outPosition: Double = 25.25 // 4.1
    @JvmField var intakeOutPosition: Double = 13.0
    @JvmField var lowPosition: Double = 12.0
    @JvmField var highPosition: Double = outPosition
    @JvmField var intakePosition: Double = 6.0
    @JvmField var getSpecimenPos: Double = 0.5 // todo
    @JvmField var clipSpecimenPos: Double = 14.0 //~2
    @JvmField var highChamberPos: Double = 8.0

    //Telescope PID
    @JvmField var pidCoeff = PIDCoefficients(1.8, 0.0 , 0.0)

    @JvmField var tolerance: Double = 3.0
    @JvmField var TelescopeRetractMult: Double = 1.3

    @JvmField var lsTp = 5.0
    @JvmField var rtmt = 1.0

    // auto
    @JvmField var getNextSamplePos = 5.0
    @JvmField var getLastSamplePos = 5.0

}