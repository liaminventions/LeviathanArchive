package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName
import org.openftc.easyopencv.OpenCvCamera
import org.openftc.easyopencv.OpenCvCameraFactory
import org.openftc.easyopencv.OpenCvCameraRotation
import org.firstinspires.ftc.teamcode.vision.CameraDetectionPipeline

@TeleOp(name = "Camera Detection", group = "Vision")
class CameraDetection : LinearOpMode() {

    private lateinit var webcam: OpenCvCamera
    private val pipeline = CameraDetectionPipeline()
    private lateinit var leftServo: Servo
    private lateinit var rightServo: Servo

    override fun runOpMode() {
        val cameraMonitorViewId = hardwareMap.appContext
            .resources.getIdentifier("cameraMonitorViewId", "id", hardwareMap.appContext.packageName)
        val webcamName = hardwareMap.get(WebcamName::class.java, "camera")

        webcam = OpenCvCameraFactory.getInstance().createWebcam(webcamName, cameraMonitorViewId)
        webcam.setPipeline(pipeline)

        leftServo = hardwareMap.get(Servo::class.java, "leftDiff")
        rightServo = hardwareMap.get(Servo::class.java, "rightDiff")

        // Set to neutral
        setServoPositions(0.5)

        webcam.openCameraDeviceAsync(object : OpenCvCamera.AsyncCameraOpenListener {
            override fun onOpened() {
                webcam.startStreaming(320, 240, OpenCvCameraRotation.UPRIGHT)
            }

            override fun onError(errorCode: Int) {
                telemetry.addLine("ERROR OPENING CAMERA")
                telemetry.update()
            }
        })

        telemetry.addLine("FENTLORD APPROACHING...")
        telemetry.update()
        waitForStart()

        while (opModeIsActive()) {
            telemetry.addData("Blue Detected", pipeline.blueDetected)
            telemetry.addData("Position", pipeline.objectPosition)

            val basePos = when (pipeline.objectPosition) {
                CameraDetectionPipeline.Position.LEFT -> 0.3
                CameraDetectionPipeline.Position.CENTER -> 0.5
                CameraDetectionPipeline.Position.RIGHT -> 0.7
                CameraDetectionPipeline.Position.UNKNOWN -> leftServo.position // maintain
            }

            setServoPositions(basePos)

            telemetry.addData("Left Servo Pos", leftServo.position)
            telemetry.addData("Right Servo Pos", rightServo.position)
            telemetry.update()
        }

        webcam.stopStreaming()
    }

    /**
     * Sets left and right servos to move in the same direction,
     * with right servo offset by +0.3 from left.
     */
    private fun setServoPositions(base: Double) {
        val clippedLeft = base.coerceIn(0.0, 1.0)
        val rightWithOffset = (base + 0.3).coerceIn(0.0, 1.0)

        leftServo.position = clippedLeft
        rightServo.position = rightWithOffset
    }
}
