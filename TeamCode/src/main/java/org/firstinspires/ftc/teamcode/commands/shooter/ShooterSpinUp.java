package org.firstinspires.ftc.teamcode.commands.shooter;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;


public class ShooterSpinUp extends Command {
    private Shooter m_shooter;
    
    public ShooterSpinUp() {
        super("ShooterSpinUp");
        m_shooter = Shooter.getInstance();
        addRequirements(m_shooter);
    }
    
    @Override
    public void execute() {
        m_shooter.targetVelocity(m_shooter.RPMToVelocity(3200));
    }

    @Override
    public void end(boolean interrupted) {
        m_shooter.shooterStop();
    }
}
