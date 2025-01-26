package org.firstinspires.ftc.teamcode.opmodes

import android.os.Parcel
import android.os.Parcelable
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.localization.OTOSLocalizer
import org.firstinspires.ftc.teamcode.math.localization.OTOSPoseEstimator
import org.firstinspires.ftc.teamcode.util.Alliance
import org.firstinspires.ftc.teamcode.util.OpModeType

class LocalizerTest() : TurtlesOpMode(), Parcelable {
    lateinit var leviathan: Leviathan
    lateinit var otosLocalizer: OTOSPoseEstimator

    constructor(parcel: Parcel) : this() {

    }

    override fun initialize() {
        leviathan = Leviathan(hardwareMap, telemetry, Alliance.RED, OpModeType.AUTO)

        leviathan.init()

        otosLocalizer = leviathan.localizer

    }

    override fun cycle() {
        telemetry.addData("pose", otosLocalizer.estimatedPosition)
    }

    override fun runDuringInit() {
        TODO("Not yet implemented")
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {

    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<LocalizerTest> {
        override fun createFromParcel(parcel: Parcel): LocalizerTest {
            return LocalizerTest(parcel)
        }

        override fun newArray(size: Int): Array<LocalizerTest?> {
            return arrayOfNulls(size)
        }
    }
}