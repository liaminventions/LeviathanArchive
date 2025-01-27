package org.firstinspires.ftc.teamcode.tuning;

import com.acmerobotics.dashboard.config.Config;

@Config
public class ElbowTuning {
    public static double ElbowSpeed = 0.25;
    public static double ElbowUpPosition = 95.0;
    public static double ElbowDownPosition = -1.0; // used to be 8.0
    public static double ElbowInitPosition = 45.0;
    public static double ElbowReadyPosition = 15.0;

    //Elbow PID
    public static double ElbowKP = 0.04;
    public static double ElbowKI = 0.0;
    public static double ElbowKD = 0.0045;
    // Degrees per second
    public static double ElbowFreeSpeed = (5900.0 / 19.2) * (24.0 / 26.0) * (30.0 / 150.0) * (1 / 60.0) * 360.0;
    public static double ElbowMaxV = ElbowFreeSpeed;
    public static double ElbowMaxA = 600.0;

    public static double ElbowBaseKG = -0.2;
    public static double ElbowFarKG = -0.5;
    public static double ElbowFarKGTelescopePosition = 21.761119661566486;

    public static double DefaultElbowTolerance = 0.1;

    // TODO: Move me
    public static double DrivetrainRotMaint = 1.0;
    public static double DrivetrainRotVelThresh = 2.0;
}