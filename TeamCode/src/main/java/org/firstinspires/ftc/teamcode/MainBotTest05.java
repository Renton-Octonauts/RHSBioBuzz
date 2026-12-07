package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.hardware.camera.CameraCompatibilityManager;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.paths.interpolator.Interpolator;

// Write code
// Get current x, y, z position
// Divide field into 4 parts
// If bot in x part, then go to blank position
// Find right postion

// All of this is in reference to ths visulizer
// Red position bottom Left (57.45, 24.15, 90)
// Blue position bottom Right (84.64, 24.15, 90)
// Red position top left (57.35, 114.45, 270)
// Blue Position top right (84.16, 113.66, 270)
// If in middle of hive, LED = red on switch TODO


@TeleOp (name = "MainBotTest05", group = "Linear OpMode")
public class MainBotTest05 extends LinearOpMode {

    private Follower follower;

    private DcMotor frontLeft;
    private DcMotor backLeft;
    private DcMotor frontRight;
    private DcMotor backRight;

    private DcMotorEx flyWheel;
    private DcMotorEx midIntake;
    private DcMotorEx mainIntake;
    private Servo stopper;

    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose redPosBottomLeft = poseFactory.of(57.45, 24.15, 90);
    private final Pose bluePosBottomRight = poseFactory.of(84.64, 24.15, 90);
    private final Pose redPosTopLeft = poseFactory.of(57.35, 114.45, 270);
    private final Pose bluePosTopRight = poseFactory.of(84.16, 113.66, 270);
    private Pose currentPose = poseFactory.of(follower.pose().x(), follower.pose().y(), follower.pose().heading());


    @Override
    public void runOpMode() {

        double Strafe = 0;
        float Drive = 0;
        float Rotate = 0;

        final int middleOfField 70;
   //     final int bottomFieldStart 0;
   //     final int rightFieldStart 0;
   //     final int leftFieldStartX 0;

        boolean ServoOpen = false;
        double ServoPosClosed = 0.4; // Change this Varible to the servos closed position
        double ServoPosOpen = 0; // Change this varible to the Servos opened position
        int LanchVeloMin = 1700; // This is the velocity of which you want the balls to shoot at
        int StrongMotorPower = 1; // This controls the middle intake and how fast they run (Max Power)(Dont Change)
        double MidMotorPower = 0.8; // This controls the middle intake and how fast they run (Mid Power) (Change this if you want to change shooting intake speed)
        int WeakMotorPower = 0; // This controls the middle intake and how fast they run (No Power)(Dont Change)
        double servoDownLeft = 0.68;
        double servoDownRight = 0.32; // If right is a higher number then it will go higher
        double servoUpLeft = 0.15;
        double servoUpRight = 0.85;


// Hardware get info stuff

        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        flyWheel = hardwareMap.get(DcMotorEx.class, "flyWheel");

        stopper = hardwareMap.get(Servo.class, "stopper");
        midIntake = hardwareMap.get(DcMotorEx.class, "midIntake");
        mainIntake = hardwareMap.get(DcMotorEx.class, "mainIntake");
        flowerBarLeft = hardwareMap.get(Servo.class, "flowerBarLeft");
        flowerBarRight = hardwareMap.get(Servo.class, "flowerBarRight");


        frontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        flyWheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        midIntake.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        mainIntake.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        follower.update();


        waitForStart();
        if (opModeIsActive()) {
            flowerBarLeft.setPosition(servoUpLeft);
            flowerBarRight.setPosition(servoUpRight);
            while (opModeIsActive()) {

                telemetry.addLine("Down Dpad - Keep balls");
                telemetry.addLine("Up Dpad - Shoots balls");
                telemetry.addLine("Right bumper - Stop Intake");
                telemetry.addLine("Left bumper - Spit out balls");
                telemetry.addLine("A button - bar Up ");
                telemetry.addLine("B button - barDown");
                telemetry.addLine("X button - autoSnap Nearest");
                telemetry.addLine("TesterUpdate");

                currentPose = poseFactory.of(follower.pose().x(), follower.pose().y(), follower.pose().heading());

                follower.update();
           //     Scheduler.execute();

                telemetry.addData("x", follower.pose().x());
                telemetry.addData("y", follower.pose().y());
                telemetry.addData("heading", follower.pose().heading());


                telemetry.addLine();
                flyWheel.setPower(StrongMotorPower);
                midIntake.setPower(MidMotorPower);
                mainIntake.setPower(0.3);
                flyWheel.setDirection(DcMotorSimple.Direction.REVERSE);

                frontLeft.setPower(Strafe * 1 + Drive * 1 + Rotate * -1);
                backLeft.setPower(Strafe * 1 + Drive * 1 + Rotate * 1);
                frontRight.setPower(Strafe * 1 + Drive * -1 + Rotate * -1);
                backRight.setPower(Strafe * 1 + Drive * -1 + Rotate * 1);
                Drive = gamepad1.left_stick_y * 1;
                Rotate = gamepad1.left_stick_x * 1;
                Strafe = gamepad1.right_stick_x * -1;

                // Fly Wheel controls (Dpad up, Dpad down)


                if (gamepad1.dpad_up) {
                    timer.reset();
                    flyWheel.setVelocity(LanchVeloMin);
                    flyWheel.setDirection(DcMotorSimple.Direction.REVERSE);
                    midIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    mainIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    mainIntake.setPower(StrongMotorPower);

                    if (flyWheel.getVelocity() >= LanchVeloMin) {
                        flyWheel.setVelocity(LanchVeloMin);
                        midIntake.setPower(MidMotorPower); //Fast intake
                        //         stopper.setPosition(ServoPosOpen); // Open Pos
                        ServoOpen = true;
                        telemetry.addLine("Shooting");
                    }
                }
                if (gamepad1.dpad_down) {
                    flyWheel.setVelocity(LanchVeloMin - 150);
                    midIntake.setPower(MidMotorPower); //Slower intake
                    mainIntake.setPower(StrongMotorPower);
                    //      stopper.setPosition(ServoPosClosed); // Closed Pos
                    midIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    ServoOpen = false;
                    telemetry.addLine("Holding");
                }

                telemetry.addData("Current FlyWheel Velocity: ", flyWheel.getVelocity());

                // Front Intake Controls

                if (gamepad1.right_bumper) { // graby graby balls should be norm
                    midIntake.setPower(WeakMotorPower);
                    mainIntake.setPower(WeakMotorPower);
                }
                if (gamepad1.left_bumper) { // bady bady balls
                    midIntake.setDirection(DcMotorSimple.Direction.FORWARD); //Reversy revere
                    mainIntake.setDirection(DcMotorSimple.Direction.FORWARD);
                    mainIntake.setPower(StrongMotorPower);
                    telemetry.addLine("Spitting Out Balls");
                    stopper.setPosition(ServoPosClosed);
                }

                if (gamepad1.a) {
                    flowerBarLeft.setPosition(servoUpLeft);
                    flowerBarRight.setPosition(servoUpRight);
                }

                if (gamepad1.b) {
                    flowerBarLeft.setPosition(servoDownLeft);
                    flowerBarRight.setPosition(servoDownRight);
                }

                if (ServoOpen == true) {
                    stopper.setPosition(ServoPosOpen);
                }
                if (ServoOpen == false) {
                    stopper.setPosition(ServoPosClosed);

                }

                if (gamepad1.x) {
                    autoSnap();
                    telemetry.addLine("snapping");
                }

                telemetry.addData("Servo Position", stopper.getPosition());
                if (stopper.getPosition() == ServoPosClosed) {
                    telemetry.addLine("The Stopper is closed");
                } else {
                    telemetry.addLine("The Stopper is Open");
                }

                telemetry.update();
            }
        }

        public Path topRightPath() {
            return Paths.line(currentPose, bluePosTopRight).linear(currentPose, bluePosTopRight);
        }

        public Path bottomRightPath() {
            return Paths.line(currentPose, bluePosBottomRight).linear(currentPose, bluePosBottomRight);
        }

        public Path topLeftPath() {
            return Paths.line(currentPose, redPosTopLeft).linear(currentPose, redPosTopLeft);
        }

        public Path bottomLeftPath() {
            return Paths.line(currentPose, redPosBottomLeft).linear(currentPose, redPosBottomLeft);
        }

        private autoSnap() {
        if (splitField() = 1) {
            telemetry.addLine("test1");
            follow(follower, topLeftPath());
        }
        if (splitField() = 2) {
            telemetry.addLine("test2");
            follow(follower, topRightPath());

        }
        if (splitField() = 3) {
            telemetry.addLine("test3");
            follow(follower, bottomLeftPath());

        }
        if (splitField() = 4) {
            telemetry.addLine("test4");
            follow(follower, bottomRightPath());

        }

        }

        private int splitField() {
   //         telemetry.addData("x", follower.pose().x());
   //         telemetry.addData("y", follower.pose().y());
   //         telemetry.addData("heading", follower.pose().heading());
            int currentNumPosition = 0;

            if (follower.pose().x() > middleOfField) {
                if (follower.pose().y() > middleOfField) {
                    // Top right of field
                    currentNumPosition = 2;
                }
                if (follower.pose().y() < middleOfField) {
                    // Top Left of field
                    currentNumPosition = 1;
                }
            }

            if (follower.pose().x() < middleOfField) {
                if (follower.pose().y() > middleOfField) {
                    // Bottom right of field
                    currentNumPosition = 4;
                }
                if (follower.pose().y() < middleOfField) {
                    // Bottom Left of field
                    currentNumPosition = 3;
                }
            }
            return currentNumPosition;


        }



    }
}
