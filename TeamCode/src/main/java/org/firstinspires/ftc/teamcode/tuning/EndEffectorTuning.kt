package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import org.firstinspires.ftc.teamcode.math.Vector2D

@Config
object EndEffectorTuning {

    @JvmField var clawServoOpenPosition = 0.5
    @JvmField var clawServoClosedPosition = 0.0

    @JvmField var railServoUpPosition = 0.0
    @JvmField var railServoDownPosition = 0.5

    @JvmField var wristServoHorizontalPosition = 0.5
    @JvmField var wristServoVerticalPosition = 0.0

    @JvmField var pivotServoUpPosition = 0.1
    @JvmField var pivotServoDownPosition = 1.0
    @JvmField var pivotServoMidPosition = 0.5

    @JvmField var railToggleTime = 120L
    @JvmField var clawToggleTime = 150L
    @JvmField var wristToggleTime = 120L
    @JvmField var pivotToggleTime = 150L
    @JvmField var pivotMidTime = 120L

    @JvmField var diffToggleTime = 150L
    @JvmField var diffMidTime = 120L

    @JvmField var diffUpPos = Vector2D(0.0,0.0)
    @JvmField var diffDownPos = Vector2D(0.0,0.0)
    @JvmField var diffMidPos = Vector2D(0.0,0.0)
    @JvmField var diffHorizontalPos = Vector2D(0.0,0.0)
    @JvmField var diffVerticalPos = Vector2D(0.0,0.0)
}
