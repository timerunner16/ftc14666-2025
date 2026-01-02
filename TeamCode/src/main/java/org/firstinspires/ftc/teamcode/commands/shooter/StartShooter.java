package org.firstinspires.ftc.teamcode.commands.shooter;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

public class StartShooter extends Command {
    private final double m_rpm;
    private final Shooter m_shooter;
    public StartShooter(double rpm) {
        super("StartShooter" + (int)rpm);
        m_rpm = rpm;
        m_shooter = Shooter.getInstance();
        addRequirements(m_shooter);
    }

    @Override
    public void initialize() {
        m_shooter.targetVelocity(m_rpm);
    }
}
