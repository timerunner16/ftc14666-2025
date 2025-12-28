package org.firstinspires.ftc.teamcode.commands.drive;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.subsystems.Drive;


public class StopDrive extends Command {
    private Drive m_drive;

    public StopDrive() {
        super("StopDrive");
        m_drive = Drive.getInstance();
        addRequirements(m_drive);
    }
    
    @Override
    public void execute() {
        m_drive.setPowers(0,0);
    }
}
