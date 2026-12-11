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
import com.pedropathing.paths.interpolator.Interpolator;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "RSV4", group = "Autonomous")
public class RedSideAutoV4 extends LinearOpMode {

    private Follower follower;

    private DcMotorEx flyWheel;
    private DcMotorEx midIntake;
    private DcMotorEx mainIntake;
    private Servo stopper;
    private Servo flowerBarRight;
    private Servo flowerBarLeft;

    final double ServoPosClosed = 0.4;
    final double ServoPosOpen = 0;

    final double Servo = 0; // TODO Values for bar
    final double ServoUpRight = 0.85;
    final double ServoUpLeft = 0.15;
    final double ServoDownLeft = 0.66;
    final double ServoDownRight = 0.34;

    final int LanchVeloFirst = 1380; // This is the velocity of which you want the balls to shoot at
    final int LanchVeloSecond = 1260; // This is the velocity of which you want the balls to shoot at
    final int LanchVeloThird = 1260;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(58.75, 7.75, 90);
    private final Pose goUpShoot = poseFactory.of(58.75, 19.75, 90);
    private final Pose gotopollenlineStart = poseFactory.of(58.75, 19.75, 90);
    private final Pose gotopollenline = poseFactory.of(22.75, 8.75, 180);
    private final Pose gotopollenlineControl1 = poseFactory.of(41.75, 13.75, 0);
    private final Pose gotopollenlineControl2 = poseFactory.of(22.75, 9, 0);
    private final Pose grabPollen = poseFactory.of(8, 12, 180);
    private final Pose goupandshootStart = poseFactory.of(12.75, 31.75, 180);
    private final Pose goupandshoot = poseFactory.of(58.75, 19.75, 90);
    private final Pose point5Start = poseFactory.of(58.75, 19.75, 90);
    private final Pose point5 = poseFactory.of(17.75, 46.75, 180); // Going to flower
    private final Pose point5Control1 = poseFactory.of(39.46, 49.06, 0);
    private final Pose point6 = poseFactory.of(13.90, 48.75, 180); // Going and collecting flower
    private final Pose point7Start = poseFactory.of(11.75, 46.75, 180);
    private final Pose point7 = poseFactory.of(17.75, 46.75, 180); // Backing away from flower
    private final Pose point8Start = poseFactory.of(17.75, 46.75, 180);
    private final Pose point8 = poseFactory.of(25.75, 102.75, 0); // Going to other side
    private final Pose point8Control1 = poseFactory.of(29.75, 69.75, 0);
    private final Pose driveShootStart = poseFactory.of(25.75, 102.75, 0);
    private final Pose driveShoot = poseFactory.of(57.75, 121.75, 270); // Shooting Position
    private final Pose point10 = poseFactory.of(46.75, 121.75, 90); // Go to flower
    private final Pose point11 = poseFactory.of(46.75, 127.75, 90); // Collect flower
    private final Pose point12 = poseFactory.of(46.75, 120.75, 90); // Go away from flower
    private final Pose point13Start = poseFactory.of(46.75, 120.75, 90);
    private final Pose point13 = poseFactory.of(57.75, 121.75, 270); // Shoot flower
    private final Pose parkStart = poseFactory.of(57.75, 121.75, 270);
    private final Pose park = poseFactory.of(7.9, 123, 270);

    private Command shootProcess() {
        return sequential (
                // Shooting
                instant(() -> {
                    // Shooting motors should automatically be on
                    stopper.setPosition(ServoPosOpen);
                }),
                waitMs(1500),
                // Stop shooting
                instant(() -> {
                    flyWheel.setPower(1);
                    midIntake.setPower(0);
                    mainIntake.setPower(0);
                    stopper.setPosition(ServoPosClosed);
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
                    waitMs(500);
                    //       flyWheel.setPower(flyWheelPower);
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
                    //       flyWheel.setPower(flyWheelPower);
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
                revUp(),
                raiseFlowerBar(),
                follow(follower, goUpShoot()), // Takes to long might swap to back board shooting
                waitMs(1000),
                shootProcess(),
                follow(follower, gotopollenline()),
                intakeOn(),
                revUp2(),
                follow(follower, grabPollen()),
                waitMs(1000),
                revUp2(),
                follow(follower, goupandshoot()),
                waitMs(1000),
                shootProcess(),
                intakeOn(),
                lowerFlowerBar(),
                follow(follower, path5()),
                intakeOn(),
                follow(follower, path6()),
                waitMs(1000),
                revUp2(),
                follow(follower, path7()),
                follow(follower, path8()),
                follow(follower, driveShoot()),
                shootProcess(),
                lowerFlowerBar(),
                intakeOn(),
                follow(follower, path10()),
                lowerFlowerBar(),
                intakeOn(),
                follow(follower, path11()),
                waitMs(1000),
                revUp2(),
                follow(follower, path12()),
                follow(follower, path13()),
                waitMs(1000),
                shootProcess(),
                lowerFlowerBar(),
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
            follower.update(); // TODO this is the problem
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
        return Paths.curve(gotopollenlineStart, gotopollenlineControl1, gotopollenlineControl2, gotopollenline).linear(gotopollenlineStart, gotopollenline);
    }

    public Path grabPollen() {
        return Paths.line(gotopollenline, grabPollen).constant(grabPollen);
    }

    public Path goupandshoot() {
        return Paths.line(goupandshootStart, goupandshoot).linear(goupandshootStart, goupandshoot);
    }

    public Path path5() {
        return Paths.curve(point5Start, point5Control1, point5).linear(point5Start, point5);
    }

    public Path path6() {
        return Paths.line(point5, point6).tangent();
    }

    public Path path7() {
        return Paths.line(point7Start, point7).linear(point7Start, point7);
    }

    public Path path8() {
        return Paths.curve(point8Start, point8Control1, point8).linear(point8Start, point8);
    }

    public Path driveShoot() {
        return Paths.line(driveShootStart, driveShoot).linear(driveShootStart, driveShoot);
    }

    public Path path10() {
        return Paths.line(driveShoot, point10).constant(point10);
    }

    public Path path11() {
        return Paths.line(point10, point11).tangent();
    }

    public Path path12() {
        return Paths.line(point11, point12).constant(point12);
    }

    public Path path13() {
        return Paths.line(point13Start, point13).linear(point13Start, point13);
    }

    public Path park() {
        return Paths.line(parkStart, park).linear(parkStart, park);
    }


}
