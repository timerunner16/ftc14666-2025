package org.firstinspires.ftc.teamcode.commands.shooter;

import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.Command;
import com.qualcomm.robotcore.hardware.Gamepad;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;


public class ManualShooterRPMControl extends Command {
    private Shooter m_shooter;
    
    public double m_rpm;
    public double m_qrpm;
    
    public ManualShooterRPMControl() {
        super("ManualShooterRPMControl");
        m_shooter = Shooter.getInstance();
        addRequirements(m_shooter);
    }
    
    @Override
    public void initialize() {
        m_rpm = 0;
        m_qrpm = 0;
    }
    
    @Override
    public void execute() {
        Gamepad operatorGamepad = FTCRobot.getInstance().getOperatorGamepad();
        operatorGamepad.rumble(1.0, 1.0, Gamepad.RUMBLE_DURATION_CONTINUOUS);
        
        m_rpm += operatorGamepad.right_stick_y * 1.0/50.0 * 1000.0;
        m_qrpm = (int)(m_rpm/100.0)*100.0;
        
        FTCRobot.getInstance().getTelemetry().addData("Shooter RPM Target", m_qrpm);
        
        double diff = m_shooter.getRPM() - m_qrpm;
        FTCRobot.getInstance().getTelemetry().addData("Shooter RPM Diff", diff);
        
        m_shooter.targetVelocity(m_shooter.RPMToVelocity(m_qrpm));
    }
    
    public void end(boolean interrupted) {
        m_rpm = 0;
        m_qrpm = 0;
        m_shooter.targetPower(0);
    }
}
