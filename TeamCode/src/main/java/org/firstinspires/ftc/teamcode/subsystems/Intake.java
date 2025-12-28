package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.SubsystemBase;
import org.firstinspires.ftc.teamcode.Constants.IntakeConstants;


public class Intake extends SubsystemBase {
    private static Intake instance = null;
    
    private DcMotor m_intakeMotor;
    
    private double intakeTargetSpeed = 0.0;
    private double intakeSpeed = 0.0;
    
    private Intake() {
        super();
        HardwareMap hardwareMap = FTCRobot.getInstance().getHardwareMap();
        m_intakeMotor = hardwareMap.get(DcMotor.class, "intake_motor");
    }
    
    public static Intake getInstance() {
        if (instance == null) instance = new Intake();
        return instance;
    }

    @Override
    public void cleanup() {
        instance = null;
    }

    public void setIntakePower(double power) {
        m_intakeMotor.setPower(power);
    }
    
    public void intakeIn() {
        intakeTargetSpeed = -IntakeConstants.kMaxSpinSpeed;
    }
    
    public void intakeOut() {
        intakeTargetSpeed = IntakeConstants.kMaxSpinSpeed;
    }
    
    public void intakeStop() {
        intakeTargetSpeed = 0;
    }
    
    @Override
    public void periodic() {
        intakeSpeed += (intakeTargetSpeed - intakeSpeed) * 0.05;
        setIntakePower(intakeSpeed);
    }
}
