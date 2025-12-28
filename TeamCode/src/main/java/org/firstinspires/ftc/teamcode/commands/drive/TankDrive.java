package org.firstinspires.ftc.teamcode.commands.drive;

import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.Command;
import com.qualcomm.robotcore.hardware.Gamepad;
import org.firstinspires.ftc.teamcode.subsystems.Drive;


public class TankDrive extends Command {
    private Drive m_drive;
    
    public TankDrive() {
        super("TankDrive");
        m_drive = Drive.getInstance();
        addRequirements(m_drive);
    }
    
    @Override
    public void execute() {
        Gamepad driverGamepad = FTCRobot.getInstance().getDriverGamepad();

        m_drive.setPowers(
            driverGamepad.left_stick_y-driverGamepad.right_stick_x,
            driverGamepad.left_stick_y+driverGamepad.right_stick_x);
        /*m_drive.setPowers(
            driverGamepad.left_stick_y-driverGamepad.left_stick_x,
            driverGamepad.left_stick_y+driverGamepad.left_stick_x);*/
    }
}
