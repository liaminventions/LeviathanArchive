package com.example.meepmeeptesting;

import static java.lang.Math.toRadians;

import com.acmerobotics.roadrunner.geometry.Pose2d;
import com.acmerobotics.roadrunner.geometry.Vector2d;

import org.rowlandhall.meepmeep.MeepMeep;
import org.rowlandhall.meepmeep.roadrunner.DefaultBotBuilder;
import org.rowlandhall.meepmeep.roadrunner.entity.RoadRunnerBotEntity;
import org.rowlandhall.meepmeep.roadrunner.trajectorysequence.sequencesegment.WaitSegment;

public class MeepMeepTesting2 {
    public static void main(String[] args) {
        MeepMeep meepMeep = new MeepMeep(800);

        Pose2d startPose = new Pose2d(-14, 63, toRadians(0));
        Pose2d chamberPose = new Pose2d(0,35,toRadians(90));

        double dPush = 55;
        double fSampleX = -42;
        double ss = 9.8;

        RoadRunnerBotEntity myBot = new DefaultBotBuilder(meepMeep)
                // Set bot constraints: maxVel, maxAccel, maxAngVel, maxAngAccel, track width
                .setConstraints(60, 60, toRadians(180), toRadians(180), 9.5)
                .setDimensions(16,18)
                .followTrajectorySequence(drive -> drive.trajectorySequenceBuilder(startPose)
//                        .lineToSplineHeading(chamberPose)
                        .splineToSplineHeading(chamberPose, toRadians(270))
                        .waitSeconds(.2)
                        .splineToConstantHeading(new Vector2d(-22,45),toRadians(180))
                        .splineToConstantHeading(new Vector2d(-35,34),toRadians(-90))
//                        .splineToConstantHeading(new Vector2d(-35,22),toRadians(-90))
                        .lineToConstantHeading(new Vector2d(-35,22))
                        .splineToConstantHeading(new Vector2d(fSampleX,12),toRadians(90))
                        .waitSeconds(0)
                        .lineToConstantHeading(new Vector2d(fSampleX,dPush+5))
                        .lineToConstantHeading(new Vector2d(fSampleX,12))
                        
                        .splineToConstantHeading(new Vector2d(fSampleX-ss,12),toRadians(-270))
                        .lineToConstantHeading(new Vector2d(fSampleX-ss,dPush))
                        .lineToConstantHeading(new Vector2d(fSampleX-ss,12))
//                        .lineToConstantHeading(new Vector2d(fSampleX-ss,12))

                        .splineToConstantHeading(new Vector2d(fSampleX-ss*2,12),toRadians(-270))
                        .lineToConstantHeading(new Vector2d(fSampleX-ss*2,dPush))
//                        .splineToConstantHeading(new Vector2d(fSampleX-ss*2,50),toRadians(90))
//                        .turn(toRadians(90))
//                        .splineToConstantHeading(new Vector2d(0.0, 48.0), toRadians(0.0))
//                        .splineToConstantHeading(new Vector2d(48.0, 0.0), toRadians(-90))
//                        .splineToConstantHeading(new Vector2d(0.0, -48.0), toRadians(-180))
//                        .splineToConstantHeading(new Vector2d(-48.0, 0.0), toRadians(90))

//                        .setReversed(true)
//                        .splineToSplineHeading(new Pose2d(22,50, toRadians(90)),toRadians(0))
//                        .splineToConstantHeading(new Vector2d(28,13),toRadians(180))
                        .build());


        meepMeep.setBackground(MeepMeep.Background.FIELD_INTOTHEDEEP_JUICE_DARK)
                .setDarkMode(true)
                .setBackgroundAlpha(0.95f)
                .addEntity(myBot)
                .start();
    }
}