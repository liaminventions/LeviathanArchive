package org.firstinspires.ftc.teamcode.util

/**
 * A Timer with utilities for delta time and elapsed time
 */
class Timer {

    /**
     * The time in seconds since the last call of [update]
     */
    var deltaTime: Double = 0.02

    /**
     * The total amount of time in seconds since the timer was created
     */
    var elapsedTime: Double = 0.0

    /**
     * The time of the previous loop
     */
    var lastTime = System.currentTimeMillis()

    /**
     * Resets the timer
     */
    fun reset() {
        lastTime = System.currentTimeMillis()
        elapsedTime = 0.0
        deltaTime = 0.02
    }

    var previousDeltaTime = 0.0
    /**
     * Updates the timer
     */
    fun update() {
        val curTime = System.currentTimeMillis()
        deltaTime = (curTime - lastTime) / 1000.0
        if(deltaTime == 0.0) {
            deltaTime = if(previousDeltaTime == 0.0) 0.02 else previousDeltaTime
        }
        lastTime = curTime
        elapsedTime += deltaTime
    }
}