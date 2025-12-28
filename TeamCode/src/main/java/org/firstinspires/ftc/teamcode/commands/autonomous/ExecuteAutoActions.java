package org.firstinspires.ftc.teamcode.commands.autonomous;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.CommandScheduler;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.subsystems.Channel;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.AutoAction;

import java.util.ArrayList;

public class ExecuteAutoActions extends Command {
    private final ArrayList<AutoAction> m_autoActions;
    private final Drive m_drive;

    AutoAction m_currentAction;
    int m_actionIndex;
    boolean m_scheduledCommand;
    boolean m_leftFinished;
    boolean m_rightFinished;
    boolean m_isFinished;

    public ExecuteAutoActions(ArrayList<AutoAction> autoActions) {
        super("ExecuteAutoActions");
        m_autoActions = autoActions;
        m_drive = Drive.getInstance();
        addRequirements(m_drive, Intake.getInstance(), Turret.getInstance(), Channel.getInstance(), Shooter.getInstance());
    }

    @Override
    public void initialize() {
        m_isFinished = false;
        switchAction(0);
    }

    @Override
    public void execute() {
        if (m_currentAction == null) return;
        FTCRobot.getInstance().getTelemetry().addData("Running auto index", m_actionIndex);
        if (m_currentAction.commandToRun != null) {
            if (m_currentAction.commandToRun.equals("Delay")) {
                m_currentAction.commandDuration -= FTCRobot.getInstance().getTimeDeltaSeconds();
                FTCRobot.getInstance().getTelemetry().addData("Delay Remaining", m_currentAction.commandDuration);
                m_drive.setPowers(0,0);
                if (m_currentAction.commandDuration <= 0) switchAction(++m_actionIndex);
            } else {
                Command command = CommandScheduler.getInstance().getNamedCommand(m_currentAction.commandToRun);
                System.out.println("Command obtained: " + command);
                if (command != null) {
                    if (!m_scheduledCommand) {
                        command.initialize();
                        m_scheduledCommand = true;
                    }

                    command.execute();

                    m_currentAction.commandDuration -= FTCRobot.getInstance().getTimeDeltaSeconds();

                    if (command.isFinished() || m_currentAction.commandDuration <= 0) {
                        command.end(!command.isFinished());
                        switchAction(++m_actionIndex);
                    } else {
                        System.out.println("CommandToRun: " + m_currentAction.commandToRun);
                        System.out.println("CommandDuration: " + m_currentAction.commandDuration);
                        FTCRobot.getInstance().getTelemetry().addData("CommandToRun", m_currentAction.commandToRun);
                        FTCRobot.getInstance().getTelemetry().addData("CommandDuration", m_currentAction.commandDuration);
                    }
                } else switchAction(++m_actionIndex);
            }
        } else {
            /*double leftPower = 0.0;
            double rightPower = 0.0;
            if (Math.abs(m_currentAction.distanceLeft) > 1E-2) {
                double x = m_currentAction.distanceLeft;
                leftPower = Math.signum(x) * Math.sqrt(-Math.pow(Math.abs(x)-1, 2) + 1);
                leftPower = Math.max(Math.min(leftPower, 1), -1);
                if (x > 1 || x < -1) leftPower = Math.signum(x);
            } else m_leftFinished = true;
            if (Math.abs(m_currentAction.distanceRight) > 1E-2) {
                double x = m_currentAction.distanceRight;
                rightPower = Math.signum(x) * Math.sqrt(-Math.pow(x-1, 2) + 1);
                rightPower = Math.max(Math.min(rightPower, 1), -1);
                if (x > 1 || x < -1) rightPower = Math.signum(x);
            } else m_rightFinished = true;

            m_drive.setPowers(leftPower, rightPower);

            System.out.println("DistanceLeft: " + m_currentAction.distanceLeft);
            System.out.println("DistanceRight: " + m_currentAction.distanceRight);
            FTCRobot.getInstance().getTelemetry().addData("DistanceLeft", m_currentAction.distanceLeft);
            FTCRobot.getInstance().getTelemetry().addData("DistanceRight", m_currentAction.distanceRight);
            FTCRobot.getInstance().getTelemetry().addData("LeftPower", leftPower);
            FTCRobot.getInstance().getTelemetry().addData("RightPower", rightPower);

            if (Math.signum(m_currentAction.distanceLeft - m_drive.getLeftDelta()) != Math.signum(m_currentAction.distanceLeft)) m_leftFinished = true;
            if (Math.signum(m_currentAction.distanceRight - m_drive.getRightDelta()) != Math.signum(m_currentAction.distanceRight)) m_rightFinished = true;

            m_currentAction.distanceLeft -= m_drive.getLeftDelta();
            m_currentAction.distanceRight -= m_drive.getRightDelta();*/

            m_drive.setTargetPositions(-m_currentAction.distanceLeft, m_currentAction.distanceRight);

            FTCRobot.getInstance().getTelemetry().addData("distanceLeft", m_currentAction.distanceLeft);
            FTCRobot.getInstance().getTelemetry().addData("distanceRight", m_currentAction.distanceRight);

            if (m_drive.leftAtTargetPosition()) m_leftFinished = true;
            if (m_drive.rightAtTargetPosition()) m_rightFinished = true;

            if (m_leftFinished && m_rightFinished) switchAction(++m_actionIndex);
        }
    }

    private AutoAction copyAction(AutoAction autoAction) {
        return new AutoAction(
                autoAction.distanceLeft, autoAction.distanceRight,
                autoAction.commandToRun, autoAction.commandDuration);
    }

    private void switchAction(int actionIndex) {
        if (actionIndex >= m_autoActions.size()) {
            m_isFinished = true;
            m_actionIndex = 0;
            m_currentAction = null;
            System.out.println("Finished auto");
        } else {
            m_actionIndex = actionIndex;
            m_currentAction = copyAction(m_autoActions.get(m_actionIndex));
            m_scheduledCommand = false;
            m_leftFinished = false;
            m_rightFinished = false;
            m_currentAction.distanceLeft += m_drive.getLeftPosition();
            m_currentAction.distanceRight += m_drive.getRightPosition();
            System.out.println("Switching to action index: " + m_actionIndex);
            System.out.println("New distance left: " + m_currentAction.distanceLeft);
            System.out.println("New distance right: " + m_currentAction.distanceRight);
            System.out.println("New command to run: " + m_currentAction.commandToRun);
            System.out.println("New command duration: " + m_currentAction.commandDuration);
        }
    }

    @Override
    public boolean isFinished() {
        return m_isFinished;
    }

    @Override
    public void end(boolean interrupted) {
        if (!interrupted) m_drive.setPowers(0, 0);
    }
}
