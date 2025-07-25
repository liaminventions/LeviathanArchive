package org.firstinspires.ftc.teamcode.opmodes
//
//import com.arcrobotics.ftclib.command.Command
//import com.arcrobotics.ftclib.command.ParallelCommandGroup
//import com.arcrobotics.ftclib.command.SequentialCommandGroup
//import com.arcrobotics.ftclib.command.WaitCommand
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous
//import org.firstinspires.ftc.teamcode.Commands
//import org.firstinspires.ftc.teamcode.Leviathan
//import org.firstinspires.ftc.teamcode.Traj
//import org.firstinspires.ftc.teamcode.cmd.auto.go
//import org.firstinspires.ftc.teamcode.cmd.auto.goto
//import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
//import org.firstinspires.ftc.teamcode.math.Pose2D
//import org.firstinspires.ftc.teamcode.states.Alliance
//import org.firstinspires.ftc.teamcode.states.ElbowState
//import org.firstinspires.ftc.teamcode.states.EndEffectorState
//import org.firstinspires.ftc.teamcode.states.HighLow
//import org.firstinspires.ftc.teamcode.states.OpModeType
//import org.firstinspires.ftc.teamcode.states.Side
//import org.firstinspires.ftc.teamcode.states.SlideState
//import org.firstinspires.ftc.teamcode.tuning.PoseTuning
//
//open class HighBasketAuto(val alliance: Alliance, val side: Side): TurtlesOpMode() {
//    lateinit var robot: Leviathan
//    lateinit var cmds: Commands
//    lateinit var traj: Traj
//
//    override fun initialize() {
//        robot = Leviathan(hardwareMap, telemetry, alliance, OpModeType.AUTO, side)
//        cmds = Commands(robot, driver, alliance)
//        traj = Traj(robot, alliance, side)
//        val config = PoseTuning
//
//        fun goBasket() = cmds.gotoBasket(HighLow.HIGH).alongWith(SequentialCommandGroup(
//            go(config.highbasketPose),
//            WaitCommand(200)
//        ))
//
//        fun getDown(toRun: Command) = cmds.placeInBasket().andThen(
//                cmds.getDown().alongWith(toRun))
//
//        fun parkFromBasket() = SequentialCommandGroup(
//            cmds.placeInBasket(),
//            ParallelCommandGroup(
//                cmds.skewMid(),
//                cmds.setSlide(SlideState.IN),
//                traj.parkLeftOld()
//            )
//        )
//
//        robot.init()
//        commandScheduler.schedule(
//            cmds.preloadInit().andThen(
//            SequentialCommandGroup(
//                // go to high basket with preload
//                goBasket(),
//                getDown(go(config.firstSamplePose)),
//                cmds.grab(),
//                goBasket(),
//                parkFromBasket()
//            )
//        ))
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
//@Autonomous(name = "RED 1+1 HIGH BASKET LEFT (untested)")
//class HBRedAutoLeft : PreloadParkAuto(Alliance.RED, Side.LEFT)
//
//@Autonomous(name = "BLUE 1+1 HIGH BASKET LEFT (untested)")
//class HBBlueAutoLeft : PreloadParkAuto(Alliance.RED, Side.LEFT)
//
//@Autonomous(name = "RED 1+1 HIGH BASKET RIGHT (untested)")
//class HBRedAutoRight : PreloadParkAuto(Alliance.RED, Side.RIGHT)
//
//@Autonomous(name = "BLUE 1+1 HIGH BASKET RIGHT (untested)")
//class HBBlueAutoRight : PreloadParkAuto(Alliance.RED, Side.RIGHT)
