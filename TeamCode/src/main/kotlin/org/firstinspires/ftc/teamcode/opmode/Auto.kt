package org.firstinspires.ftc.teamcode.opmode

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import net.unnamedrobotics.lib.command.instant
import net.unnamedrobotics.lib.opmode.DSLOpModeEx
import org.firstinspires.ftc.teamcode.Leviathan

@Autonomous(name = "Auto")
class Auto: DSLOpModeEx(true, {
    val robot = Leviathan(hardwareManager,hardwareMap)
    //val blueSide=false
    //val bsMul = if (blueSide) -1.0 else 1.0
    //fun pose(x: Number, y: Number, degrees: Angle): Pose {
    //    return Pose(x.toDouble() * bsMul, y, degrees * bsMul)
    //}
    //fun goto(goal: Pose, mul: Double = 1.0, stop: Boolean = true) {//= idler { _, _ ->
    //    val voltage = hardwareManager.voltage()
    //    val scale = 12.5 / voltage
    //    val pose = robot.odometry.getPose()
    //    val heading = robot.heading();

    //    var movement = Vector2(goal.x - pose.x, goal.y - robot.odometry.getPose().y) * 0.01 * mul

    //    if (movement.length > 1.0) movement = movement.normalized

    //    if (movement.length < 0.1) movement = movement.normalized * 0.1

    //    movement *= scale

    //    telemetry.addData("Movement", movement)
    //    telemetry.addData("Goal", goal)
    //    telemetry.addData("Heading", heading)

    //    val angleError = (heading - goal.angle).radians.normalize()
    //    val rotated = (movement).rotate(-heading.radians)

    //    telemetry.addData("Rotated", rotated)
    //    telemetry.addData("Pose", robot.odometry.getPose())
    //    telemetry.update()

    //    robot.dt.moveConjugateGradient(Vector2d(rotated.x * 2.1, rotated.y), angleError * -0.1 * mul)

    //    pose.distanceTo(goal) < 3.0 && abs(angleError) < Math.toRadians(2.0) && stop
    //}
    robot.init()
    val dt = robot.dt
    + instant {
        //telemetry.addLine(robot.odometry.heading().toString());
        //goto(pose(10.0, 0.0, 180.degrees), mul = 1.0)
        //robot.frontLeft.power=0.3
        //robot.frontRight.power=0.3
        //robot.backLeft.power=0.3
        //robot.backRight.power=0.3
        //telemetry.addLine("moving forward")
        //sleep(800)
        //telemetry.addLine("stopping")
        //robot.frontLeft.power=0.0
        //robot.frontRight.power=0.0
        //robot.backLeft.power=0.0
        //robot.backRight.power=0.0
        true
    }
})