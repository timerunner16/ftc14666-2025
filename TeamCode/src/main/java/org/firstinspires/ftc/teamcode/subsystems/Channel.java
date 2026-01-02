package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.rev.Rev2mDistanceSensor;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.SubsystemBase;
import org.firstinspires.ftc.teamcode.Constants.ChannelConstants;


public class Channel extends SubsystemBase {
    private static Channel instance = null;
    
    private DcMotor m_channelMotor;
    private RevColorSensorV3 m_beambreakA;
    private RevColorSensorV3 m_beambreakB;
    private Rev2mDistanceSensor m_distanceA;
    
    private double targetSpeed = 0.0;
    private double speed = 0.0;
    
    private Channel() {
        super();
        HardwareMap hardwareMap = FTCRobot.getInstance().getHardwareMap();
        m_channelMotor = hardwareMap.get(DcMotor.class, "channel_motor");
        m_distanceA = hardwareMap.get(Rev2mDistanceSensor.class, "distanceA");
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
        targetSpeed = -ChannelConstants.kMaxSpinSpeed;
    }
    
    public void channelOut() {
        targetSpeed = ChannelConstants.kMaxSpinSpeed;
    }
    
    public void channelStop() {
        targetSpeed = 0;
    }

    public boolean getBallDetected() {
        return m_distanceA.getDistance(DistanceUnit.INCH) < ChannelConstants.kBallDistanceThreshold;
    }
    
    @Override
    public void periodic() {
        speed += (targetSpeed - speed) * FTCRobot.getInstance().getTimeDeltaSeconds();
        setChannelPower(speed);

        FTCRobot.getInstance().getTelemetry().addData("Distance", m_distanceA.getDistance(DistanceUnit.INCH));
        FTCRobot.getInstance().getTelemetry().addData("BallDetected", (getBallDetected() ? 1 : 0));
    }
}
