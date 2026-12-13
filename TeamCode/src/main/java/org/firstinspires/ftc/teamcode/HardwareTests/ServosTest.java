package org.firstinspires.ftc.teamcode.HardwareTests;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp (name = "Servos Test", group = "Linear OpMode")
public class ServosTest extends LinearOpMode {
    private Servo stopper;
    private Servo flowerBarLeft;
    private Servo flowerBarRight;

    @Override
    public void runOpMode() {


// Hardware get info stuff
        stopper = hardwareMap.get(Servo.class, "stopper");
        flowerBarLeft = hardwareMap.get(Servo.class, "flowerBarLeft");
        flowerBarRight = hardwareMap.get(Servo.class, "flowerBarRight");


        waitForStart();
        if (opModeIsActive()) {
            while (opModeIsActive()) {

                // Servo Open
                if (gamepad1.a) {
                    stopper.setPosition(0);

                    //raise bar
                    flowerBarRight.setPosition(0.8);
                    flowerBarLeft.setPosition(0.8);
                }
                if (gamepad1.b) {
                    stopper.setPosition(0.5);

                    //lower bar
                    flowerBarRight.setPosition(0);
                    flowerBarLeft.setPosition(0);

                }
                telemetry.update();
            }
        }
    }
}
