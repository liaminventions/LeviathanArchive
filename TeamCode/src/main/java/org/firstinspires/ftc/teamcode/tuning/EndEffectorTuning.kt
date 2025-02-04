package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config

@Config
object EndEffectorTuning {

    @JvmField var clawOpenPosition = 0.5
    @JvmField var clawClosedPosition = 0.0

    @JvmField var railUpPosition = 0.0
    @JvmField var railDownPosition = 0.5

    @JvmField var railToggleTime = 120L
    @JvmField var clawToggleTime = 150L

    @JvmField var diffToggleTime = 150L
    @JvmField var diffMidTime = 120L

    val pivotToggleTime = diffToggleTime
    val pivotMidTime = diffMidTime
    val wristToggleTime = diffMidTime

    @JvmField var skewUp = 0.0
    @JvmField var skewMid = 0.0
    @JvmField var skewDown = 0.0

    @JvmField var twistHorizontal = 0.0
    @JvmField var twistVertical = 0.0

    @JvmField var closedMargin = 0.01
}
