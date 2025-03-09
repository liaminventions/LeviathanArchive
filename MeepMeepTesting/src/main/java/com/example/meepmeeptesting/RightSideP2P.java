package com.example.meepmeeptesting;

import static java.lang.Math.PI;
import static java.lang.Math.clamp;
import static java.lang.Math.toRadians;

import com.acmerobotics.roadrunner.geometry.Pose2d;
import com.acmerobotics.roadrunner.geometry.Vector2d;

import org.rowlandhall.meepmeep.MeepMeep;
import org.rowlandhall.meepmeep.roadrunner.DefaultBotBuilder;
import org.rowlandhall.meepmeep.roadrunner.entity.RoadRunnerBotEntity;

public class RightSideP2P {
    public static void main(String[] args) {
        MeepMeep meepMeep = new MeepMeep(800);

        Pose2d startPose = new Pose2d(-14, 63, toRadians(0));
        Pose2d chamberPose = new Pose2d(0,35,toRadians(90));

        double dPush = 55;
        double ss = 9.8;
        double fSampleX = -45;
        double sSampleX = fSampleX-ss;
        double tSampleX = -62;

        Pose2d getSpecimenPose = new Pose2d(-38, 62, toRadians(-90));
        Pose2d readyGetSpecimenPose = new Pose2d(getSpecimenPose.getX(), getSpecimenPose.getY()-12, getSpecimenPose.getHeading());

        RoadRunnerBotEntity myBot = new DefaultBotBuilder(meepMeep)
                // Set bot constraints: maxVel, maxAccel, maxAngVel, maxAngAccel, track width
                .setConstraints(100, 100, toRadians(180), toRadians(180), 9.5)
                .setDimensions(16,18)
                .followTrajectorySequence(drive -> drive.trajectorySequenceBuilder(startPose)
//                        .lineToSplineHeading(chamberPose)
                        .lineToLinearHeading(chamberPose)
                        .lineToConstantHeading(new Vector2d(-35,45))
                        .lineToConstantHeading(new Vector2d(-35,12))
                        .lineToConstantHeading(new Vector2d(fSampleX,12))
                        .lineToConstantHeading(new Vector2d(fSampleX,dPush+5))
                        .lineToConstantHeading(new Vector2d(fSampleX,12))
                        .lineToConstantHeading(new Vector2d(sSampleX,12))
                        .lineToConstantHeading(new Vector2d(sSampleX,dPush))
                        .lineToConstantHeading(new Vector2d(sSampleX,12))
                        .lineToConstantHeading(new Vector2d(tSampleX,12))
                        .lineToConstantHeading(new Vector2d(tSampleX,dPush))
                        .lineToLinearHeading(readyGetSpecimenPose)
                        .lineToConstantHeading(getSpecimenPose.vec())
                        .lineToLinearHeading(new Pose2d(chamberPose.getX()-2,chamberPose.getY(),chamberPose.getHeading()))
                        .lineToLinearHeading(readyGetSpecimenPose)
                        .lineToConstantHeading(getSpecimenPose.vec())
                        .lineToLinearHeading(new Pose2d(chamberPose.getX()-4,chamberPose.getY(),chamberPose.getHeading()))
                        .lineToLinearHeading(readyGetSpecimenPose)
                        .lineToConstantHeading(getSpecimenPose.vec())
                        .lineToLinearHeading(new Pose2d(chamberPose.getX()-6,chamberPose.getY(),chamberPose.getHeading()))
                        .lineToLinearHeading(getSpecimenPose)
                        .build());


        meepMeep.setBackground(MeepMeep.Background.FIELD_INTOTHEDEEP_JUICE_DARK)
                .setDarkMode(true)
                .setBackgroundAlpha(0.95f)
                .addEntity(myBot)
                .start();
    }
}