package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName
import org.openftc.easyopencv.OpenCvCamera
import org.openftc.easyopencv.OpenCvCameraFactory
import org.openftc.easyopencv.OpenCvCameraRotation
import org.firstinspires.ftc.teamcode.vision.CameraDetectionPipeline

@TeleOp(name = "Camera Detection", group = "Vision")
class CameraDetection : LinearOpMode() {

    private lateinit var webcam: OpenCvCamera
    private val pipeline = CameraDetectionPipeline()

    override fun runOpMode() {
        val cameraMonitorViewId = hardwareMap.appContext
            .resources.getIdentifier("cameraMonitorViewId", "id", hardwareMap.appContext.packageName)
        val webcamName = hardwareMap.get(WebcamName::class.java, "camera")

        webcam = OpenCvCameraFactory.getInstance().createWebcam(webcamName, cameraMonitorViewId)
        webcam.setPipeline(pipeline)

        webcam.openCameraDeviceAsync(object : OpenCvCamera.AsyncCameraOpenListener {
            override fun onOpened() {
                webcam.startStreaming(320, 240, OpenCvCameraRotation.UPRIGHT)
            }

            override fun onError(errorCode: Int) {
                telemetry.addLine("ERROR")
            }
        })


        telemetry.addLine("FENTLORD APPROACHING...")
        telemetry.update()
        waitForStart()

        while (opModeIsActive()) {
            telemetry.addData("Adithyas geniousness detected", pipeline.blueDetected)
            telemetry.update()
        }

        webcam.stopStreaming()
    }
}
