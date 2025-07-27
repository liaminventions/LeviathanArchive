package org.firstinspires.ftc.teamcode.tuning

import com.acmerobotics.dashboard.config.Config
import com.acmerobotics.roadrunner.geometry.Pose2d
import org.firstinspires.ftc.teamcode.math.Pose2D
import org.firstinspires.ftc.teamcode.math.normalizeAngle
import java.lang.Math.toRadians

@Config
object PoseTuning {
    // init
    @JvmField var lcY = 36.0
    @JvmField var startLeftX = 38.0
    @JvmField var startRightX = -14.0
    @JvmField var startY = 63.0
    @JvmField var startH = toRadians(0.0)

    @JvmField var leftStartPos: Pose2d = Pose2d(35.5, 60.0, toRadians(0.0))
    @JvmField var rightStartPos: Pose2d = Pose2d(-14.0, 63.0, toRadians(0.0))

    @JvmField var hbX = 50.0
    @JvmField var hbY = 46.0
    @JvmField var hbH = 45.0

    @JvmField var fsX = 46.0
    @JvmField var fsY = 30.0
    @JvmField var fsH = 90.0

    @JvmField var lsX = 48.0
    @JvmField var lsY = 18.0
    @JvmField var lsH = -135.0

    // basket
    fun highbasketPose() = Pose2d(hbX, hbY, toRadians(hbH).normalizeAngle())
    fun lastSamplePose() = Pose2d(lsX, lsY, lsH)

    // p2p push
    @JvmField var startTurnPose: Pose2D = Pose2D(startLeftX, startY - 15, toRadians(0.0))
    @JvmField var readyPushPose: Pose2D = Pose2D(35.0, 12.0, toRadians(-90.0)) 
    @JvmField var pushFirstSamplePose: Pose2D = Pose2D(readyPushPose.x + 12.0, readyPushPose.y, toRadians(-90.0))
    @JvmField var readyPushFirstInNetPose: Pose2D = Pose2D(pushFirstSamplePose.x, pushFirstSamplePose.y + 24.0, toRadians(-90.0))
    @JvmField var pushFirstInNetPose: Pose2D = Pose2D(54.0, 54.0, toRadians(-135.0))
    @JvmField var readyPushSecondSamplePose: Pose2D = Pose2D(startLeftX, readyPushPose.y, toRadians(-90.0))
    @JvmField var pushSecondSamplePose: Pose2D = Pose2D(pushFirstSamplePose.x+5, readyPushSecondSamplePose.y, toRadians(-90.0))
    @JvmField var pushInNetPose: Pose2D = Pose2D(pushSecondSamplePose.x, startY - 15, toRadians(-90.0))
    @JvmField var pushThirdSamplePose: Pose2D = Pose2D(pushSecondSamplePose.x + 8.0, pushSecondSamplePose.y, toRadians(-90.0))
    @JvmField var pushThirdInNetPose: Pose2D = Pose2D(pushThirdSamplePose.x, pushInNetPose.y, toRadians(-90.0))
    @JvmField var lowChamberPose = Pose2D(0.0, lcY, toRadians(90.0))
    @JvmField var chamberPose = Pose2D(lowChamberPose.x, lowChamberPose.y, toRadians(-90.0))

    // right
    @JvmField var dPush: Double = 52.0
    @JvmField var ss: Double = 12.22
    @JvmField var fSampleX: Double = -45.0
    @JvmField var sSampleX: Double = fSampleX - ss
    @JvmField var tSampleX: Double = -62.0

    @JvmField var gsX = -36.0
    @JvmField var gsY = 54.0
    @JvmField var readygsY = gsY-12
    @JvmField var gsH = toRadians(-90.0)

    @JvmField var getSpecimenPose = Pose2D(gsX,gsY,gsH)
    @JvmField var specimenSpacing = 2.0
    @JvmField var lcOffset = 5

    fun gsPose() = Pose2D(gsX,gsY,gsH)
    fun rgsPose() = Pose2D(gsX,readygsY,gsH)

    @JvmField var gsPose = Pose2d(-36.0,54.0,-90.0)
    @JvmField var rgsPose = Pose2d(-36.0,42.0,-90.0)

    @JvmField var highSpecRaceMS = 1200L
    @JvmField var lowSpecRaceMS = 500L
}
