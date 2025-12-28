package org.firstinspires.ftc.teamcode.commands.shooter;

import java.util.List;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes.FiducialResult;
import org.firstinspires.ftc.teamcode.Command;
import com.qualcomm.robotcore.hardware.Gamepad;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Vision;
import org.firstinspires.ftc.teamcode.util.DoubleLerpGraph;


public class AutoShooterRPMControl extends Command {
    private Shooter m_shooter;
    private Vision m_vision;
    private double m_rpm;
    private DoubleLerpGraph m_rpmGraph;
    
    public AutoShooterRPMControl() {
        super("AutoShooterRPMControl");
        m_shooter = Shooter.getInstance();
        m_vision = Vision.getInstance();
        addRequirements(m_shooter);
        m_rpmGraph = new DoubleLerpGraph();
        m_rpmGraph.add(0.9144, 2700.0);
        m_rpmGraph.add(1.676, 3000.0);
        m_rpmGraph.add(1.828, 3000.0);
        m_rpmGraph.add(2.136, 3100.0);
        m_rpmGraph.add(2.286, 3200.0);
        m_rpmGraph.add(3.204, 3500.0);
    }
    
    @Override
    public void initialize() {
        m_rpm = 0;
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
            Pose3D botpose = target.getCameraPoseTargetSpace();
            double l2 =
                botpose.getPosition().x*botpose.getPosition().x +
                botpose.getPosition().z*botpose.getPosition().z;
            double l = Math.sqrt(l2);
            FTCRobot.getInstance().getTelemetry().addData("botpose", botpose.toString());
            FTCRobot.getInstance().getTelemetry().addData("Distance", l);
            m_rpm = -m_rpmGraph.interpolate(l);
        } else m_rpm = -2700;
        FTCRobot.getInstance().getTelemetry().addData("Sees Target?", target != null);
        FTCRobot.getInstance().getTelemetry().addData("Shooter RPM Target", m_rpm);
        
        double diff = m_shooter.getRPM() - m_rpm;
        FTCRobot.getInstance().getTelemetry().addData("Shooter RPM Diff", diff);
        
        m_shooter.targetVelocity(m_shooter.RPMToVelocity(m_rpm));
    }
    
    public void end(boolean interrupted) {
        m_rpm = 0;
        m_shooter.targetPower(0);
    }
}
