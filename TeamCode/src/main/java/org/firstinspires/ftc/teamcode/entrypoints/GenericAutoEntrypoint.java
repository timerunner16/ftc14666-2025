package org.firstinspires.ftc.teamcode.entrypoints;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.commands.autonomous.ExecuteAutoActions;
import org.firstinspires.ftc.teamcode.util.AutoAction;
import org.firstinspires.ftc.teamcode.util.AutoPathParser;

import java.util.ArrayList;


public class GenericAutoEntrypoint extends LinearOpMode {
    private final String m_autoPath;
    private final boolean m_isAsset;

    public GenericAutoEntrypoint(String autoPath, boolean isAsset) {
        m_autoPath = autoPath;
        m_isAsset = isAsset;
    }

    @Override
    public void runOpMode() {
        FTCRobot robot = FTCRobot.createFTCRobot(
            hardwareMap, telemetry,
            gamepad1, gamepad2,
            false);

        robot.getTelemetry().addData("autoSD", robot.getAutoSDPath());
        robot.getTelemetry().update();

        ArrayList<AutoAction> autoActions = AutoPathParser.parsePath(m_autoPath, m_isAsset);

        ExecuteAutoActions autoCommand = new ExecuteAutoActions(autoActions);

        waitForStart();

        autoCommand.schedule();

        while (opModeIsActive()) {
            robot.process();
        }
    }
}
