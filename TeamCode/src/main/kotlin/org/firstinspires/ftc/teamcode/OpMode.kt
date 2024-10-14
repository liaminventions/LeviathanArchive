package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import dev.frozenmilk.mercurial.Mercurial
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem

@Suppress("unused")
@Mercurial.Attach
class OpMode : OpMode() {
    override fun init() {
        Mercurial.gamepad1.a
            .onTrue(IntakeSubsystem.simpleCommand())
    }

    override fun loop() {

    }
}
