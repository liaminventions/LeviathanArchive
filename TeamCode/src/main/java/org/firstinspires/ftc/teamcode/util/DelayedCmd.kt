package org.firstinspires.ftc.teamcode.util

import com.arcrobotics.ftclib.command.InstantCommand
import com.arcrobotics.ftclib.command.SequentialCommandGroup
import com.arcrobotics.ftclib.command.WaitCommand

/**
 * A command with a given delay afterwards
 *
 * @param toRun - The code to run before waiting
 * @param delay - The delay in milliseconds
 */
class DelayedCmd(toRun: Runnable, delay: Long): SequentialCommandGroup(InstantCommand(toRun), WaitCommand(delay))