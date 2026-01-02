package org.firstinspires.ftc.teamcode.commands.autonomous;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.util.AutoAction;

@Config
public class MoveToTargetPosition extends Command {
    public static double m_targetPosition;
    public static boolean m_turning;

    private double m_leftStartPosition;
    private double m_rightStartPosition;
    private final Drive m_drive;

    private double m_targetPositionLast;
    private boolean m_turningLast;

    public MoveToTargetPosition() {
        super("MoveToTargetPosition");
        m_drive = Drive.getInstance();
        m_targetPosition = 0;
        m_targetPositionLast = 0;
        m_turning = false;
        m_turningLast = false;
        m_leftStartPosition = m_drive.getLeftPosition();
        m_rightStartPosition = m_drive.getRightPosition();
        addRequirements(m_drive);
    }

    @Override
    public void initialize() {
        m_targetPosition = 0;
        m_targetPositionLast = 0;
        m_turning = false;
        m_turningLast = false;
        m_leftStartPosition = m_drive.getLeftPosition();
        m_rightStartPosition = m_drive.getRightPosition();
    }

    @Override
    public void execute() {
        if (m_targetPosition != m_targetPositionLast) {
            if (m_turning != m_turningLast) m_turningLast = m_turning;
            m_targetPositionLast = m_targetPosition;
        }
        if (m_turningLast) {
            double angle = m_targetPositionLast*Math.PI/180;
            double dLeft = angle * Constants.DriveConstants.kWheelDistance/2;
            double dRight = -angle * Constants.DriveConstants.kWheelDistance/2;
            m_drive.setTargetPositions(m_leftStartPosition - dLeft, m_rightStartPosition + dRight);
        } else {
            m_drive.setTargetPositions(m_leftStartPosition - m_targetPositionLast, m_rightStartPosition + m_targetPositionLast);
        }

        FTCRobot.getInstance().getTelemetry().addData("Finished", m_drive.leftAtTargetPosition() && m_drive.rightAtTargetPosition());
    }
}
