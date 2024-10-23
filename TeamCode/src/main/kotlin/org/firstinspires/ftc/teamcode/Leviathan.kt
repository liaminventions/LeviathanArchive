package org.firstinspires.ftc.teamcode

import net.unnamedrobotics.lib.hardware.HardwareManager
import net.unnamedrobotics.lib.subsystem.Subsystem
import org.firstinspires.ftc.teamcode.subsystem.ArmSubsystem
import org.firstinspires.ftc.teamcode.subsystem.DriveSubsystem
import org.firstinspires.ftc.teamcode.subsystem.IntakeSubsystem

class Leviathan(hw: HardwareManager) {

    // --== HARDWARE ==--

    val frontLeft = hw.motor("frontLeft").brake(true)
    val frontRight = hw.motor("frontRight").brake(true)
    val backLeft = hw.motor("backLeft").brake(true)
    val backRight = hw.motor("backRight").brake(true)

    // --== SUBSYSTEMS ==--

    lateinit var drive: DriveSubsystem
    lateinit var arm: ArmSubsystem
    lateinit var intake: IntakeSubsystem

    var subsystems: List<Subsystem> = mutableListOf()

    fun init() {
        drive = DriveSubsystem(frontLeft, frontRight, backLeft, backRight)
//        arm = ArmSubsystem()
//        intake = IntakeSubsystem()

        subsystems += drive

        for (subsystem in subsystems) {
            subsystem.init()
        }
    }
}