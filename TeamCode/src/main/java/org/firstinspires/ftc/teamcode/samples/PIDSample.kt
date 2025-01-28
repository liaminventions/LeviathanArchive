package org.firstinspires.ftc.teamcode.samples

import org.firstinspires.ftc.teamcode.lib.Encoder
import org.firstinspires.ftc.teamcode.util.PID
import kotlin.math.PI

class PIDSample(
    val myEncoder: Encoder,
    val startAngle: Double,
    val startPos: Double,
    val spoolDiameter: Double
) {
    val encoderResolution = 8192.0 // example for REV DUO Through-Bore encoder
    // if you are using motor encoders with a gearbox, resolution will vary based on the gear ratio (tip: check the website!)
    val pid = PID(myEncoder, startAngle, encoderResolution) { x -> x * 360.0 } // example: converting to degrees
    /*
       if you wanted to convert to extension from a spool
       you could multiply x times the spool circumference
    */
    val pid2 = PID(myEncoder, startPos, encoderResolution) { x -> x * spoolDiameter * PI }
}