package org.firstinspires.ftc.teamcode.commands.routines;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.Constants.ShooterConstants;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.subsystems.Channel;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

import java.util.ArrayList;

public class FullShoot extends Command {
    private final double m_rpm;
    private double m_rpmThreshold;
    private final Channel m_channel;
    private final Shooter m_shooter;
    private final Intake m_intake;
    private final ArrayList<Double> m_recentRPMs;

    public FullShoot(double shooterRPM) {
        super("FullShoot" + (int)shooterRPM);
        m_rpm = shooterRPM;
        m_rpmThreshold = ShooterConstants.kTargetRPMThreshold;
        m_recentRPMs = new ArrayList<>();
        m_channel = Channel.getInstance();
        m_shooter = Shooter.getInstance();
        m_intake = Intake.getInstance();
        addRequirements(m_channel, m_shooter);
    }

    @Override
    public void initialize() {
        m_rpmThreshold = ShooterConstants.kTargetRPMThreshold;
        m_recentRPMs.clear();
    }

    @Override
    public void execute() {
        m_shooter.targetVelocity(m_shooter.RPMToVelocity(m_rpm));

        m_recentRPMs.add(0, m_shooter.getRPM());
        if (m_recentRPMs.size() > 30) m_recentRPMs.remove(30);

        double averageRPM = 0;
        for (Double RPM : m_recentRPMs) {
            averageRPM += RPM;
        }
        averageRPM /= m_recentRPMs.size();

        m_rpmThreshold += ShooterConstants.kTargetRMThresholdExpansion * FTCRobot.getInstance().getTimeDeltaSeconds();

        FTCRobot.getInstance().getTelemetry().addData("averageRPM", averageRPM);

        if (Math.abs(m_rpm-averageRPM) < m_rpmThreshold || !m_channel.getBallDetected()) {
            m_channel.channelIn();
            m_intake.intakeIn();
        } else {
            m_channel.channelStop();
            m_intake.intakeStop();
        }
    }

    @Override
    public void end(boolean interrupted) {
        m_shooter.targetVelocity(0);
        m_channel.channelStop();
        m_intake.intakeStop();
    }
}
