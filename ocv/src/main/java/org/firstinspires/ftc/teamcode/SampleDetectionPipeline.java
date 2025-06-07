package org.firstinspires.ftc.teamcode;

import org.opencv.core.*;
import java.util.ArrayList;
import org.opencv.imgproc.Imgproc;
import org.openftc.easyopencv.OpenCvPipeline;
import org.firstinspires.ftc.robotcore.external.Telemetry;

public class SampleDetectionPipeline extends OpenCvPipeline {
    Telemetry telemetry;

    public SampleDetectionPipeline(Telemetry telemetry) {
        this.telemetry = telemetry;
    }

    private Mat ycrcbMat = new Mat();

    public int erodeValue = ((int) (5));
    public int dilateValue = ((int) (5));
    private Mat element = null;
    private Mat ycrcbMatErodedDilated = new Mat();

    public Scalar lowerYCrCb = new Scalar(0.0, 0.0, 145.0, 0.0);
    public Scalar upperYCrCb = new Scalar(255.0, 120.0, 255.0, 0.0);
    private Mat ycrcbBinaryMat = new Mat();

    private ArrayList<MatOfPoint> contours = new ArrayList<>();
    private Mat hierarchy = new Mat();

    private ArrayList<Rect> contoursRects = new ArrayList<>();

    private Rect biggestRect = null;

    public Scalar rectsColor = new Scalar(255.0, 0.0, 0.0, 0.0);
    private Mat inputRects = new Mat();

    @Override
    public Mat processFrame(Mat input) {
        Imgproc.cvtColor(input, ycrcbMat, Imgproc.COLOR_RGB2YCrCb);

        ycrcbMat.copyTo(ycrcbMatErodedDilated);
        if (erodeValue > 0) {
            this.element = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, new Size(erodeValue, erodeValue));
            Imgproc.erode(ycrcbMatErodedDilated, ycrcbMatErodedDilated, element);

            element.release();
        }

        if (dilateValue > 0) {
            this.element = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, new Size(dilateValue, dilateValue));
            Imgproc.dilate(ycrcbMatErodedDilated, ycrcbMatErodedDilated, element);

            element.release();
        }

        Core.inRange(ycrcbMatErodedDilated, lowerYCrCb, upperYCrCb, ycrcbBinaryMat);

        contours.clear();
        hierarchy.release();
        Imgproc.findContours(ycrcbBinaryMat, contours, hierarchy, Imgproc.RETR_LIST, Imgproc.CHAIN_APPROX_SIMPLE);
        contoursRects.clear();
        for (MatOfPoint points : contours) {
            contoursRects.add(Imgproc.boundingRect(points));
        }

        this.biggestRect = null;
        for (Rect rect : contoursRects) {
            if ((biggestRect == null) || (rect.area() > biggestRect.area())) {
                this.biggestRect = rect;
            }
        }

        input.copyTo(inputRects);
        if (biggestRect != null) {
            Imgproc.rectangle(inputRects, biggestRect, rectsColor, 4);
        }

        double x_coord = biggestRect.x;
        double y_coord = biggestRect.y;
        // 550, 330
        if (x_coord < 270) {
            telemetry.addLine("Go Left");
        } else if (x_coord > 370) {
            telemetry.addLine("Go Right");
        } else if (x_coord < 370 && x_coord > 270) {
            telemetry.addLine("SweetSpot");
        }

        if (y_coord < 270) {
            telemetry.addLine("Go Up");
        } else if (y_coord > 370) {
            telemetry.addLine("Go Down");
        } else if (y_coord < 370 && y_coord > 270) {
            telemetry.addLine("Perfect");
        }

        telemetry.addData("x", x_coord);
        telemetry.addData("y", y_coord);
        telemetry.update();
        return inputRects;
    }

    public int xCord() {
        return biggestRect.x;
    }

    public int yCord() {
        return biggestRect.y;
    }

}