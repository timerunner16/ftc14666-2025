package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.io.File;
import java.util.Arrays;


public class FTCRobot {
    private static FTCRobot instance = null;
    
    private final HardwareMap m_hardwareMap;

    public static class MixedTelemetry {
        Telemetry m_telemetryA;
        Telemetry m_telemetryB;

        public MixedTelemetry(Telemetry a, Telemetry b) {
            m_telemetryA = a;
            m_telemetryB = b;
        }

        public void addData(String caption, Object value) {
            m_telemetryA.addData(caption, value);
            m_telemetryB.addData(caption, value);
        }

        public void update() {
            m_telemetryA.update();
            m_telemetryB.update();
        }
    }
    private final MixedTelemetry m_telemetry;
    private final Gamepad m_gamepad1;
    private final Gamepad m_gamepad2;
    private final boolean m_inTeleop;
    
    private final RobotContainer m_robotContainer;

    private final ElapsedTime m_elapsedTime;

    private double m_timeA;
    private double m_timeB;
    private double m_timeDeltaSeconds;
    private boolean m_timeReady;

    private String m_autoSDPath;
    
    private FTCRobot(
            HardwareMap hardwareMap, Telemetry telemetry,
            Gamepad gamepad1, Gamepad gamepad2,
            boolean inTeleop) {
        m_hardwareMap = hardwareMap;
        m_telemetry = new MixedTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        m_gamepad1 = gamepad1;
        m_gamepad2 = gamepad2;
        m_inTeleop = inTeleop;
        instance = this;

        m_robotContainer = new RobotContainer();

        m_elapsedTime = new ElapsedTime();
        m_timeA = m_elapsedTime.seconds();
        m_timeB = m_elapsedTime.seconds();
        m_timeDeltaSeconds = 0;
        m_timeReady = false;

        File storageFile = new File("/storage");
        if (storageFile.exists() && storageFile.isDirectory()) {
            File[] mountedFiles = storageFile.listFiles();
            if (mountedFiles == null) return;
            for (File mountedFile : mountedFiles) {
                if (!mountedFile.exists()) continue;
                if (!mountedFile.isDirectory()) continue;
                if (mountedFile.getName().equals("sdcard")) continue;

                String[] internalFiles = mountedFile.list();
                if (internalFiles == null) continue;
                if (Arrays.asList(internalFiles).contains(".autoSD")) {
                    m_autoSDPath = mountedFile.getAbsolutePath();
                    return;
                }
            }
        }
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
        if (m_timeReady) m_timeDeltaSeconds = m_timeA - m_timeB;
        else {
            m_timeDeltaSeconds = 0;
            m_timeReady = true;
        }
        m_timeB = m_timeA;

        CommandScheduler scheduler = CommandScheduler.getInstance();
        scheduler.process();
        
        m_telemetry.update();
    }
    
    public HardwareMap getHardwareMap() {
        return m_hardwareMap;
    }
    
    public MixedTelemetry getTelemetry() {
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

    public String getAutoSDPath() {return m_autoSDPath;}
}
