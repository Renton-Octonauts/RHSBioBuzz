package org.firstinspires.ftc.teamcode.Autonomous;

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

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Blue Side Auto", group = "Autonomous")
public class BlueSideAuto extends LinearOpMode {

    private Follower follower;

    private DcMotorEx flyWheel;
    private DcMotorEx midIntake;
    private DcMotorEx mainIntake;
    private Servo stopper;
    private Servo flowerBarRight;
    private Servo flowerBarLeft;

    final double ServoPosClosed = 0.5; // Don't use 0.4
    final double ServoPosOpen = 0;

    boolean ServoOpen = false;
    boolean barUp = true;
    int LanchVeloMin = 1000; // DONT CHANGE JUST REPLACE BATTERY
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

    final double Servo = 0; // TODO Values for bar
    final double ServoUpRight = 0.85;
    final double ServoUpLeft = 0.15;
    final double ServoDownLeft = 0.66;
    final double ServoDownRight = 0.34;

    final int LanchVeloFirst = 1200; // This is the velocity of which you want the balls to shoot at
    final int LanchVeloSecond = 1200; // This is the velocity of which you want the balls to shoot at
    final int LanchVeloThird = 1200;


    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(82.75, 130.5, -90);
    private final Pose goUpShoot = poseFactory.of(82.75, 123.75, -90);
    private final Pose goToPollenLineStart = poseFactory.of(82.75, 121.75, -90);
    private final Pose goToPollenLine = poseFactory.of(113.75, 128, 0);
    private final Pose goToPollenLineControl1 = poseFactory.of(109.0881, 113.7891, 0);
    private final Pose grabPollenStart = poseFactory.of(113.75, 130, 0);
    private final Pose grabPollen = poseFactory.of(129.5, 130.5, 0);
    private final Pose goUpShootpt2Start = poseFactory.of(130, 125.5, 0); //9:19 PM kevin gone
    private final Pose goUpShootpt2 = poseFactory.of(82.75, 123.75, -90);
    private final Pose goUpShootpt2Control1 = poseFactory.of(92.1399, 108.3395, 0);
    private final Pose goToFlowerStart = poseFactory.of(82.75, 123.75, -90);
    private final Pose goToFlower = poseFactory.of(122.75, 93.75, 0);
    private final Pose grabFlower = poseFactory.of(128, 93.75, 0);
    private final Pose backupFromFlower = poseFactory.of(122.75, 93.75, 0);
    private final Pose moveDownandShootStart = poseFactory.of(122.75, 93.75, 0);
    private final Pose moveDownandShoot = poseFactory.of(82.75, 16.75, 90);
    private final Pose moveDownandShootControl1 = poseFactory.of(124.75, 17.75, 0);
    private final Pose moveToFlower = poseFactory.of(94.75, 16.75, -90);
    private final Pose collectFlowerStart = poseFactory.of(94.75, 16.75, -90);
    private final Pose collectFlower = poseFactory.of(94.75, 12.5, -90);
    private final Pose moveOutOfFlowerStart = poseFactory.of(94.75, 10.5, -90);
    private final Pose moveOutOfFlower = poseFactory.of(94.75, 19.75, -90);
    private final Pose shootStart = poseFactory.of(94.75, 19.75, 0);
    private final Pose shoot = poseFactory.of(82.75, 16.75, 90);
    private final Pose park = poseFactory.of(136, 20, 90);

    private Command shootProcess() {
        return sequential (
                // Shooting
                    // Shooting motors should automatically be on

                instant(() -> {
                    while (ServoOpen != true) {
                    flyWheel.setVelocity(LanchVeloMin);
                    flyWheel.setDirection(DcMotorSimple.Direction.REVERSE);
                    midIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    mainIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    mainIntake.setPower(StrongMotorPower);
                    ServoOpen = false;
                    stopper.setPosition(ServoPosClosed);
                        if (flyWheel.getVelocity() >= LanchVeloMin) {
                            flyWheel.setVelocity(LanchVeloMin);
                            midIntake.setPower(MidMotorPower);
                            ServoOpen = true;
                            stopper.setPosition(ServoPosOpen);
                            telemetry.addLine("Shooting");
                            waitMs(5000);
                        }
                    }
                    ServoOpen = false;

                })
        );
    }

    private Command revUp() {
        return sequential (
                instant(() -> {
                    flyWheel.setDirection(DcMotorSimple.Direction.REVERSE);
                    mainIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    midIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    flyWheel.setPower(1.0);
                    flyWheel.setVelocity(LanchVeloFirst);
                    waitMs(1000);
                    //       TODO this has been commented out forever, do we need this?    flyWheel.setPower(flyWheelPower);
                    midIntake.setPower(1);
                    mainIntake.setPower(1);
                    stopper.setPosition(ServoPosClosed);
                })
        );
    }

    private Command revUp3() {
        return sequential (
                instant(() -> {
                    flyWheel.setDirection(DcMotorSimple.Direction.REVERSE);
                    mainIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    midIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    flyWheel.setPower(1.0);
                    flyWheel.setVelocity(LanchVeloThird);
                    //       TODO this has been commented out forever, do we need this? flyWheel.setPower(flyWheelPower);
                    midIntake.setPower(1);
                    mainIntake.setPower(1);
                    stopper.setPosition(ServoPosClosed);
                })
        );
    }

    private Command revUp2() {
        return sequential (
                instant(() -> {
                    flyWheel.setDirection(DcMotorSimple.Direction.REVERSE);
                    mainIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    midIntake.setDirection(DcMotorSimple.Direction.REVERSE);
                    flyWheel.setPower(1.0);
                    flyWheel.setVelocity(LanchVeloSecond);
                    waitMs(500);
                    //       flyWheel.setPower(flyWheelPower);
                    midIntake.setPower(1);
                    mainIntake.setPower(1);
                    stopper.setPosition(ServoPosClosed);
                })
        );
    }

    private Command intakeOn() {
        return sequential (
                instant(() -> {
                    midIntake.setPower(1.0);
                    mainIntake.setPower(1.0);
                    stopper.setPosition(ServoPosClosed);
                })
        );
    }

    private Command closeStopper() {
        return sequential (
                instant(() -> {
                    stopper.setPosition(ServoPosClosed);
                })
        );
    }

    private Command intakeOff() {
        return sequential (
                instant(() -> {
                    midIntake.setPower(0);
                    mainIntake.setPower(0);
                    stopper.setPosition(ServoPosClosed);
                })
        );
    }
    private Command raiseFlowerBar() {
        return sequential(
                instant(() -> {
                    flowerBarRight.setPosition(ServoUpRight);
                    flowerBarLeft.setPosition(ServoUpLeft);
                })
        );
    }

    private Command lowerFlowerBar() {
        return sequential (
                instant(() -> {
                    flowerBarRight.setPosition(ServoDownRight);
                    flowerBarLeft.setPosition(ServoDownLeft);
                })
        );
    }

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                revUp(),
                raiseFlowerBar(),
                follow(follower, goUpShoot()),
                shootProcess(),
                waitMs(2500),
                closeStopper(),

                follow(follower, goToPollenLine()),
                intakeOn(),

                follow(follower, grabPollen()),
                waitMs(1200),
                revUp2(),

         //       follow(follower, goUpShootpt2()),
                lowerFlowerBar(),
         //       shootProcess(),
         //       waitMs(2500),
         //       closeStopper(),

         //       follow(follower, goToFlower()),
                intakeOn(),

        //        follow(follower, grabFlower()),
        //        waitMs(1000),

        //        follow(follower, backupFromFlower()),
              //  intakeOff(),
                //raiseFlowerBar(),

                revUp(),
                follow(follower, moveDownandShoot()),
                waitMs(1000),
                shootProcess(),
                lowerFlowerBar(),
                waitMs(3000),
                closeStopper(),

                follow(follower, moveToFlower()),
          //      intakeOn(),
                //lowerFlowerBar(),

                follow(follower, collectFlower()),
                waitMs(1500),

                follow(follower, moveOutOfFlower()),
          //      intakeOff(),
                //raiseFlowerBar(),
                revUp(),

                follow(follower, shoot()),
                waitMs(1000),
                shootProcess(),
                waitMs(2500),
                closeStopper(),
                raiseFlowerBar(),

                follow(follower, park())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        follower = Constants.create(hardwareMap);
        flyWheel = hardwareMap.get(DcMotorEx.class, "flyWheel");
        midIntake = hardwareMap.get(DcMotorEx.class, "midIntake");
        mainIntake = hardwareMap.get(DcMotorEx.class, "mainIntake");
        stopper = hardwareMap.get(Servo.class, "stopper");
        flowerBarRight = hardwareMap.get(Servo.class, "flowerBarRight");
        flowerBarLeft = hardwareMap.get(Servo.class, "flowerBarLeft");

        // Set motor zero-power behavior
        flyWheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        midIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        mainIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path goUpShoot() {
        return Paths.line(start, goUpShoot).linear(start, goUpShoot);
    }

    public Path goToPollenLine() {
        return Paths.curve(goToPollenLineStart, goToPollenLineControl1, goToPollenLine).linear(goToPollenLineStart, goToPollenLine);
    }

    public Path grabPollen() {
        return Paths.line(grabPollenStart, grabPollen).linear(grabPollenStart, grabPollen);
    }

    public Path goUpShootpt2() {
        return Paths.curve(goUpShootpt2Start, goUpShootpt2Control1, goUpShootpt2).linear(goUpShootpt2Start, goUpShootpt2);
    }

    public Path goToFlower() {
        return Paths.line(goToFlowerStart, goToFlower).linear(goToFlowerStart, goToFlower);
    }

    public Path grabFlower() {
        return Paths.line(goToFlower, grabFlower).tangent();
    }

    public Path backupFromFlower() {
        return Paths.line(grabFlower, backupFromFlower).constant(backupFromFlower);
    }

    public Path moveDownandShoot() {
        return Paths.curve(moveDownandShootStart, moveDownandShootControl1, moveDownandShoot).linear(moveDownandShootStart, moveDownandShoot);
    }

    public Path moveToFlower() {
        return Paths.line(moveDownandShoot, moveToFlower).constant(moveToFlower);
    }

    public Path collectFlower() {
        return Paths.line(collectFlowerStart, collectFlower).linear(collectFlowerStart, collectFlower);
    }

    public Path moveOutOfFlower() {
        return Paths.line(moveOutOfFlowerStart, moveOutOfFlower).linear(moveOutOfFlowerStart, moveOutOfFlower);
    }

    public Path shoot() {
        return Paths.line(shootStart, shoot).linear(shootStart, shoot);
    }

    public Path park() {
        return Paths.line(shoot, park).constant(park);
    }
}
