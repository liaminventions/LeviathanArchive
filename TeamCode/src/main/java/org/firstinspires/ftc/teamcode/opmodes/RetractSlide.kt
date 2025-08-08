package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple
import org.firstinspires.ftc.teamcode.lib.Encoder

@TeleOp(name = "Retract Slide")
class RetractSlide : OpMode() {
    lateinit var ext1: DcMotorEx
    lateinit var ext2: DcMotorEx
    lateinit var arm: DcMotorEx
    lateinit var armenc: Encoder
    lateinit var enc: Encoder
//    lateinit var ext3: DcMotorEx
    override fun init() {
        ext1 = motor("extension1")
        ext2 = motor("extension2")
        arm = motor("arm")
        armenc = Encoder(arm)
        armenc.reset()
//        ext3 = motor("extension3")
        ext1.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.FLOAT
        ext2.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.FLOAT
        arm.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.FLOAT
//        ext3.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.FLOAT
        ext1.direction = DcMotorSimple.Direction.FORWARD
        ext2.direction = DcMotorSimple.Direction.REVERSE
//        ext3.direction = DcMotorSimple.Direction.REVERSE
        enc = Encoder(ext1)
    }
    fun motor(name: String): DcMotorEx = hardwareMap.get(DcMotorEx::class.java, name)

    override fun loop() {
        telemetry.addData("enc", enc.getCounts())
        telemetry.addData("armenc", enc.getCounts())
        if (gamepad1.b) {
            ext1.power = 0.8
            ext2.power = 0.8
        } else if (gamepad1.a) {
            ext1.power = -0.8
            ext2.power = -0.8
        } else if (gamepad1.dpad_up) {
                arm.power = 0.8
        } else if(gamepad1.dpad_down) {
            arm.power = -0.8
        }else if (gamepad1.x) {
                armenc.reset()
        } else {
            ext1.power = 0.0
            ext2.power = 0.0
            arm.power = 0.0
        }
        telemetry.update()
    }
}