package org.firstinspires.ftc.teamcode.MainBotTeleOps;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.pedro.Constants;

// Height With flower bar 22 inch
// Height Without flower bar 16 inch
// width 16.5 inch

@TeleOp (name = "MainBotTest08 Red", group = "Linear OpMode")
public class MainBotTest08 extends LinearOpMode {

    // Auto Follower
    private Follower follower;
    // Wheel Motors
    private DcMotor frontLeft;
    private DcMotor backLeft;
    private DcMotor frontRight;
    private DcMotor backRight;

    // Other Motors
    private DcMotorEx flyWheel;
    private DcMotorEx midIntake;
    private DcMotorEx mainIntake;

    // Servos
    private Servo stopper;
    private Servo flowerBarLeft;
    private Servo flowerBarRight;

    // Start of Auto positions



    private final double UnderHiveTopRight = 94.5;
    private final double UnderHiveBottomLeft = 46.5;

    private final int middleOfField = 70;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose redPosBottomLeft = poseFactory.of(55.75, 13.75, 90);
    private final Pose bottomLeftControl1Outside = poseFactory.of(20, 20, 90); // TODO
    private final Pose bluePosBottomRight = poseFactory.of(83.75, 13.75, 90);
    private final Pose bottomRightControl1Outside = poseFactory.of(123, 20, 90);
    private final Pose redPosTopLeft = poseFactory.of(58.75, 125, 270);
    private final Pose topLeftControl1Outside = poseFactory.of(20, 123, 270);
    private final Pose bluePosTopRight = poseFactory.of(82.75, 125, 270);
    private final Pose topRightControl1Outside = poseFactory.of(123, 123, 270); // TODO
    private Pose startPos = poseFactory.of(7.9, 123, 270);

    // Start of pathing

    public Path topRightPath() {
        Pose start = (follower != null) ? follower.pose() : startPos;
        return Paths.line(start, bluePosTopRight).linear(start, bluePosTopRight);
    }

    public Path topRightPathBeside() {
        Pose start = (follower != null) ? follower.pose() : startPos;
        return Paths.curve(start, topRightControl1Outside, bluePosTopRight).linear(start, bluePosTopRight);
    }

    public Path bottomRightPath() {
        Pose start = (follower != null) ? follower.pose() : startPos;
        return Paths.line(start, bluePosBottomRight).linear(start, bluePosBottomRight);
    }

    public Path bottomRightPathBeside() {
        Pose start = (follower != null) ? follower.pose() : startPos;
        return Paths.curve(start, bottomRightControl1Outside, bluePosBottomRight).linear(start, bluePosBottomRight);
    }

    public Path topLeftPath() {
        Pose start = (follower != null) ? follower.pose() : startPos;
        return Paths.line(start, redPosTopLeft).linear(start, redPosTopLeft);
    }

    public Path topLeftPathBeside() {
        Pose start = (follower != null) ? follower.pose() : startPos;
        return Paths.curve(start, topLeftControl1Outside, redPosTopLeft).linear(start, redPosTopLeft);
    }

    public Path bottomLeftPath() {
        Pose start = (follower != null) ? follower.pose() : startPos;
        return Paths.line(start, redPosBottomLeft).linear(start, redPosBottomLeft);
    }

    public Path bottomLeftPathBeside() {
        Pose start = (follower != null) ? follower.pose() : startPos;
        return Paths.curve(start, bottomLeftControl1Outside, redPosBottomLeft).linear(start, redPosBottomLeft);
    }

    // Splits the field into 4 different positions then auto snaps it to the closest one


    // UnderHiveCheck() and besideHiveCheck() are in development

    public boolean underHiveCheck() {
        boolean underHive = false;
        if ((UnderHiveBottomLeft < follower.pose().x() &&  follower.pose().x() > UnderHiveTopRight) && (UnderHiveBottomLeft < follower.pose().y() && follower.pose().y() > UnderHiveTopRight )) {
            underHive = true;
        }
        if (!((UnderHiveBottomLeft < follower.pose().x() && UnderHiveTopRight > follower.pose().x()) && ((UnderHiveBottomLeft < follower.pose().y() && UnderHiveTopRight > follower.pose().y())))){
            underHive = false;
        }
        return underHive;
    }

    public boolean besideHiveCheck() {
        boolean besideHive = false;
        if ((UnderHiveBottomLeft > follower.pose().x() || UnderHiveTopRight < follower.pose().x()) && ((UnderHiveBottomLeft < follower.pose().y() && UnderHiveTopRight > follower.pose().y()))) {
            // The bot is to far right or left
            besideHive = true;
        }
        if (!(UnderHiveBottomLeft > follower.pose().x() || UnderHiveTopRight < follower.pose().x()) && ((UnderHiveBottomLeft < follower.pose().y() && UnderHiveTopRight > follower.pose().y()))){
            besideHive = false;
        }
        return besideHive;
    }

    public int splitField() {
        if (follower == null) return 0;
        int currentNumPosition = 0;

        if (follower.pose().x() > middleOfField) {
            if (follower.pose().y() > middleOfField) {
                // Top right of field
                currentNumPosition = 2;
            }
            if (follower.pose().y() < middleOfField) {
                // Bottom Right of field
                currentNumPosition = 1;
            }
        }

        if (follower.pose().x() < middleOfField) {
            if (follower.pose().y() > middleOfField) {
                // Top Left of field
                currentNumPosition = 4;
            }
            if (follower.pose().y() < middleOfField) {
                // Bottom Left of field
                currentNumPosition = 3;
            }
        }
        return currentNumPosition;
    }

    // Start of snap make sure this is after SplitField()

    private void autoSnap() {
        if (follower == null) return;
        int fieldPart = splitField();
        if (fieldPart == 1) {
            telemetry.addLine("Snapping to Bottom Right");
            if (besideHiveCheck()) {
                follower.follow(bottomRightPathBeside());
            }
            if (!besideHiveCheck() && !underHiveCheck()) {
                follower.follow(bottomRightPath());
            }
            follower.follow(bottomRightPath());
        } else if (fieldPart == 2) {
            telemetry.addLine("Snapping to Top Right");
            if (besideHiveCheck()) {
                follower.follow(topRightPathBeside());
            }
            if (!besideHiveCheck() && !underHiveCheck()) {
                follower.follow(topRightPath());
            }
        } else if (fieldPart == 3) {
            telemetry.addLine("Snapping to Bottom Left");
            if (besideHiveCheck()) {
                follower.follow(bottomLeftPathBeside());
            }
            if (!besideHiveCheck() && !underHiveCheck()) {
                follower.follow(bottomLeftPath());
            }
        } else if (fieldPart == 4) {
            telemetry.addLine("Snapping to Top Left");
            if (besideHiveCheck()) {
                follower.follow(topLeftPathBeside());
            }
            if (!besideHiveCheck() && !underHiveCheck()) {
                follower.follow(topLeftPath());
            }
        }
    }

   //     if void recalibrateOdom() {
//


  //  }

    @Override

    public void runOpMode() {

        double Strafe = 0;
        float Drive = 0;
        float Rotate = 0;

        boolean ServoOpen = false;
        boolean barUp = true;
        double ServoPosClosed = 0.5; // Don't use 0.4
        double ServoPosOpen = 0; // og 0
        int LanchVeloMin = 1100;
        int StrongMotorPower = 1;
        double MidMotorPower = 0.8;
        int WeakMotorPower = 0;

        // The Flower bars up and down positions on both servos have to add up to 1 on both sides
        // If this dosent happen then the servos will lowk snap so dont let that happen
        // The lower the left number the further up the bar is
        // The higher the left number

        double servoDownLeft = 0.68;
        double servoDownRight = 0.32;
        double servoUpLeft = 0.15;
        double servoUpRight = 0.85;

        // Hardware initialization
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        // As a FYI to like anyone else programming our right wheels are reversed for some reason sooooooo lowk Copy and paste this
        // Into all the new teleOp code

        frontLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        frontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Set brake mode so motors stop immediately on zero power (This is per the drivers request)

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        flyWheel = hardwareMap.get(DcMotorEx.class, "flyWheel");
        stopper = hardwareMap.get(Servo.class, "stopper");
        midIntake = hardwareMap.get(DcMotorEx.class, "midIntake");
        mainIntake = hardwareMap.get(DcMotorEx.class, "mainIntake");
        flowerBarLeft = hardwareMap.get(Servo.class, "flowerBarLeft");
        flowerBarRight = hardwareMap.get(Servo.class, "flowerBarRight");

        flyWheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        midIntake.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        mainIntake.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        follower = Constants.create(hardwareMap);
        follower.holdEnd.set(true); // Delete this if this doesnt work
        follower.setPose(startPos);

        if (follower != null) {
            follower.update();
        }

        waitForStart();
        if (opModeIsActive()) {
            flowerBarLeft.setPosition(servoUpLeft);
            flowerBarRight.setPosition(servoUpRight);
            stopper.setPosition(ServoPosClosed);

            while (opModeIsActive()) {

                telemetry.addLine("Down Dpad - Keep balls");
                telemetry.addLine("Up Dpad - Shoots balls");
                telemetry.addLine("Right bumper - Stop Intake");
                telemetry.addLine("Left bumper - Spit out balls");
                telemetry.addLine("A button - Control Bar");
                //               telemetry.addLine("B button - barDown");
                telemetry.addLine("X button - autoSnap Nearest");
                telemetry.addLine("Test TeleOp Snap 01");
                telemetry.addData("Bot is under the Hive", underHiveCheck());
                telemetry.addData("Bot is beside the Hive", besideHiveCheck());
                telemetry.update();

                midIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                mainIntake.setDirection(DcMotorSimple.Direction.REVERSE);

                // FTC Gamepad: left_stick_y is -1 when pushed UP, so negate it for positive Drive forward
                Drive = -gamepad1.left_stick_y;
                Strafe = gamepad1.left_stick_x;
                Rotate = gamepad1.right_stick_x;

                boolean isManualInput = Math.abs(Drive) > 0.1 || Math.abs(Rotate) > 0.1 || Math.abs(Strafe) > 0.1;

                // Trigger autoSnap when X is pressed
                if (gamepad1.x) {
                    autoSnap();
                }

                // Break path following if driver manually moves joysticks
                if (isManualInput) {
                    follower.stop();
                }

                // Update follower for pathfollowing and odometry
                follower.update();

                // Only apply manual motor power if PedroPathing is NOT currently driving a path
                if (!follower.isBusy()) {
                    frontLeft.setPower(Drive + Strafe + Rotate);
                    backLeft.setPower(Drive - Strafe + Rotate);
                    frontRight.setPower(Drive - Strafe - Rotate);
                    backRight.setPower(Drive + Strafe - Rotate);
                }

                // Telemetry positions live

                if (follower != null) {
                    telemetry.addData("x", follower.pose().x());
                    telemetry.addData("y", follower.pose().y());
                    telemetry.addData("heading (deg)", Math.toDegrees(follower.pose().heading()));
                    telemetry.addData("heading (rad)", follower.pose().heading());
                    telemetry.addData("isBusy", follower.isBusy());
                    if (follower.currentPath() != null) {
                        telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                    }
                }

                midIntake.setPower(MidMotorPower);
                mainIntake.setPower(0.3);
                flyWheel.setDirection(DcMotorSimple.Direction.REVERSE);

                // Fly Wheel controls (Dpad up, Dpad down)
                // Dpad Up: Shoot balls
                // Dpad Down: Keep balls

                if (gamepad1.dpad_up) {
                    flyWheel.setVelocity(LanchVeloMin);
                    flyWheel.setDirection(DcMotorSimple.Direction.REVERSE);
                    midIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    mainIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    mainIntake.setPower(StrongMotorPower);

                    if (flyWheel.getVelocity() >= LanchVeloMin) {
                        flyWheel.setVelocity(LanchVeloMin);
                        midIntake.setPower(MidMotorPower);
                        ServoOpen = true;
                        telemetry.addLine("Shooting");
                    }
                }
                if (gamepad1.dpad_down) {
                    flyWheel.setVelocity(LanchVeloMin - 150);
                    midIntake.setPower(MidMotorPower);
                    mainIntake.setPower(StrongMotorPower);
                    midIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    mainIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    ServoOpen = false;
                    telemetry.addLine("Holding");
                }

                telemetry.addData("Current FlyWheel Velocity: ", flyWheel.getVelocity());

                // Front Intake Controls

                if (gamepad1.right_bumper) {
                    midIntake.setPower(WeakMotorPower);
                    mainIntake.setPower(WeakMotorPower);
                    flyWheel.setPower(WeakMotorPower);
                }
                if (gamepad1.left_bumper) {
                    midIntake.setDirection(DcMotorSimple.Direction.FORWARD);
                    mainIntake.setDirection(DcMotorSimple.Direction.FORWARD);
                    mainIntake.setPower(StrongMotorPower);
                    telemetry.addLine("Spitting Out Balls");
                    stopper.setPosition(ServoPosClosed);
                }

                if (gamepad1.a) {
                        flowerBarLeft.setPosition(servoDownLeft);
                        flowerBarRight.setPosition(servoDownRight);

                    }

                    if (gamepad1.b) {
                        flowerBarLeft.setPosition(servoUpLeft);
                        flowerBarRight.setPosition(servoUpRight);
                    }

                if (gamepad1.y) {
                    startPos = new Pose(70, 70, 0); // Make it in the middle of the hive and face blue position to reset Pedro pathing
                }

                if (ServoOpen == true) {
                    stopper.setPosition(ServoPosOpen);
                }
                if (ServoOpen == false){
                    stopper.setPosition(ServoPosClosed);
                }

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
    }