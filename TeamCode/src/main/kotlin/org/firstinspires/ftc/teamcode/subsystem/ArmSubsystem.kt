package org.firstinspires.ftc.teamcode.subsystem

import net.unnamedrobotics.lib.command.Status
import net.unnamedrobotics.lib.control.controller.PIDController
import net.unnamedrobotics.lib.hardware.interfaces.Motor
import net.unnamedrobotics.lib.hardware.interfaces.Servo
import net.unnamedrobotics.lib.subsystem.Subsystem

class ArmSubsystem(
    val rotationMotor: Motor,
    val extensionMotor: Motor,
    val claw: Servo,
    val pivotLeft: Servo,
    val pivotRight: Servo
): Subsystem() {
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