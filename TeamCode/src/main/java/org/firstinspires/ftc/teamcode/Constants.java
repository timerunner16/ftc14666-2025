package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

public class Constants {
    @Config
    public static class RobotMapConstants {
        public static String kDriveMotorLeftName = "left_motor";
        public static String kDriveMotorRightName = "right_motor";
        public static String kIntakeMotorName = "intake_motor";
    }

    @Config
    public static class DriveConstants {
        // measurements in inches...
        // sorry, Europoors
        public static double kWheelWidth = 1.0 + 3.0/16.0;
        public static double kWheelCircumference = 4.0 * Math.PI;
        public static double kWheelGearRatio = 20.0;
        public static double kWheelDistance = 15.0 + 5.0/8.0 - kWheelWidth;
        public static double kMaxDrivePower = 0.8;
        public static double kTicksPerRevolution = 28.0;

        public static double kP = 1.1;
        public static double kI = 0.4;
        public static double kD = 0.3;
    }

    @Config
    public static class IntakeConstants {
        public static double kMaxSpinSpeed = 1.0;
    }

    @Config
    public static class ChannelConstants {
        public static double kMaxSpinSpeed = 1.0;
    }

    @Config
    public static class ShooterConstants {
        public static double kMaxSpinPower = 1.0;
        public static double kTicksPerRevolution = 28.0;
    }

    @Config
    public static class TurretConstants {
        public static double kMaxSpinSpeed = 1.0;
    }
}
