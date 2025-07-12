package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config

@Config
object EndEffectorTuning {

    @JvmField var clawOpenPosition = 0.7
    @JvmField var clawClosedPosition = 0.32

    @JvmField var railUpPosition = 0.8
    @JvmField var railDownPosition = 0.0

    @JvmField var railToggleTime = 120L
    @JvmField var clawToggleTime = 150L

    @JvmField var diffToggleTime = 150L
    @JvmField var diffMidTime = 120L

    val skewToggleTime = diffToggleTime
    val pivotMidTime = diffMidTime
    val wristToggleTime = diffMidTime

    @JvmField var skewUp = 0.28
    @JvmField var skewMid = 0.0
    @JvmField var skewDown = -0.28
    @JvmField var skewSpecimen = -0.02 // todo

    @JvmField var twistHorizontal = 0.0
    @JvmField var twistVertical = 0.105
    @JvmField var twist45 = 0.0525

    @JvmField var twistCenter = 0.002
    @JvmField var skewCenter = 0.0

    @JvmField var closedMargin = 0.01
}
