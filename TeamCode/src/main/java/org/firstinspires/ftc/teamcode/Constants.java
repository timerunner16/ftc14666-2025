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
        public static double kWheelGearRatio = 20.0*(32.0/58.0);
        public static double kWheelDistance = 15.0 + 5.0/8.0 - kWheelWidth;
        public static double kMaxDrivePower = 0.2;
        public static double kTicksPerRevolution = 28.0;

        public static double kPLeft = 1.4;
        public static double kILeft = 0.0;
        public static double kDLeft = 0.3;
        public static double kFLeft = 0.0;
        public static double kPRight = 1.4;
        public static double kIRight = 0.0;
        public static double kDRight = 0.3;
        public static double kFRight = 0.0;

        public static int kTargetPositionTolerance = 20;
    }

    @Config
    public static class IntakeConstants {
        public static double kMaxSpinSpeed = 1.0;
    }

    @Config
    public static class ChannelConstants {
        public static double kMaxSpinSpeed = 1.0;
        public static double kBallDistanceThreshold = 4.0;
    }

    @Config
    public static class ShooterConstants {
        public static double kMaxSpinPower = 1.0;
        public static double kTicksPerRevolution = 28.0;
        public static double kP = 853.0;
        public static double kI = 1.36;
        public static double kD = 0.36;
        public static double kF = 0.0;

        public static double kTargetRPMThreshold = 75.0;
        public static double kTargetRMThresholdExpansion = 30.0;
    }

    @Config
    public static class TurretConstants {
        public static double kMaxSpinSpeed = 1.0;
    }
}
