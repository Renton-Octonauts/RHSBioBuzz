package org.firstinspires.ftc.teamcode;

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

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "RedSideAutoV5", group = "Autonomous")
public class RedSideAutoV5 extends LinearOpMode {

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
    int LanchVeloMin = 1000;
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

    private final Pose start = poseFactory.of(58.75, 7.75, 90);
    private final Pose goUpShoot = poseFactory.of(58.75, 19.75, 90);
    private final Pose gotopollenlineStart = poseFactory.of(58.75, 19.75, 90);
    private final Pose gotopollenline = poseFactory.of(22.75, 7.75, 180);
    private final Pose gotopollenlineControl1 = poseFactory.of(39.7109, 22.8052, 0);
    private final Pose grabPollen = poseFactory.of(9.6, 8, -180); // Ramming wall issues, fix from here
    private final Pose goupandshootStart = poseFactory.of(9, 7.75, -180); // Ramming wall issues, fix from here
    private final Pose goupandshoot = poseFactory.of(58.75, 19.75, 90);
    private final Pose gotoFlowerStart = poseFactory.of(58.75, 19.75, 90);
    private final Pose gotoFlower = poseFactory.of(23, 46.75, -180);
    private final Pose gotoFlowerControl1 = poseFactory.of(26.75, 29.75, 0);
    private final Pose grabFlower = poseFactory.of(9, 46.75, 180); // Ramming wall issues, fix from here
    private final Pose backupFromFlowerStart = poseFactory.of(9, 46.75, 180); // Ramming wall issues, fix from here
    private final Pose backupFromFlower = poseFactory.of(23, 46.75, 180);
    private final Pose moveUpStart = poseFactory.of(23, 46.75, 180);
    private final Pose moveUp = poseFactory.of(25.75, 102.75, 0);
    private final Pose moveUpControl1 = poseFactory.of(29.75, 69.75, 0);
    private final Pose snapToHiveandShootStart = poseFactory.of(25.75, 102.75, 0);
    private final Pose snapToHiveandShoot = poseFactory.of(57.75, 123.75, -90);
    private final Pose rotateandMovetoFlower = poseFactory.of(46.75, 122, 90);
    private final Pose grabFlower_2 = poseFactory.of(46.2, 127.2, 90);
    private final Pose moveAwayFromFlower = poseFactory.of(46.75, 120.75, 90);
    private final Pose snaptoHiveandShootpt2Start = poseFactory.of(46.75, 120.75, 0);
    private final Pose snaptoHiveandShootpt2 = poseFactory.of(57.75, 123.75, -90);
    private final Pose parkStart = poseFactory.of(57.75, 123.75, -90);
    private final Pose park = poseFactory.of(8, 121.75, -90);

    private Command closeStopper() {
        return sequential (
                instant(() -> {
                    stopper.setPosition(ServoPosClosed);
                })
        );
    }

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
                closeStopper(),
                waitMs(500),
                revUp(),
                raiseFlowerBar(),
                follow(follower, goUpShoot()),
                waitMs(1000),
                shootProcess(),
                waitMs(2500),
                closeStopper(),

                follow(follower, gotopollenline()),
                intakeOn(),
                revUp(),

                follow(follower, grabPollen()),
                revUp(),
                waitMs(1200),
                intakeOff(),

            //    follow(follower, goupandshoot()), // Reassurance shot (shoot twice)
            //    waitMs(1000),
            //    shootProcess(),

            //    follow(follower, gotoFlower()),
            //    lowerFlowerBar(),
            //    intakeOn(),

            //    follow(follower, grabFlower()),
            //    waitMs(1000),
            //    follow(follower, backupFromFlower()),
            //    intakeOff(),
            //    raiseFlowerBar(),

                revUp(),
                follow(follower, moveUp()),

                follow(follower, snapToHiveandShoot()),
                waitMs(1000),
                shootProcess(),
                lowerFlowerBar(),
                waitMs(3000),
                closeStopper(),

                follow(follower, rotateandMovetoFlower()),
                intakeOn(),

                follow(follower, grabFlower_2()),
                waitMs(1500),
                follow(follower, moveAwayFromFlower()),
                intakeOff(),

                revUp2(),
                follow(follower, snaptoHiveandShootpt2()),
                waitMs(1000),
                shootProcess(),
                waitMs(3000),
                closeStopper(),
                raiseFlowerBar(),
               // lowerFlowerBar(),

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

    public Path gotopollenline() {
        return Paths.curve(gotopollenlineStart, gotopollenlineControl1, gotopollenline).linear(gotopollenlineStart, gotopollenline);
    }

    public Path grabPollen() {
        return Paths.line(gotopollenline, grabPollen).constant(grabPollen);
    }

    public Path goupandshoot() {
        return Paths.line(goupandshootStart, goupandshoot).linear(goupandshootStart, goupandshoot);
    }

    public Path gotoFlower() {
        return Paths.curve(gotoFlowerStart, gotoFlowerControl1, gotoFlower).linear(gotoFlowerStart, gotoFlower);
    }

    public Path grabFlower() {
        return Paths.line(gotoFlower, grabFlower).tangent();
    }

    public Path backupFromFlower() {
        return Paths.line(backupFromFlowerStart, backupFromFlower).linear(backupFromFlowerStart, backupFromFlower);
    }

    public Path moveUp() {
        return Paths.curve(moveUpStart, moveUpControl1, moveUp).linear(moveUpStart, moveUp);
    }

    public Path snapToHiveandShoot() {
        return Paths.line(snapToHiveandShootStart, snapToHiveandShoot).linear(snapToHiveandShootStart, snapToHiveandShoot);
    }

    public Path rotateandMovetoFlower() {
        return Paths.line(snapToHiveandShoot, rotateandMovetoFlower).constant(rotateandMovetoFlower);
    }

    public Path grabFlower_2() {
        return Paths.line(rotateandMovetoFlower, grabFlower_2).tangent();
    }

    public Path moveAwayFromFlower() {
        return Paths.line(grabFlower_2, moveAwayFromFlower).constant(moveAwayFromFlower);
    }

    public Path snaptoHiveandShootpt2() {
        return Paths.line(snaptoHiveandShootpt2Start, snaptoHiveandShootpt2).linear(snaptoHiveandShootpt2Start, snaptoHiveandShootpt2);
    }

    public Path park() {
        return Paths.line(parkStart, park).linear(parkStart, park);
    }
}
