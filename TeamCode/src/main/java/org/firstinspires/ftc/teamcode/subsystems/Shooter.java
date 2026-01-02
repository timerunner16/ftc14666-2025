package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.MotorControlAlgorithm;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.SubsystemBase;
import org.firstinspires.ftc.teamcode.Constants.ShooterConstants;


public class Shooter extends SubsystemBase {
    private static Shooter instance = null;
    
    private final DcMotorEx m_shooterMotorA;
    private final DcMotorEx m_shooterMotorB;
    
    private double m_targetPower = 0.0;
    private double m_power = 0.0;
    
    public boolean m_velocityLast = false;
    public double m_targetVelocity = 0;
    
    private Shooter() {
        super();
        HardwareMap hardwareMap = FTCRobot.getInstance().getHardwareMap();
        m_shooterMotorA = hardwareMap.get(DcMotorEx.class, "shooter_motor_a");
        m_shooterMotorB = hardwareMap.get(DcMotorEx.class, "shooter_motor_b");
    }
    
    public static Shooter getInstance() {
        if (instance == null) instance = new Shooter();
        return instance;
    }

    @Override
    public void cleanup() {
        instance = null;
    }

    public double velocityToRPM(double velocity) {
        return (velocity*60)/ShooterConstants.kTicksPerRevolution;
    }
    
    public double RPMToVelocity(double RPM) {
        return (RPM/60)*ShooterConstants.kTicksPerRevolution;
    }
    
    public void setShooterPower(double power) {
        m_shooterMotorA.setPower(power*ShooterConstants.kMaxSpinPower);
        m_shooterMotorB.setPower(-power*ShooterConstants.kMaxSpinPower);
    }
    
    public void setShooterVelocity(double velocity) {
        m_shooterMotorA.setVelocity(velocity);
        m_shooterMotorB.setVelocity(-velocity);
    }
    
    public void targetPower(double power) {
        m_targetPower = power;
        m_velocityLast = false;
    }
    
    public void targetVelocity(double velocity) {
        setShooterVelocity(velocity);
        m_targetVelocity = velocity;
        m_velocityLast = true;
    }
    
    public void shooterIn() {
        targetPower(-1.0);
    }
    
    public void shooterOut() {
        targetPower(1.0);
    }
    
    public void shooterStop() {
        targetVelocity(0);
    }
    
    public double getVelocity() {
        return m_shooterMotorA.getVelocity();
    }
    
    public double getRPM() {
        return velocityToRPM(getVelocity());
    }
    
    @Override
    public void periodic() {
        PIDFCoefficients coefficients = new PIDFCoefficients();
        coefficients.p = ShooterConstants.kP;
        coefficients.i = ShooterConstants.kI;
        coefficients.d = ShooterConstants.kD;
        coefficients.f = ShooterConstants.kF;
        coefficients.algorithm = MotorControlAlgorithm.PIDF;
        try {
            m_shooterMotorA.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients);
            m_shooterMotorB.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (!m_velocityLast) {
            m_power += (m_targetPower - m_power) * 0.05;
            setShooterPower(m_power);
        } else {
            FTCRobot.getInstance().getTelemetry().addData("Target Shooter RPM", velocityToRPM(m_targetVelocity));
        }
        FTCRobot.getInstance().getTelemetry().addData("Shooter RPM", getRPM());
    }
}
