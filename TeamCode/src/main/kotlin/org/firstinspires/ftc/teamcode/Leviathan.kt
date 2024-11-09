package org.firstinspires.ftc.teamcode

import net.unnamedrobotics.lib.hardware.HardwareManager

class Leviathan(hw: HardwareManager) {
    private var subsystemManager = SubsystemManager(hw)

    fun init() {
        subsystemManager.init()
    }
}
