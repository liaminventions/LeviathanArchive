package org.firstinspires.ftc.teamcode.util

import kotlin.math.abs

/**
 * some servo utilities
 *
 * !! DO NOT USE !!
 * todo: make it work
 */
class ServoUtils {
    companion object {
        /**
         * checks if a servo has finished moving
         *
         * @param startPosition the start position in degrees
         * @param targetPosition the target position in degrees (mostly you can just set this to YOURSERVO.position)
         * @param movementTimePerUnit the servo's speed in ms/deg
         * @param startTime the system time when the servo started moving
         *
         * @sample org.firstinspires.ftc.teamcode.samples.ServoFinishSample
         */
        fun hasServoFinished(
            startPosition: Double,
            targetPosition: Double,
            movementTimePerUnit: Double,
            startTime: Long
        ): Boolean = System.currentTimeMillis() - startTime >= abs(targetPosition - startPosition) * movementTimePerUnit
    }
}