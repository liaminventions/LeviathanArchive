package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDCoefficients;

import org.firstinspires.ftc.teamcode.lib.Encoder;
import org.firstinspires.ftc.teamcode.util.PID;

// PID Example
@Config
public class PIDSample2 {
    public static PIDCoefficients pidCoeff = new PIDCoefficients(0.0,0.0,0.0);
    private final double encoderResolution = 505.3169444; // ticks-per-inch of gobilda 4 bar odo pod
    private final PID pid;
    private final Encoder myEncoder;
    private final DcMotorEx myMotor;

    public boolean isFinished = false;
    public static double tolerance = 0.5;

    public PIDSample2(DcMotorEx myMotor) {
        this.myMotor = myMotor;
        this.myEncoder = new Encoder(myMotor);
        this.pid = new PID(
                this.myEncoder,
                0.0,
                encoderResolution,
                true, // change this value depending on output
                x -> x);
    }

    public void update() {
        double myPower = pid.power(pidCoeff.p,pidCoeff.i,pidCoeff.d); // calculate power with our coefficients
        myMotor.setPower(myPower); // just an example of how you can set the motor power
        isFinished = pid.isFinished(tolerance); // set the isFinished boolean when this pid has reached it's target
    }

}

