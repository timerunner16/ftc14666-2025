package org.firstinspires.ftc.teamcode.commands.intake;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Intake;


public class IntakeSpinIn extends Command {
    private Intake m_intake;
    
    public IntakeSpinIn() {
        super("IntakeSpinIn");
        m_intake = Intake.getInstance();
        addRequirements(m_intake);
    }
    
    @Override
    public void execute() {
        m_intake.intakeIn();
    }
    
    @Override
    public void end(boolean interrupted) {
        m_intake.intakeStop();
    }
}
