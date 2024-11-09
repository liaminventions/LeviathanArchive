package org.firstinspires.ftc.teamcode

import net.unnamedrobotics.lib.hardware.HardwareManager
import net.unnamedrobotics.lib.subsystem.Subsystem
import org.firstinspires.ftc.teamcode.subsystem.ClawSubsystem
import org.firstinspires.ftc.teamcode.subsystem.DriveSubsystem

class SubsystemManager(
    hw: HardwareManager
) {
    private val hardwareMap = HardwareMap(hw)
    private val list: MutableList<Subsystem> = mutableListOf()

    fun init() {
        list.add(
            DriveSubsystem(
                hardwareMap.frontLeft, hardwareMap.frontRight, hardwareMap.backLeft, hardwareMap.backRight
            )
        )

        list.add(
            ClawSubsystem(
                hardwareMap.endEffectorServo,
                hardwareMap.colorSensor,
                hardwareMap.wristServo,
                hardwareMap.railServo,
                hardwareMap.pivotServo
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