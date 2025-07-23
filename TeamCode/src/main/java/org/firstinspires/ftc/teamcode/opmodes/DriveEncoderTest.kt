package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.InstantCommand
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Commands
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.states.Alliance

@TeleOp(name = "DT Encoder Test", group = "Tuning")
class DriveEncoderTest(
    //private val alliance: Alliance? = null
): TurtlesOpMode() {
    lateinit var robot: Leviathan
    lateinit var cmds: Commands

    override fun initialize() {
        robot = Leviathan(hardwareMap, telemetry, null, side = null)
        robot.init()
        cmds = Commands(robot, driver, null)
        robot.slide.defaultCommand = cmds.telescopeAdjustCommand(telescopeChangeAmount)
    }

    override fun cycle() {
        telemetry.addData("fl enc:", robot.frontLeft.currentPosition)
        telemetry.addData("fr enc:", robot.frontRight.currentPosition)
        telemetry.addData("bl enc:", robot.backLeft.currentPosition)
        telemetry.addData("br enc:", robot.backRight.currentPosition)
    }

    override fun runDuringInit() {
    }
}