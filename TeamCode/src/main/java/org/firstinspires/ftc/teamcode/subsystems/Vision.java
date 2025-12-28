package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.SubsystemBase;
import org.firstinspires.ftc.teamcode.Constants.IntakeConstants;


public class Vision extends SubsystemBase {
    private static Vision instance = null;
    
    private Limelight3A m_limelight = null;
    
    private Vision() {
        super();
        HardwareMap hardwareMap = FTCRobot.getInstance().getHardwareMap();
        //m_limelight = hardwareMap.get(Limelight3A.class, "limelight");
        //m_limelight.pipelineSwitch(0);
        //m_limelight.start();
    }
    
    public static Vision getInstance() {
        if (instance == null) instance = new Vision();
        return instance;
    }

    @Override
    public void cleanup() {
        instance = null;
    }

    public LLResult getResult() {
        return null;
        //return m_limelight.getLatestResult();
    }
    
    @Override
    public void periodic() {
        //LLResult result = getResult();
        //FTCRobot.getInstance().getTelemetry().addData("botpose", result.getBotpose().toString());
        //FTCRobot.getInstance().getTelemetry().addData("version", m_limelight.getDeviceName());
    }
}
