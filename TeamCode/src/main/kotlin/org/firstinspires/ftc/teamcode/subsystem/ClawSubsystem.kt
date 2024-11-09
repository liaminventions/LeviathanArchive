package org.firstinspires.ftc.teamcode.subsystem

import net.unnamedrobotics.lib.command.Status
import net.unnamedrobotics.lib.control.controller.PIDController
import net.unnamedrobotics.lib.hardware.interfaces.ColorSensor
import net.unnamedrobotics.lib.hardware.interfaces.Servo
import net.unnamedrobotics.lib.subsystem.Subsystem

class ClawSubsystem(
    val endEffectorServo: Servo,
    val colorSensor: ColorSensor,

    val wristServo: Servo,

    val railServo: Servo,
    val pivotServo: Servo,

    ) : Subsystem() {
    lateinit var extensionPID: PIDController

    override fun end(status: Status) {
    }

    override fun init() {

    }

    override fun loop() {
    }

    override fun read() {
    }

    override fun write() {
    }
}