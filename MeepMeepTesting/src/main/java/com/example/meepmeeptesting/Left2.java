package com.example.meepmeeptesting;

import static java.lang.Math.toRadians;

import com.acmerobotics.roadrunner.geometry.Pose2d;
import com.acmerobotics.roadrunner.geometry.Vector2d;

import org.rowlandhall.meepmeep.MeepMeep;
import org.rowlandhall.meepmeep.roadrunner.DefaultBotBuilder;
import org.rowlandhall.meepmeep.roadrunner.entity.RoadRunnerBotEntity;

public class Left2 {
    // NOTE: WIP
    public static void main(String[] args) {
        MeepMeep meepMeep = new MeepMeep(800);

        Pose2d initPose = new Pose2d(33.25, 60.0, toRadians(0.0));

        Pose2d startTurnPose = new Pose2d(initPose.getX(), initPose.getY() - 15, toRadians(0.0));
        Pose2d readyPushPose = new Pose2d(35.0, 12.0, toRadians(-90.0));
        Pose2d pushFirstSamplePose = new Pose2d(readyPushPose.getX() + 12.0, readyPushPose.getY(), toRadians(-90.0));
        Pose2d readyPushFirstInNetPose = new Pose2d(pushFirstSamplePose.getX(), pushFirstSamplePose.getY() + 24.0, toRadians(-90.0));
        Pose2d pushFirstInNetPose= new Pose2d(54.0, 54.0, toRadians(-135.0));
        Pose2d readyPushSecondSamplePose = new Pose2d(initPose.getX(), readyPushPose.getY(), toRadians(-90.0));
        Pose2d pushSecondSamplePose = new Pose2d(pushFirstSamplePose.getX()+5, readyPushSecondSamplePose.getY(), toRadians(-90.0));
        Pose2d pushThirdSamplePose = new Pose2d(pushSecondSamplePose.getX() + 8.0, pushSecondSamplePose.getY(), toRadians(-90.0));


        RoadRunnerBotEntity myBot = new DefaultBotBuilder(meepMeep)
                // Set bot constraints: maxVel, maxAccel, maxAngVel, maxAngAccel, track width
                .setConstraints(82, 60, Math.toRadians(180), Math.toRadians(180), 10.25)
                .followTrajectorySequence(drive -> drive.trajectorySequenceBuilder(initPose)
                        .lineToSplineHeading(new Pose2d(initPose.getX()+10.0, initPose.getY(), initPose.getHeading()))
                        .lineToSplineHeading(startTurnPose)
//                        .lineToSplineHeading(new Pose2d(startTurnPose.getX(),startTurnPose.getY(),toRadians(-90.0)))
                        .lineToSplineHeading(readyPushPose)
                        .lineToSplineHeading(pushFirstSamplePose)
                        .lineToSplineHeading(readyPushFirstInNetPose)
                        .lineToSplineHeading(pushFirstInNetPose)
                        .lineToSplineHeading(readyPushSecondSamplePose)
                        .lineToSplineHeading(pushSecondSamplePose)
                        .lineToSplineHeading(readyPushFirstInNetPose)
                        .lineToSplineHeading(pushFirstInNetPose)
                        .lineToSplineHeading(pushSecondSamplePose)
                        .lineToSplineHeading(pushThirdSamplePose)
                        .lineToSplineHeading(pushFirstInNetPose)
                        .build());


        meepMeep.setBackground(MeepMeep.Background.FIELD_INTOTHEDEEP_JUICE_DARK)
                .setDarkMode(true)
                .setBackgroundAlpha(0.95f)
                .addEntity(myBot)
                .start();
    }
}