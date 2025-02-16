package com.example.meepmeeptesting;

import static java.lang.Math.toRadians;

import com.acmerobotics.roadrunner.geometry.Pose2d;

import org.rowlandhall.meepmeep.MeepMeep;
import org.rowlandhall.meepmeep.roadrunner.DefaultBotBuilder;
import org.rowlandhall.meepmeep.roadrunner.entity.RoadRunnerBotEntity;

public class MeepMeepTesting {
    public static void main(String[] args) {
        MeepMeep meepMeep = new MeepMeep(800);

        Pose2d startPose = new Pose2d(38, 63, toRadians(0));
        double startLeftX = 38.0;
        Double startRightX = -36.0;
        double startY = 63.0;
        double startH = toRadians(0.0);

        Pose2d startTurnPose = new Pose2d(startPose.getX(), startPose.getY()-15, toRadians(0));
        Pose2d readyPushPose = new Pose2d(35.0,12.0, toRadians(-90.0));
        Pose2d pushFirstSamplePose = new Pose2d(readyPushPose.getX()+12.0,readyPushPose.getY(), toRadians(-90));
        Pose2d readyPushFirstInNetPose = new Pose2d(pushFirstSamplePose.getX(),pushFirstSamplePose.getY()+24.0,toRadians(-90));
        Pose2d pushFirstInNetPose = new Pose2d(55,55, toRadians(-135));
        Pose2d readyPushSecondSamplePose = new Pose2d(startPose.getX(), readyPushPose.getY(), toRadians(-90));
        Pose2d pushSecondSamplePose = new Pose2d(readyPushSecondSamplePose.getX()+20, readyPushSecondSamplePose.getY(), toRadians(-90.0));
        Pose2d pushInNetPose = new Pose2d(pushSecondSamplePose.getX(), startPose.getY()-8, toRadians(-90.0));
        Pose2d pushThirdSamplePose = new Pose2d(pushSecondSamplePose.getX()+5.0, pushSecondSamplePose.getY(), toRadians(-90.0));
        Pose2d pushThirdInNetPose = new Pose2d(pushThirdSamplePose.getX(), pushInNetPose.getY(), toRadians(-90));

        RoadRunnerBotEntity myBot = new DefaultBotBuilder(meepMeep)
                // Set bot constraints: maxVel, maxAccel, maxAngVel, maxAngAccel, track width
                .setConstraints(60, 60, toRadians(180), toRadians(180), 9.5)
                .setDimensions(16,18)
                .followTrajectorySequence(drive -> drive.trajectorySequenceBuilder(startPose)
                        .lineToLinearHeading(startTurnPose)
                        .turn(toRadians(-90.0))
                        .lineToLinearHeading(readyPushPose)
                        .lineToLinearHeading(pushFirstSamplePose)
                        .lineToLinearHeading(readyPushFirstInNetPose)
                        .lineToLinearHeading(pushFirstInNetPose)
                        .lineToLinearHeading(readyPushSecondSamplePose)
                        .lineToLinearHeading(pushSecondSamplePose)
                        .lineToLinearHeading(pushInNetPose)
                        .lineToLinearHeading(pushSecondSamplePose)
                        .lineToLinearHeading(pushThirdSamplePose)
                        .lineToLinearHeading(pushThirdInNetPose)
                        .lineToLinearHeading(new Pose2d(pushThirdInNetPose.getX()-22, startY-50.0, startH))
                        .lineToLinearHeading(new Pose2d(startLeftX-10.0, startY-50.0, startH))
                        .build());


        meepMeep.setBackground(MeepMeep.Background.FIELD_INTOTHEDEEP_JUICE_DARK)
                .setDarkMode(true)
                .setBackgroundAlpha(0.95f)
                .addEntity(myBot)
                .start();
    }
}