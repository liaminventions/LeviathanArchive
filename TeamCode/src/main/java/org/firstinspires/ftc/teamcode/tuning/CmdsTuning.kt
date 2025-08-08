package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import com.qualcomm.robotcore.hardware.PIDCoefficients

@Config
object CmdsTuning {
    @JvmField var grabSpecWaitMS = 150L
    @JvmField var basketWaitMS = 150L
    @JvmField var grabSampWaitMS = 150L
    @JvmField var right = 0.3
    @JvmField var rightWait = 4000L
    @JvmField var rightParkWait = 4000L
}