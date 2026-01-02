package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.commands.autonomous.MoveToTargetPosition;
import org.firstinspires.ftc.teamcode.commands.intake.IntakeSpinIn;
import org.firstinspires.ftc.teamcode.commands.intake.IntakeSpinOut;
import org.firstinspires.ftc.teamcode.commands.channel.ChannelSpinUp;
import org.firstinspires.ftc.teamcode.commands.channel.ChannelSpinDown;
import org.firstinspires.ftc.teamcode.commands.routines.FullShoot;
import org.firstinspires.ftc.teamcode.commands.shooter.ShooterSpinUp;
import org.firstinspires.ftc.teamcode.commands.shooter.ShooterSpinDown;
import org.firstinspires.ftc.teamcode.commands.shooter.*;
import org.firstinspires.ftc.teamcode.commands.turret.AimAtApriltag;
import org.firstinspires.ftc.teamcode.util.Trigger;

public class OI {
    private static OI m_OI = null;
    
    private OI() {
        // configure drive inputs
    }
    
    public static OI getInstance() {
        if (m_OI == null) {
            m_OI = new OI();
        }
        return m_OI;
    }

    public static void cleanup() {
        m_OI = null;
    }
    
    public void bindControls() {
        Gamepad driverGamepad = FTCRobot.getInstance().getDriverGamepad();
        Gamepad operatorGamepad = FTCRobot.getInstance().getOperatorGamepad();

        new Trigger(() -> {return driverGamepad.a;})
            .toggle(new MoveToTargetPosition());
            
        // channel
        new Trigger(() -> {return operatorGamepad.left_trigger > 0.5;})
            .whileTrue(new ChannelSpinUp());
        new Trigger(() -> {return operatorGamepad.right_trigger > 0.5;})
            .whileTrue(new ChannelSpinDown());
        
        // shooter
        new Trigger(() -> {return operatorGamepad.left_bumper;})
            .whileTrue(new ShooterSpinUp());
        new Trigger(() -> {return operatorGamepad.right_bumper;})
            .whileTrue(new ShooterSpinDown());
        /*new Trigger(() -> operatorGamepad.a)
            .whileTrue(new FullShoot(2700));
        new Trigger(() -> operatorGamepad.b)
            .whileTrue(new FullShoot(3500));
        new Trigger(() -> operatorGamepad.x)
                .whileTrue(new FullShoot(3000));
        new Trigger(() -> operatorGamepad.y)
                .whileTrue(new FullShoot(3200));*/
        new Trigger(() -> {return operatorGamepad.a;})
            .whileTrue(new ShooterSpinToRPM(2700));
        new Trigger(() -> {return operatorGamepad.x;})
            .whileTrue(new ShooterSpinToRPM(3000));
        new Trigger(() -> {return operatorGamepad.y;})
            .whileTrue(new ShooterSpinToRPM(3200));
        new Trigger(() -> {return operatorGamepad.b;})
            .whileTrue(new ShooterSpinToRPM(3500));
        new Trigger(() -> {return operatorGamepad.back;})
            .whileTrue(new FullShoot(3550));

        // intake
        new Trigger(() -> {return operatorGamepad.dpad_down;})
            .whileTrue(new IntakeSpinIn());
        new Trigger(() -> {return operatorGamepad.dpad_up;})
            .whileTrue(new IntakeSpinOut());
    }
}
