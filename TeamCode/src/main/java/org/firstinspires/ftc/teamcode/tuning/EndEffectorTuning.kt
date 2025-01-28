package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config

@Config
object EndEffectorTuning {

    @JvmField var clawServoOpenPosition: Double = 0.5
    @JvmField var clawServoClosedPosition: Double = 0.0

    @JvmField var linearServoUpPosition: Double = 0.0
    @JvmField var linearServoDownPosition: Double = 0.5

    @JvmField var wristServoHorizontalPosition: Double = 0.5
    @JvmField var wristServoVerticalPosition: Double = 0.0

    @JvmField var pivotServoUpPosition: Double = 0.1
    @JvmField var pivotServoDownPosition: Double = 1.0
    @JvmField var pivotServoMidPosition: Double = 0.5

    @JvmField var defaultServoMovementTime: Double =
        90.0 / 60.0 // approx. time for axon mini to move 60 deg in [ms/deg]
}