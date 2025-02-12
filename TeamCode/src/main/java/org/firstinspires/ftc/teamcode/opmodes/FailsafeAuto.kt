package org.firstinspires.ftc.teamcode.opmodes
//
//import com.arcrobotics.ftclib.command.SequentialCommandGroup
//import com.arcrobotics.ftclib.command.WaitCommand
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous
//import org.firstinspires.ftc.teamcode.Leviathan
//import org.firstinspires.ftc.teamcode.cmd.auto.goto
//import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
//import org.firstinspires.ftc.teamcode.math.Pose2D
//import org.firstinspires.ftc.teamcode.states.Alliance
//import org.firstinspires.ftc.teamcode.states.EndEffectorState
//import org.firstinspires.ftc.teamcode.states.OpModeType
//
//open class FailsafeAuto(val alliance: Alliance): TurtlesOpMode() {
//    lateinit var robot: Leviathan
//
//    override fun initialize() {
//        robot = Leviathan(hardwareMap, telemetry, alliance, OpModeType.AUTO)
//
//        robot.init()
//
//        commandScheduler.schedule(
//            SequentialCommandGroup(
//                goto(Pose2D(10.0, 0.0, Math.toRadians(0.0)), false),
//                WaitCommand(200),
//                goto(Pose2D(0.0, -15.0, Math.toRadians(90.0)), false),
//                goto(Pose2D(0.0, -50.0, Math.toRadians(90.0)), false),
//                WaitCommand(200),
//                goto(Pose2D(-10.0, -50.0, Math.toRadians(0.0)), false),
//
//            )
//        )
//    }
//
//    override fun cycle() {
//    }
//
//    override fun runDuringInit() {
//        if (gamepad1.left_bumper) {
//            robot.endEffector.claw.set(EndEffectorState.ClawState.CLOSED)
//        }
//    }
//}
//
//@Autonomous(name = "RED 1+0 PARK")
//class RedAuto1 : PreloadParkAuto(Alliance.RED)
//
//
//@Autonomous(name = "BLUE 1+0 PARK")
//class BlueAuto1 : PreloadParkAuto(Alliance.RED)