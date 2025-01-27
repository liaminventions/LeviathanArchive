package org.firstinspires.ftc.teamcode.tuning;

import com.acmerobotics.dashboard.config.Config;

@Config
public class TelescopeTuning {
    public static double TelescopeInPosition = 0.2;
    public static double TelescopeOutPosition = 22.3;
    public static double TelescopeOutIntakePosition = 18.0;
    public static double TelescopeLowPosition = 14.0;
    public static double TelescopeHighPosition = TelescopeOutPosition;
    public static double TelescopeIntakePosition = 6.0;
    //Telescope PID
    public static double TelescopeKP = 0.5;
    public static double TelescopeKI = 0.0;
    public static double TelescopeKD = 0.0;

    public static double DefaultTelescopeTolerance = 1.0;
    public static double TelescopeRetractMult = 1.3;
}