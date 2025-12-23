package org.firstinspires.ftc.teamcode.commands;

import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes.FiducialResult;
import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.FTCRobot;
import com.qualcomm.robotcore.hardware.Gamepad;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.subsystems.Vision;
import java.util.List;


public class TargetApriltag extends Command {
    private Turret m_turret;
    private Vision m_vision;
    
    public TargetApriltag() {
        m_turret = Turret.getInstance();
        m_vision = Vision.getInstance();
        addRequirements(m_turret);
    }
    
    @Override
    public void execute() {
        LLResult result = m_vision.getResult();
        FiducialResult target = null;
        if (result != null && result.isValid()) {
            List<FiducialResult> fiducials = result.getFiducialResults();
            for (FiducialResult fiducial : fiducials) {
                if (fiducial.getFiducialId() == 11) target = fiducial;
            }
        }
        
        if (target != null) {
            double tx = target.getTargetXDegrees();
            double speed = Math.min(Math.max(tx*0.02, -0.2), 0.2)*5.0;
            
            m_turret.setPower(speed);
            
            FTCRobot.getInstance().getTelemetry().addData("TargetApriltag[tx]", tx);
            FTCRobot.getInstance().getTelemetry().addData("TargetApriltag[speed]", speed);
        } else {
            FTCRobot.getInstance().getTelemetry().addData("TargetApriltag[target]", 0);
            m_turret.setPower(0);
        }
    }
}
