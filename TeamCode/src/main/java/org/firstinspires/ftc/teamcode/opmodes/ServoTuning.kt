package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.hardware.Servo

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name = "Servo Tuner", group = "Tuning")
class ServoTuner : OpMode() {

    private var wristServo: Servo? = null
    private var servoPosition = 0.5 // Default to midpoint (range is usually 0.0 to 1.0)
    private val INCREMENT = 0.01 // Step size for adjustments



    override fun init() {
        wristServo = hardwareMap.get(Servo::class.java, "leftDiff")

        if (wristServo != null) {
            wristServo!!.position = servoPosition
            telemetry.addData("Status", "Servo Initialized")
        } else {
            telemetry.addData("Error", "wrist not found in hardware map")
        }

        telemetry.update()
    }

    override fun loop() {
        // Increase position when 'Cross' is pressed
        if (gamepad1.cross) {
            servoPosition += INCREMENT
        }
        // Decrease position when 'Circle' is pressed
        if (gamepad1.circle) {
            servoPosition -= INCREMENT
        }

        // Ensure the position stays within the valid range
        servoPosition = servoPosition.coerceIn(0.0, 1.0)

        // Apply the position to the servo
        wristServo?.position = servoPosition

        // Send telemetry data to the driver station
        telemetry.addData("Servo Position", servoPosition)
        telemetry.update()
    }
}