package org.firstinspires.ftc.teamcode.math.localization;

import static java.lang.Math.cos;
import static java.lang.Math.sin;

import com.qualcomm.hardware.sparkfun.SparkFunOTOS;

import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.VecBuilder;
import edu.wpi.first.math.Vector;
import edu.wpi.first.math.estimator.PoseEstimator;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;

public class OTOSPoseEstimator extends PoseEstimator<SparkFunOTOS.Pose2D> {
    private ChassisSpeeds chassisSpeeds = new ChassisSpeeds();
    public OTOSPoseEstimator(SparkFunOTOS.Pose2D otosReading, Pose2d initialPose) {
        this(new OTOSKinematics(), otosReading, initialPose, VecBuilder.fill(0.1, 0.1, 0.1),
                VecBuilder.fill(0.45, 0.45, 1.0e9));
    }
    private OTOSPoseEstimator(OTOSKinematics kinematics, SparkFunOTOS.Pose2D otosReading, Pose2d initialPose, Matrix<N3, N1> stateStdDevs,
                              Matrix<N3, N1> visionMeasurementStdDevs) {
        super(kinematics, new OTOSOdometry(kinematics, otosReading, initialPose), stateStdDevs, visionMeasurementStdDevs);
    }

    public void updateVelocity(SparkFunOTOS.Pose2D velocity, SparkFunOTOS.Pose2D position) {
        // NOTE: REQUIRES otos init angular position to be 0 (angular offset should be set with initialPose constructor arg)
        var velX = (velocity.x * cos(-position.h) - velocity.y * sin(-position.h));
        var velY = (velocity.x * sin(-position.h) + velocity.y * cos(-position.h));
        chassisSpeeds = new ChassisSpeeds(velX, velY, velocity.h);
    }

    public void update(SparkFunOTOS.Pose2D wheelPositions) {
        super.update(new Rotation2d(wheelPositions.h), wheelPositions);
    }

    public ChassisSpeeds getFieldVelocity() {
        return ChassisSpeeds.fromRobotRelativeSpeeds(chassisSpeeds, getEstimatedPosition().getRotation());
    }
    public ChassisSpeeds getRobotVelocity() {
        return chassisSpeeds;
    }
}