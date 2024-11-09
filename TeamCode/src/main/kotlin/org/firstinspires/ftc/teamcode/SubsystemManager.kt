package org.firstinspires.ftc.teamcode

import net.unnamedrobotics.lib.hardware.HardwareManager
import net.unnamedrobotics.lib.subsystem.Subsystem
import org.firstinspires.ftc.teamcode.subsystem.ClawSubsystem
import org.firstinspires.ftc.teamcode.subsystem.DriveSubsystem

class SubsystemManager(
    hw: HardwareManager
) {
    private val hwMap = HardwareMap(hw)
    private val list: MutableList<Subsystem> = mutableListOf()

    fun init() {
        list.add(
            DriveSubsystem(
                hwMap.frontLeft, hwMap.frontRight, hwMap.backLeft, hwMap.backRight
            )
        )

        list.add(
            ClawSubsystem(
                hwMap.endEffectorServo,
                hwMap.colorSensor,
                hwMap.wristServo,
                hwMap.railServo,
                hwMap.pivotServo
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