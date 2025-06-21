package org.firstinspires.ftc.teamcode.vision

import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import org.openftc.easyopencv.OpenCvPipeline

class CameraDetectionPipeline : OpenCvPipeline() {
    var blueDetected = false

    override fun processFrame(input: Mat): Mat {
        val hsv = Mat()
        Imgproc.cvtColor(input, hsv, Imgproc.COLOR_RGB2HSV)

        // Royal blue HSV color range
        val lowerBlue = Scalar(100.0, 150.0, 50.0)
        val upperBlue = Scalar(130.0, 255.0, 255.0)

        val mask = Mat()
        Core.inRange(hsv, lowerBlue, upperBlue, mask)

        val nonZero = Core.countNonZero(mask)
        blueDetected = nonZero > 500

        val output = Mat()
        Imgproc.cvtColor(mask, output, Imgproc.COLOR_GRAY2RGB)

        return output
    }
}
