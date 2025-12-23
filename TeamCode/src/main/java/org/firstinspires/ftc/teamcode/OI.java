package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.Gamepad;
import org.firstinspires.ftc.teamcode.commands.IntakeSpinIn;
import org.firstinspires.ftc.teamcode.commands.IntakeSpinOut;
import org.firstinspires.ftc.teamcode.commands.ChannelSpinUp;
import org.firstinspires.ftc.teamcode.commands.ChannelSpinDown;
import org.firstinspires.ftc.teamcode.commands.ShooterSpinUp;
import org.firstinspires.ftc.teamcode.commands.ShooterSpinDown;
import org.firstinspires.ftc.teamcode.commands.shooter.*;
import org.firstinspires.ftc.teamcode.commands.TargetApriltag;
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
    
    public void bindControls() {
        Gamepad driverGamepad = FTCRobot.getInstance().getDriverGamepad();
        Gamepad operatorGamepad = FTCRobot.getInstance().getOperatorGamepad();
            
        // turret
        new Trigger(() -> {return operatorGamepad.a;})
            .toggle(new TargetApriltag());
            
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
        new Trigger(() -> {return operatorGamepad.a;})
            .whileTrue(new ShooterSpinToRPM(2700));
        new Trigger(() -> {return operatorGamepad.x;})
            .whileTrue(new ShooterSpinToRPM(3000));
        new Trigger(() -> {return operatorGamepad.y;})
            .whileTrue(new ShooterSpinToRPM(3200));
        new Trigger(() -> {return operatorGamepad.b;})
            .whileTrue(new ShooterSpinToRPM(3500));
        
        // intake
        new Trigger(() -> {return operatorGamepad.dpad_down;})
            .whileTrue(new IntakeSpinIn());
        new Trigger(() -> {return operatorGamepad.dpad_up;})
            .whileTrue(new IntakeSpinOut());
    }
}
