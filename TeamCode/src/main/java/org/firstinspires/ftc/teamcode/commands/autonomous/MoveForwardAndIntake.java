package org.firstinspires.ftc.teamcode.commands.autonomous;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import com.qualcomm.robotcore.util.ElapsedTime;


public class MoveForwardAndIntake extends Command {
    private ElapsedTime m_timer;
    private Drive m_drive;
    private FTCRobot.MixedTelemetry m_telemetry;
    
    public MoveForwardAndIntake() {
        super("MoveForwardAndIntake");
        m_drive = Drive.getInstance();
        m_timer = new ElapsedTime();
        m_telemetry = FTCRobot.getInstance().getTelemetry();
    }
    
    @Override
    public void initialize() {
        m_timer.reset();
    }
    
    @Override
    public void execute() {
        m_telemetry.addData("time", m_timer.seconds());
    }
}