package org.firstinspires.ftc.teamcode;


public class Constants {
    public static class RobotMapConstants {
        public static final String kDriveMotorLeftName = "left_motor";
        public static final String kDriveMotorRightName = "right_motor";
        public static final String kIntakeMotorName = "intake_motor";
    }
    
    public static class DriveConstants {
        // measurements in inches...
        // sorry, Europoors
        public static final double kWheelWidth = 1.0 + 3.0/16.0;
        public static final double kWheelCircumference = 4.0 * Math.PI;
        public static final double kWheelGearRatio = 20.0;
        public static final double kWheelDistance = 15.0 + 5.0/8.0 - kWheelWidth;
        public static final double kMaxDriveSpeed = 1.0;
        public static final double kTicksPerRevolution = 28.0;
    }
    
    public static class IntakeConstants {
        public static final double kMaxSpinSpeed = 1.0;
    }
    
    public static class ChannelConstants {
        public static final double kMaxSpinSpeed = 1.0;
    }
    
    public static class ShooterConstants {
        public static final double kMaxSpinPower = 1.0;
        public static final double kTicksPerRevolution = 28.0;
    }
    
    public static class TurretConstants {
        public static final double kMaxSpinSpeed = 1.0;
    }
}
