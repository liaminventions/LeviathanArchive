package org.firstinspires.ftc.teamcode.tuning;

import com.acmerobotics.dashboard.config.Config;

@Config
public class EndEffectorTuning {

    public static double DefaultClawServoOpenPosition = 0.7;
    public static double DefaultClawServoClosedPosition = 0.0;

    public static double DefaultLinearServoUpPosition = 0.0;
    public static double DefaultLinearServoDownPosition = 0.5;

    public static double DefaultWristServoHorizontalPosition = 0.5;
    public static double DefaultWristServoVerticalPosition = 0.0;

    public static double DefaultPivotServoUpPosition = 0.1;
    public static double DefaultPivotServoDownPosition = 1.0;
    public static double DefaultPivotServoMidPosition = 0.5;

    public static double DefaultServoMovementTime = 90.0/60.0; // approx. time for axon mini to move 60 deg in [ms/deg]

    public static double DefaultServoTolerance = 0.01;
}
