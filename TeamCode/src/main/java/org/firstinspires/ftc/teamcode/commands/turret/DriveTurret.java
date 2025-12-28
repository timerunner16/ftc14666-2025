package org.firstinspires.ftc.teamcode.commands.turret;

import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.Command;
import com.qualcomm.robotcore.hardware.Gamepad;
import org.firstinspires.ftc.teamcode.subsystems.Turret;


public class DriveTurret extends Command {
    private Turret m_turret;
    
    public DriveTurret() {
        super("DriveTurret");
        m_turret = Turret.getInstance();
        addRequirements(m_turret);
    }
    
    @Override
    public void execute() {
        Gamepad operatorGamepad = FTCRobot.getInstance().getOperatorGamepad();

        m_turret.setPower(operatorGamepad.right_stick_x);
    }
}
