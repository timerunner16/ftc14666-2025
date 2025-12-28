package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.SubsystemBase;
import org.firstinspires.ftc.teamcode.Constants.IntakeConstants;


public class Channel extends SubsystemBase {
    private static Channel instance = null;
    
    private DcMotor m_channelMotor;
    
    private double targetSpeed = 0.0;
    private double speed = 0.0;
    
    private Channel() {
        super();
        HardwareMap hardwareMap = FTCRobot.getInstance().getHardwareMap();
        m_channelMotor = hardwareMap.get(DcMotor.class, "channel_motor");
    }
    
    public static Channel getInstance() {
        if (instance == null) instance = new Channel();
        return instance;
    }

    @Override
    public void cleanup() {
        instance = null;
    }

    public void setChannelPower(double power) {
        m_channelMotor.setPower(power);
    }
    
    public void channelIn() {
        targetSpeed = -IntakeConstants.kMaxSpinSpeed;
    }
    
    public void channelOut() {
        targetSpeed = IntakeConstants.kMaxSpinSpeed;
    }
    
    public void channelStop() {
        targetSpeed = 0;
    }
    
    @Override
    public void periodic() {
        speed += (targetSpeed - speed) * 0.05;
        setChannelPower(speed);
    }
}
