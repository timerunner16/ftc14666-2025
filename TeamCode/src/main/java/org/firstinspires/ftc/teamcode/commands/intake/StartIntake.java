package org.firstinspires.ftc.teamcode.commands.intake;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Intake;

public class StartIntake extends Command {
    public StartIntake() {
        super("StartIntake");
        addRequirements(Intake.getInstance());
    }

    @Override
    public void initialize() {
        Intake.getInstance().intakeIn();
    }
}
