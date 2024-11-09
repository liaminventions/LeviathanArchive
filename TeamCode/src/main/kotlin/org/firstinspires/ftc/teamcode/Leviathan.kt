package org.firstinspires.ftc.teamcode

import net.unnamedrobotics.lib.hardware.HardwareManager
import net.unnamedrobotics.lib.subsystem.Subsystem
import org.firstinspires.ftc.teamcode.subsystem.ClawSubsystem
import org.firstinspires.ftc.teamcode.subsystem.DriveSubsystem
import org.firstinspires.ftc.teamcode.subsystem.IntakeSubsystem

class Leviathan(hw: HardwareManager) {

    // --== HARDWARE ==--

    private val frontLeft = hw.motor("frontLeft").brake(true)
    private val frontRight = hw.motor("frontRight").brake(true)
    private val backLeft = hw.motor("backLeft").brake(true)
    private val backRight = hw.motor("backRight").brake(true)

    // --== SUBSYSTEMS ==--

    private lateinit var drive: DriveSubsystem
    lateinit var arm: ClawSubsystem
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