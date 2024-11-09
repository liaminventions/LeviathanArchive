package org.firstinspires.ftc.teamcode.opmode

import net.unnamedrobotics.lib.opmode.OpModeEx
import org.firstinspires.ftc.teamcode.Leviathan

class Teleop: OpModeEx() {
    lateinit var robot: Leviathan

    override fun prerun() {
        robot = Leviathan(hardwareManager)
    }

    override fun run() {
        TODO("Not yet implemented")
    }
}