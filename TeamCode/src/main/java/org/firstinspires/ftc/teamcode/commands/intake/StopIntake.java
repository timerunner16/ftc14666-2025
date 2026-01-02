package org.firstinspires.ftc.teamcode.commands.intake;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Intake;

public class StopIntake extends Command {
    public StopIntake() {
        super("StopIntake");
        addRequirements(Intake.getInstance());
    }

    @Override
    public void initialize() {
        Intake.getInstance().intakeStop();
    }
}
