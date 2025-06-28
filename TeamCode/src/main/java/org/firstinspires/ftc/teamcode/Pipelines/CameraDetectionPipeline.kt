package org.firstinspires.ftc.teamcode.vision

import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import org.openftc.easyopencv.OpenCvPipeline
import org.opencv.core.Scalar
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.Rect
import org.opencv.imgproc.Imgproc.*
import org.opencv.core.Core

class CameraDetectionPipeline : OpenCvPipeline() {

    var blueDetected = false
    var objectPosition: Position = Position.UNKNOWN

    enum class Position {
        LEFT, CENTER, RIGHT, UNKNOWN
    }

    private val lowerBlue = Scalar(100.0, 150.0, 0.0)
    private val upperBlue = Scalar(140.0, 255.0, 255.0)

    override fun processFrame(input: Mat): Mat {
        val hsv = Mat()
        cvtColor(input, hsv, COLOR_RGB2HSV)

        val mask = Mat()
        Core.inRange(hsv, lowerBlue, upperBlue, mask)

        val contours = mutableListOf<MatOfPoint>()
        val hierarchy = Mat()
        findContours(mask, contours, hierarchy, RETR_EXTERNAL, CHAIN_APPROX_SIMPLE)

        blueDetected = contours.isNotEmpty()

        if (blueDetected) {
            var largestArea = 0.0
            var largestContour: MatOfPoint? = null

            for (contour in contours) {
                val area = contourArea(contour)
                if (area > largestArea) {
                    largestArea = area
                    largestContour = contour
                }
            }

            largestContour?.let {
                val rect = boundingRect(it)
                rectangle(input, rect, Scalar(0.0, 255.0, 0.0), 2)

                val centerX = rect.x + rect.width / 2
                objectPosition = when {
                    centerX < input.width() / 2.5 -> Position.LEFT
                    centerX > input.width() * 2 / 2.5 -> Position.RIGHT
                    else -> Position.CENTER
                }
            }
        } else {
            objectPosition = Position.UNKNOWN
        }

        return input
    }
}
