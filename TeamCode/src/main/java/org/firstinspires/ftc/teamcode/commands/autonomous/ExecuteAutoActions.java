package org.firstinspires.ftc.teamcode.commands.autonomous;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Channel;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.AutoAction;

import java.util.ArrayList;

public class ExecuteAutoActions extends Command {
    ArrayList<AutoAction> m_autoActions;
    Drive m_drive;
    Intake m_intake;
    Turret m_turret;
    Channel m_channel;
    Shooter m_shooter;

    AutoAction m_currentAction;
    int actionIndex = 0;

    public ExecuteAutoActions(ArrayList<AutoAction> autoActions) {
        m_autoActions = autoActions;
        m_drive = Drive.getInstance();
        m_intake = Intake.getInstance();
        m_turret = Turret.getInstance();
        m_channel = Channel.getInstance();
        m_shooter = Shooter.getInstance();
        addRequirements(m_drive, m_intake, m_turret, m_channel, m_shooter);

        m_currentAction = m_autoActions.get(0);
        actionIndex = 0;
    }

    @Override
    public void initialize() {
        m_currentAction = m_autoActions.get(0);
        actionIndex = 0;
    }

    @Override
    public void execute() {
        double leftPower = 0.0;
        double rightPower = 0.0;
        if (Math.abs(m_currentAction.distanceLeft) > 0) {
            double x = m_currentAction.distanceLeft;
            leftPower = Math.signum(x) * (Math.sqrt(-Math.pow(x, 2) + 1) + 1);
            leftPower = Math.min(leftPower, 1);
        }
        if (Math.abs(m_currentAction.distanceRight) > 0) {
            double x = m_currentAction.distanceRight;
            rightPower = Math.signum(x) * (Math.sqrt(-Math.pow(x, 2) + 1) + 1);
            rightPower = Math.min(rightPower, 1);
        }

        if (m_currentAction.distanceLeft > m_currentAction.distanceRight) {
            rightPower *= m_currentAction.distanceRight/m_currentAction.distanceLeft;
        } else {
            leftPower *= m_currentAction.distanceLeft/m_currentAction.distanceRight;
        }
        m_drive.setPowers(leftPower, rightPower);

        m_currentAction.distanceLeft -= m_drive.getLeftDelta();
        m_currentAction.distanceRight -= m_drive.getRightDelta();
    }
}
