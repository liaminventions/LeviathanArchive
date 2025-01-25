package org.firstinspires.ftc.teamcode.opmodes

import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.math.localization.OTOSLocalizer
import org.firstinspires.ftc.teamcode.math.localization.OTOSPoseEstimator
import org.firstinspires.ftc.teamcode.util.Alliance
import org.firstinspires.ftc.teamcode.util.OpModeType

class LocalizerTest: TurtlesOpMode() {
    lateinit var leviathan: Leviathan
    lateinit var otosLocalizer: OTOSPoseEstimator

    override fun initialize() {
        leviathan = Leviathan(hardwareMap, telemetry, Alliance.RED, OpModeType.AUTO)

        leviathan.init()

        otosLocalizer = leviathan.localizer

    }

    override fun cycle() {
        telemetry.addData("pose", otosLocalizer.estimatedPosition)
    }
}