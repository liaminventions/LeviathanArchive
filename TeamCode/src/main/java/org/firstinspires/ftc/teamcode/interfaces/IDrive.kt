package org.firstinspires.ftc.teamcode.interfaces

import org.firstinspires.ftc.teamcode.math.Vector2D

// class = Big boy interface with methods
// objects = Things we can get from anywhere
// interface = A shell of a class that you can implement later

interface IDrive {
    fun drive(movement: Vector2D, turnSpeed: Double)

    fun driveFieldRelative(movement: Vector2D, turnSpeed: Double, angle: Double) {
        val fieldRelative = movement.rotate(angle)

        drive(fieldRelative, turnSpeed)
    }
}