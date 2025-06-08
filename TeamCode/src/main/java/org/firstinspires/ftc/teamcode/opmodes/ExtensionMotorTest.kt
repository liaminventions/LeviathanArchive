package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple
import org.firstinspires.ftc.teamcode.lib.Encoder

@TeleOp(name = "Extension Motors Test", group = "Tuning")
class ExtensionMotorTest : OpMode() {
    lateinit var ext1: DcMotorEx
    lateinit var ext2: DcMotorEx
    lateinit var enc: Encoder
//    lateinit var ext3: DcMotorEx
    override fun init() {
        ext1 = motor("extension1")
        ext2 = motor("extension2")
//        ext3 = motor("extension3")
        ext1.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.FLOAT
        ext2.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.FLOAT
//        ext3.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.FLOAT
        ext1.direction = DcMotorSimple.Direction.FORWARD
        ext2.direction = DcMotorSimple.Direction.REVERSE
//        ext3.direction = DcMotorSimple.Direction.REVERSE
        enc = Encoder(ext1)
    }
    fun motor(name: String): DcMotorEx = hardwareMap.get(DcMotorEx::class.java, name)

    override fun loop() {
        telemetry.addData("enc", enc.getCounts())
        if (gamepad1.a) {
            ext1.power = 0.3
        } else {
            ext1.power = 0.0
        }
        if (gamepad1.b) {
            ext2.power = 0.3
        } else {
            ext2.power = 0.0
        }
//        if (gamepad1.x) {
//            ext3.power = 0.3
//        } else {
//            ext3.power = 0.0
//        }
        telemetry.update()
    }
}