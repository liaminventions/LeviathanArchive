package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.EndEffectorState
import org.firstinspires.ftc.teamcode.vision.CameraDetectionPipeline

@TeleOp(name="Camera Test")
class CameraTest : TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands
    val pipeline = CameraDetectionPipeline()
    override fun initialize() {
        robot = Leviathan(hardwareMap,telemetry)
        robot.init()
        robot.cam.setPipeline(pipeline)
        robot.openCam(telemetry)
        robot.endEffector.skew.set(EndEffectorState.SkewState.DOWN)
    }

    override fun cycle() {
        when(pipeline.objectPosition) {
            CameraDetectionPipeline.Position.LEFT ->
                robot.endEffector.diff.setDiff(-robot.endEffector.diff.skew,robot.endEffector.config.twist45)
            CameraDetectionPipeline.Position.CENTER ->
                robot.endEffector.diff.set(EndEffectorState.WristState.HORIZONTAL)
            CameraDetectionPipeline.Position.RIGHT ->
                robot.endEffector.diff.setDiff(robot.endEffector.diff.skew,robot.endEffector.config.twist45)
            CameraDetectionPipeline.Position.UNKNOWN -> {}
        }
    }

    override fun runDuringInit() {
    }

    override fun done() {
        robot.cam.stopStreaming()
    }
}