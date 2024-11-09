package org.firstinspires.ftc.teamcode

import net.unnamedrobotics.lib.hardware.HardwareManager
import net.unnamedrobotics.lib.subsystem.Subsystem
import org.firstinspires.ftc.teamcode.subsystem.ClawSubsystem
import org.firstinspires.ftc.teamcode.subsystem.DriveSubsystem

class SubsystemManager(
    hw: HardwareManager
) {
    private val hardware = Hardware(hw)
    private val list: MutableList<Subsystem> = mutableListOf()

    fun init() {
        list.add(
            DriveSubsystem(
                hardware.frontLeft, hardware.frontRight, hardware.backLeft, hardware.backRight
            )
        )

        list.add(
            ClawSubsystem(
                hardware.endEffectorServo,
                hardware.colorSensor,
                hardware.wristServo,
                hardware.railServo,
                hardware.pivotServo
            )
        )

        for (subsystem in list) {
            subsystem.init()
        }
    }

    fun get(): List<Subsystem> {
        return list
    }
}