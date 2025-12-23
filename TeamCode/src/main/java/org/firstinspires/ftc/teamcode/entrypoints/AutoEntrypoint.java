package org.firstinspires.ftc.teamcode.entrypoints;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.commands.autonomous.ExecuteAutoActions;
import org.firstinspires.ftc.teamcode.util.AutoAction;
import org.firstinspires.ftc.teamcode.util.AutoPathParser;

import java.util.ArrayList;


@Autonomous(name = "Auto Entrypoint", group = "Linear OpModes")
public class AutoEntrypoint extends LinearOpMode{
    @Override
    public void runOpMode() {
        FTCRobot robot = FTCRobot.createFTCRobot(
            hardwareMap, telemetry,
            gamepad1, gamepad2,
            false);
        
        waitForStart();

        ArrayList<AutoAction> autoActions = AutoPathParser.parsePath("testauto.txt");
        ExecuteAutoActions autoCommand = new ExecuteAutoActions(autoActions);

        boolean run = false;
        
        while (opModeIsActive()) {
            if (!run)  autoCommand.schedule();
            run = true;
            robot.process();
        }
    }
}
