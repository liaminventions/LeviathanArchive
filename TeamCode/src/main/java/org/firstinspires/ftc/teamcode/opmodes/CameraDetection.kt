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
            .resources.getIdentifier(
                "cameraMonitorViewId",
                "id",
                hardwareMap.appContext.packageName
            )
        val webcamName = hardwareMap.get(WebcamName::class.java, "camera")

        webcam = OpenCvCameraFactory.getInstance().createWebcam(webcamName, cameraMonitorViewId)
        webcam.setPipeline(pipeline)

        leftServo = hardwareMap.get(Servo::class.java, "leftDiff")
        rightServo = hardwareMap.get(Servo::class.java, "rightDiff")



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
            leftServo.position=0.218
            rightServo.position=0.218

            val rotation = when (pipeline.objectPosition) {
                CameraDetectionPipeline.Position.LEFT -> 0.15
                CameraDetectionPipeline.Position.CENTER -> 0.218
                CameraDetectionPipeline.Position.RIGHT -> 0.35
                CameraDetectionPipeline.Position.UNKNOWN -> leftServo.position // maintain
            }
            leftServo.position=rotation
            rightServo.position=-rotation


            telemetry.addData("Left Servo Pos", leftServo.position)
            telemetry.addData("Right Servo Pos", rightServo.position)
            telemetry.update()
        }

        webcam.stopStreaming()
    }

}