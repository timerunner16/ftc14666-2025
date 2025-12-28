package org.firstinspires.ftc.teamcode.commands.shooter;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;


public class ShooterSpinDown extends Command {
    private Shooter m_shooter;
    
    public ShooterSpinDown() {
        super("ShooterSpinDown");
        m_shooter = Shooter.getInstance();
        addRequirements(m_shooter);
    }
    
    @Override
    public void execute() {
        m_shooter.shooterOut();
    }
    
    @Override
    public void end(boolean interrupted) {
        m_shooter.shooterStop();
    }
}
