package org.firstinspires.ftc.teamcode.lib;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.localization.Localizers;// This acts as a method of updating FollowerConstants without direct access to it.
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * The constants for the follower
 */
@Config
public class FConstants {
    static {
        // Select our localizer
        FollowerConstants.localizers = Localizers.OTOS;

        // We can change the value of any variable/constant of FollowerConstants.
        FollowerConstants.mass = 10; // In kg

        FollowerConstants.leftFrontMotorName = "frontLeft";
        FollowerConstants.leftRearMotorName = "backLeft";
        FollowerConstants.rightFrontMotorName = "frontRight";
        FollowerConstants.rightRearMotorName = "backRight";

        FollowerConstants.leftFrontMotorDirection = DcMotorSimple.Direction.REVERSE;
        FollowerConstants.rightFrontMotorDirection = DcMotorSimple.Direction.REVERSE;
        FollowerConstants.leftRearMotorDirection = DcMotorSimple.Direction.REVERSE;
        FollowerConstants.rightRearMotorDirection = DcMotorSimple.Direction.FORWARD;
    }
}