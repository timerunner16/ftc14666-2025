package org.firstinspires.ftc.teamcode.commands.shooter;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;


public class ShooterSpinToRPM extends Command {
    private Shooter m_shooter;

    private double m_rpm;
    
    public ShooterSpinToRPM(double rpm) {
        super("ShooterSpinToRPM");
        m_rpm = rpm;
        m_shooter = Shooter.getInstance();
        addRequirements(m_shooter);
    }
    
    @Override
    public void execute() {
        m_shooter.targetVelocity(m_shooter.RPMToVelocity(m_rpm));
    }
    
    @Override
    public void end(boolean interrupted) {
        m_shooter.shooterStop();
    }
}
