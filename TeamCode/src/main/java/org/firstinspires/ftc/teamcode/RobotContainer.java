package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.commands.autonomous.ExecuteAutoActions;
import org.firstinspires.ftc.teamcode.commands.autonomous.MoveForwardAndIntake;
import org.firstinspires.ftc.teamcode.commands.channel.ChannelSpinDown;
import org.firstinspires.ftc.teamcode.commands.channel.ChannelSpinUp;
import org.firstinspires.ftc.teamcode.commands.drive.StopDrive;
import org.firstinspires.ftc.teamcode.commands.intake.IntakeSpinIn;
import org.firstinspires.ftc.teamcode.commands.intake.IntakeSpinOut;
import org.firstinspires.ftc.teamcode.commands.intake.StartIntake;
import org.firstinspires.ftc.teamcode.commands.intake.StopIntake;
import org.firstinspires.ftc.teamcode.commands.routines.FullShoot;
import org.firstinspires.ftc.teamcode.commands.shooter.AutoShooterRPMControl;
import org.firstinspires.ftc.teamcode.commands.shooter.ManualShooterRPMControl;
import org.firstinspires.ftc.teamcode.commands.shooter.ShooterSpinDown;
import org.firstinspires.ftc.teamcode.commands.shooter.ShooterSpinToRPM;
import org.firstinspires.ftc.teamcode.commands.shooter.ShooterSpinUp;
import org.firstinspires.ftc.teamcode.commands.shooter.StartShooter;
import org.firstinspires.ftc.teamcode.commands.shooter.StopShooter;
import org.firstinspires.ftc.teamcode.commands.turret.AimAtApriltag;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.commands.drive.TankDrive;
import org.firstinspires.ftc.teamcode.commands.turret.DriveTurret;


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

        // initialize all commands for use in auto
        new ExecuteAutoActions(null);
        new MoveForwardAndIntake();
        new ChannelSpinDown();
        new ChannelSpinUp();
        new StopDrive();
        new TankDrive();
        new IntakeSpinIn();
        new IntakeSpinOut();
        new StartIntake();
        new StopIntake();
        new AutoShooterRPMControl();
        new ManualShooterRPMControl();
        new ShooterSpinDown();
        new ShooterSpinUp();
        new ShooterSpinToRPM(0);
        new StartShooter(3000);
        new StopShooter();
        new AimAtApriltag();
        new DriveTurret();
        new FullShoot(2700);
        new FullShoot(3000);

        if (FTCRobot.getInstance().getInTeleop()) {
            configureBindings();
        }
    }

    private void configureBindings() {
        m_OI.bindControls();
    }
}
