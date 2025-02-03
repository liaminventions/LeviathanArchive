package org.firstinspires.ftc.teamcode.util

import com.qualcomm.robotcore.hardware.DigitalChannel

class BLColor(val pin0: DigitalChannel, val pin1: DigitalChannel) {
    enum class Color(val first: Boolean, val second: Boolean) {
        YELLOW(true, true),
        RED(false, true),
        BLUE(true, false),
        NONE(false, false);

        companion object {
            fun get(first: Boolean, second: Boolean): Color {
                return Color.entries.stream().filter { return@filter it.first == first && it.second == second }.findFirst().get()
            }
        }
    }
    val color: Color
        get() {
            return Color.get(pin0.state, pin1.state)
        }

}