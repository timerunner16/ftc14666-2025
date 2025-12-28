package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.SubsystemBase;
import org.firstinspires.ftc.teamcode.Constants.IntakeConstants;


public class Turret extends SubsystemBase {
    private static Turret instance = null;
    
    private DcMotor m_turretMotor;
    
    private double speed = 0.0;
    
    private Turret() {
        super();
        HardwareMap hardwareMap = FTCRobot.getInstance().getHardwareMap();
        m_turretMotor = hardwareMap.get(DcMotor.class, "turret_motor");
    }
    
    public static Turret getInstance() {
        if (instance == null) instance = new Turret();
        return instance;
    }

    @Override
    public void cleanup() {
        instance = null;
    }

    public void setPower(double power) {
        m_turretMotor.setPower(power);
    }
    
    public void left() {
        speed = -IntakeConstants.kMaxSpinSpeed;
    }
    
    public void right() {
        speed = IntakeConstants.kMaxSpinSpeed;
    }
    
    @Override
    public void periodic() {
        setPower(speed);
        speed -= speed * 0.05;
    }
}
