package org.firstinspires.ftc.teamcode.opmodes

import com.arcrobotics.ftclib.command.CommandScheduler
import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.gamepad.GamepadKeys
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.DriveCommand
import org.firstinspires.ftc.teamcode.Leviathan
import org.firstinspires.ftc.teamcode.lib.TurtlesOpMode
import org.firstinspires.ftc.teamcode.util.EndEffectorState

@TeleOp(name = "Driver Controlled", group = "testing")
class DriverControlled: TurtlesOpMode() {   
    lateinit var robot: Leviathan
    lateinit var macros: Macros

    override fun initialize() {
        robot = Leviathan(
            hardwareMap,
            telemetry
        )

        robot.init()
        //robot.elbow.changeState(ElbowState.INIT)
        commandScheduler.schedule(DriveCommand(driver, robot.drive))
        macros = Macros(robot, commandScheduler, driver, this)
        macros.invoke(Macro.Init) // make sure this doesn't run on INIT

        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(
            InstantCommand({
                println("left bumper pressed")
                robot.endEffector.wrist.set(EndEffectorState.WristState.HORIZONTAL)
            }, robot.endEffector)
        )
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(
            InstantCommand({
                println("right bumper pressed")
                robot.endEffector.wrist.set(EndEffectorState.WristState.VERTICAL)
            }, robot.endEffector)
        )
        driver.getGamepadButton(CROSS).whenPressed(
            InstantCommand({
                macros.invoke(Macro.Intake)
            })
        )
        driver.getGamepadButton(CIRCLE).whenPressed(
            InstantCommand({
                robot.endEffector.claw.toggle()
            }, robot.endEffector)
        )
        /*driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(
            InstantCommand({
                robot.endEffector.wrist.adjust(wristChangeAmount)
            })
        )
        driver.getGamepadButton((GamepadKeys.Button.LEFT_BUMPER)).whenPressed(
            InstantCommand({
                robot.endEffector.wrist.adjust(-wristChangeAmount)
            })
        )*/
    }

    override fun cycle() {
    }
}