package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.Gamepad;
import org.firstinspires.ftc.teamcode.util.Trigger;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.commands.shooter.ManualShooterRPMControl;
import org.firstinspires.ftc.teamcode.commands.TankDrive;
import org.firstinspires.ftc.teamcode.commands.DriveTurret;


public class RobotContainer {
    private final OI m_OI;

    public RobotContainer() {
        m_OI = OI.getInstance();

        Intake intake = Intake.getInstance();
        Shooter shooter = Shooter.getInstance();
        Drive drive = Drive.getInstance();
        drive.setDefaultCommand(new TankDrive());
        Turret turret = Turret.getInstance();
        turret.setDefaultCommand(new DriveTurret());

        if (FTCRobot.getInstance().getInTeleop()) {
            configureBindings();
        }
    }

    private void configureBindings() {
        m_OI.bindControls();
    }
}
