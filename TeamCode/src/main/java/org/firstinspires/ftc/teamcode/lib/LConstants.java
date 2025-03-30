package org.firstinspires.ftc.teamcode.lib;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.localization.constants.OTOSConstants;
import com.pedropathing.pathgen.Path;
import com.qualcomm.hardware.sparkfun.SparkFunOTOS;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/**
 * Represents the constants for the localizer
 */
public class LConstants { // This is how we change ThreeWheelConstants.
    static {
        OTOSConstants.useCorrectedOTOSClass = false;
        OTOSConstants.hardwareMapName = "otos"; 
        OTOSConstants.linearUnit = DistanceUnit.INCH;
        OTOSConstants.angleUnit = AngleUnit.RADIANS;
        OTOSConstants.offset = new SparkFunOTOS.Pose2D(0, 0, Math.PI / 2);
        OTOSConstants.linearScalar = -50.57;
        OTOSConstants.angularScalar = 0.9375;
        FollowerConstants.mass = 11.20373154;
    }
}