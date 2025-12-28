package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;


public class FTCRobot {
    private static FTCRobot instance = null;
    
    private final HardwareMap m_hardwareMap;
    private final Telemetry m_telemetry;
    private final Gamepad m_gamepad1;
    private final Gamepad m_gamepad2;
    private final boolean m_inTeleop;
    
    private final RobotContainer m_robotContainer;

    private final ElapsedTime m_elapsedTime;

    private double m_timeA;
    private double m_timeB;
    private double m_timeDeltaSeconds;
    
    private FTCRobot(
            HardwareMap hardwareMap, Telemetry telemetry,
            Gamepad gamepad1, Gamepad gamepad2,
            boolean inTeleop) {
        m_hardwareMap = hardwareMap;
        m_telemetry = telemetry;
        m_gamepad1 = gamepad1;
        m_gamepad2 = gamepad2;
        m_inTeleop = inTeleop;
        instance = this;

        m_robotContainer = new RobotContainer();

        m_elapsedTime = new ElapsedTime();
        m_timeA = m_elapsedTime.seconds();
        m_timeB = m_elapsedTime.seconds();
        m_timeDeltaSeconds = 0;
    }
    
    public static FTCRobot getInstance() {
        return instance;
    }

    public static void cleanup() {
        CommandScheduler.cleanup();
        OI.cleanup();
        if (instance != null) instance = null;
    }
    
    public static FTCRobot createFTCRobot(
            HardwareMap hardwareMap, Telemetry telemetry,
            Gamepad gamepad1, Gamepad gamepad2,
            boolean inTeleop) {
        cleanup();
        instance = new FTCRobot(
            hardwareMap, telemetry,
            gamepad1, gamepad2,
            inTeleop);
        return instance;
    }
    
    public void process() {
        m_timeA = m_elapsedTime.seconds();
        m_timeDeltaSeconds = m_timeA-m_timeB;
        m_timeB = m_timeA;

        CommandScheduler scheduler = CommandScheduler.getInstance();
        scheduler.process();
        
        m_telemetry.update();
    }
    
    public HardwareMap getHardwareMap() {
        return m_hardwareMap;
    }
    
    public Telemetry getTelemetry() {
        return m_telemetry;
    }
    
    public Gamepad getDriverGamepad() {
        return m_gamepad1;
    }
    
    public Gamepad getOperatorGamepad() {
        return m_gamepad2;
    }
    
    public boolean getInTeleop() {
        return m_inTeleop;
    }

    public double getTimeDeltaSeconds() {
        return m_timeDeltaSeconds;
    }
}
