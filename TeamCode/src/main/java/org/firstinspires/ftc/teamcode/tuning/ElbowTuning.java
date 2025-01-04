package org.firstinspires.ftc.teamcode.tuning;

import com.acmerobotics.dashboard.config.Config;

@Config
public class ElbowTuning {
    public static double ElbowSpeed = 0.25;
    public static double ElbowUpPosition = 95.0;
    public static double ElbowDownPosition = 12.0;
    public static double ElbowInitPosition = 45.0;
    public static double ElbowReadyPosition = 15.0;

    //Elbow PID
    public static double ElbowKP = 0.05;
    public static double ElbowKI = 0.0;
    public static double ElbowKD = 0.0;

    public static double DefaultElbowTolerance = 0.1;
}