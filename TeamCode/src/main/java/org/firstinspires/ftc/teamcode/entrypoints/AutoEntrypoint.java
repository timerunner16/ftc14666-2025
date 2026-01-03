package org.firstinspires.ftc.teamcode.entrypoints;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.commands.autonomous.ExecuteAutoActions;
import org.firstinspires.ftc.teamcode.util.AutoAction;
import org.firstinspires.ftc.teamcode.util.AutoPathParser;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;


@Disabled
@Autonomous(name = "Default Auto (MicroSD name)", group = "Path Autos")
public class AutoEntrypoint extends LinearOpMode {
    @Override
    public void runOpMode() {
        FTCRobot robot = FTCRobot.createFTCRobot(
            hardwareMap, telemetry,
            gamepad1, gamepad2,
            false);

        robot.getTelemetry().addData("autoSD", robot.getAutoSDPath());
        robot.getTelemetry().update();

        String autoName;
        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(robot.getAutoSDPath() + "/defaultauto.txt"))) {
            autoName = bufferedReader.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        ArrayList<AutoAction> autoActions;
        try {
            if (Arrays.asList(Objects.requireNonNull(hardwareMap.appContext.getAssets().list(""))).contains(autoName)) {
                autoActions = AutoPathParser.parsePath(autoName, true);
            } else {
                autoActions = AutoPathParser.parsePath(robot.getAutoSDPath() + "/autos/" + autoName, false);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        ExecuteAutoActions autoCommand = new ExecuteAutoActions(autoActions);

        waitForStart();

        autoCommand.schedule();

        while (opModeIsActive()) {
            robot.process();
        }
    }
}
