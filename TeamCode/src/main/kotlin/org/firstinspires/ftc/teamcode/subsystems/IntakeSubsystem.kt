package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.DcMotorEx
import dev.frozenmilk.dairy.core.FeatureRegistrar
import dev.frozenmilk.dairy.core.dependency.Dependency
import dev.frozenmilk.dairy.core.dependency.annotation.SingleAnnotation
import dev.frozenmilk.dairy.core.wrapper.Wrapper
import dev.frozenmilk.mercurial.commands.Lambda
import dev.frozenmilk.mercurial.subsystems.Subsystem
import java.lang.annotation.Inherited

object IntakeSubsystem : Subsystem {
    @Target(AnnotationTarget.CLASS)
    @Retention(AnnotationRetention.RUNTIME)
    @MustBeDocumented
    @Inherited
    annotation class Attach

    // Subsystems use the core Feature system of Dairy to be attached to OpModes
    // we need to set up the dependencies, which at its simplest looks like this
    override var dependency: Dependency<*> = Subsystem.DEFAULT_DEPENDENCY and
            // this is the standard attach annotation that is recommended for features
            // if you are using other features, you should add them as
            // dependencies as well
            // you can also use the annotation to set up and manage
            // declarative settings for your subsystem, if desired
            SingleAnnotation(Attach::class.java)

    // SubsystemObjectCells get eagerly reevaluated at the start of every OpMode, if this subsystem is attached
    // this means that we can always rely on motor to be correct and up-to-date for the current OpMode
    // this can also work with Calcified
    // the subsystemCell function is used to reduce the boilerplate of setting up a SubsystemObjectCell
    private val motor by subsystemCell {
        FeatureRegistrar.activeOpMode.hardwareMap.get(DcMotorEx::class.java, "")
    }

    override fun cleanup(opMode: Wrapper) {}

    fun simpleCommand(): Lambda {
        // we need to give commands names
        // names help to give helpful error messages when something goes wrong in your command
        // Mercurial will automatically rename your command to match the standard convention
        // learn more about names and error messages in the names and messages overview
        return Lambda("simple")
            .addRequirements(IntakeSubsystem)
//            .setInit { JavaSubsystem.getMotor().power = 0.4 }
            .setEnd { interrupted: Boolean? ->
//                if (!interrupted!!) JavaSubsystem.getMotor().power = 0.0
            }
    }
}