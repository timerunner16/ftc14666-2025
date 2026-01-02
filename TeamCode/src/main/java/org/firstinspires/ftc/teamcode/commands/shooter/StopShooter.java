package org.firstinspires.ftc.teamcode.commands.shooter;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

public class StopShooter extends Command {
    private final Shooter m_shooter;
    public StopShooter() {
        super("StartShooter");
        m_shooter = Shooter.getInstance();
        addRequirements(m_shooter);
    }

    @Override
    public void initialize() {
        m_shooter.targetVelocity(0);
    }
}
