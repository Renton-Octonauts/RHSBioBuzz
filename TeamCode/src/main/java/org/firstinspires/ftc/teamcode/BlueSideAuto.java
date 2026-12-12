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

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "AutoPath", group = "Autonomous")
public class BlueSideAuto extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(82.75, 133.75, -90);
    private final Pose goUpShoot = poseFactory.of(82.75, 120.75, -90);
    private final Pose point2Start = poseFactory.of(82.75, 120.75, -90);
    private final Pose point2 = poseFactory.of(113.75, 133.75, 0);
    private final Pose point2Control1 = poseFactory.of(99.75, 130.75, 0);
    private final Pose point3 = poseFactory.of(133.75, 133.75, 0);
    private final Pose point4Start = poseFactory.of(133.75, 133.75, 0);
    private final Pose point4 = poseFactory.of(82.75, 120.75, -90);
    private final Pose point5Start = poseFactory.of(82.75, 120.75, -90);
    private final Pose point5 = poseFactory.of(122.75, 93.75, 0);
    private final Pose point6 = poseFactory.of(129.75, 93.75, 0);
    private final Pose point7 = poseFactory.of(122.75, 93.75, 0);
    private final Pose point8Start = poseFactory.of(122.75, 93.75, 0);
    private final Pose point8 = poseFactory.of(82.75, 19.75, 90);
    private final Pose point8Control1 = poseFactory.of(124.75, 17.75, 0);
    private final Pose point9 = poseFactory.of(94.75, 16.75, -90);
    private final Pose point10Start = poseFactory.of(94.75, 16.75, -90);
    private final Pose point10 = poseFactory.of(94.75, 10.75, -90);
    private final Pose point11Start = poseFactory.of(94.75, 10.75, -90);
    private final Pose point11 = poseFactory.of(94.75, 19.75, -90);
    private final Pose point12Start = poseFactory.of(94.75, 19.75, 0);
    private final Pose point12 = poseFactory.of(82.75, 19.75, 90);
    private final Pose point13 = poseFactory.of(132.75, 21.75, 90);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, goUpShoot()),
                follow(follower, path2()),
                follow(follower, path3()),
                follow(follower, path4()),
                follow(follower, path5()),
                follow(follower, path6()),
                follow(follower, path7()),
                follow(follower, path8()),
                follow(follower, path9()),
                follow(follower, path10()),
                follow(follower, path11()),
                follow(follower, path12()),
                follow(follower, path13())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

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

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).tangent();
    }

    public Path path4() {
        return Paths.line(point4Start, point4).linear(point4Start, point4);
    }

    public Path path5() {
        return Paths.line(point5Start, point5).linear(point5Start, point5);
    }

    public Path path6() {
        return Paths.line(point5, point6).tangent();
    }

    public Path path7() {
        return Paths.line(point6, point7).constant(point7);
    }

    public Path path8() {
        return Paths.curve(point8Start, point8Control1, point8).linear(point8Start, point8);
    }

    public Path path9() {
        return Paths.line(point8, point9).constant(point9);
    }

    public Path path10() {
        return Paths.line(point10Start, point10).linear(point10Start, point10);
    }

    public Path path11() {
        return Paths.line(point11Start, point11).linear(point11Start, point11);
    }

    public Path path12() {
        return Paths.line(point12Start, point12).linear(point12Start, point12);
    }

    public Path path13() {
        return Paths.line(point12, point13).constant(point13);
    }
}
