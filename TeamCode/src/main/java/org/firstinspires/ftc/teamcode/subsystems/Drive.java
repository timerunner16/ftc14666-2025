package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.SubsystemBase;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Constants.DriveConstants;


public class Drive extends SubsystemBase {
    private static Drive instance = null;
    
    private final DcMotorEx m_leftBackMotor;
    private final DcMotorEx m_rightBackMotor;
    
    private double m_leftPosition;
    private double m_rightPosition;

    private double m_leftDelta;
    private double m_rightDelta;
    
    private final TankOdometryCalculator m_odometry;
    
    private Drive() {
        super();
        HardwareMap hardwareMap = FTCRobot.getInstance().getHardwareMap();
        m_leftBackMotor = hardwareMap.get(DcMotorEx.class, "left_back_motor");
        m_rightBackMotor = hardwareMap.get(DcMotorEx.class, "right_back_motor");
        m_leftPosition = m_leftBackMotor.getCurrentPosition();
        m_rightPosition = m_rightBackMotor.getCurrentPosition();
        m_odometry = new TankOdometryCalculator();
    }
    
    public static Drive getInstance() {
        if (instance == null) instance = new Drive();
        return instance;
    }

    @Override
    public void cleanup() {
        instance = null;
    }

    public void setPowers(double left, double right) {
        m_leftBackMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        m_rightBackMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        m_leftBackMotor.setPower(-left);
        m_rightBackMotor.setPower(right);
    }

    // Takes in inches
    public void setTargetPositions(double left, double right) {
        int ticksLeft = (int)inchesToTicks(left);
        int ticksRight = (int)inchesToTicks(right);
        m_leftBackMotor.setTargetPosition(ticksLeft);
        m_rightBackMotor.setTargetPosition(ticksRight);
        m_leftBackMotor.setPower(0.2);
        m_rightBackMotor.setPower(0.2);
        FTCRobot.getInstance().getTelemetry().addData("LeftTicks", ticksLeft);
        FTCRobot.getInstance().getTelemetry().addData("RightTicks", ticksRight);
        m_leftBackMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        m_rightBackMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
    }

    // Returns inches
    public double getLeftPosition() {
        return ticksToInches(m_leftPosition);
    }

    // Returns inches
    public double getRightPosition() {
        return ticksToInches(m_rightPosition);
    }

    public boolean leftAtTargetPosition() {
        boolean isNear = Math.abs(m_leftBackMotor.getTargetPosition()-m_leftBackMotor.getCurrentPosition()) < m_leftBackMotor.getTargetPositionTolerance();
        boolean isSlow = Math.abs(m_leftBackMotor.getVelocity()*DriveConstants.kTicksPerRevolution) < 50;
        return isNear && isSlow;
    }

    public boolean rightAtTargetPosition() {
        boolean isNear = Math.abs(m_rightBackMotor.getTargetPosition()-m_rightBackMotor.getCurrentPosition()) < m_rightBackMotor.getTargetPositionTolerance();
        boolean isSlow = Math.abs(m_rightBackMotor.getVelocity()*DriveConstants.kTicksPerRevolution) < 50;
        return isNear && isSlow;
    }

    public double ticksToInches(double ticks) {
        return ((ticks/DriveConstants.kTicksPerRevolution)/DriveConstants.kWheelGearRatio)*DriveConstants.kWheelCircumference;
    }

    public double inchesToTicks(double inches) {
        return ((inches/DriveConstants.kWheelCircumference)*DriveConstants.kWheelGearRatio)*DriveConstants.kTicksPerRevolution;
    }

    @Override
    public void periodic() {
        double leftPosition = m_leftBackMotor.getCurrentPosition();
        double rightPosition = m_rightBackMotor.getCurrentPosition();
        
        double dLeft = leftPosition-m_leftPosition;
        double dRight = rightPosition-m_rightPosition;
        dLeft = ticksToInches(dLeft);
        dRight = ticksToInches(dRight);
        dLeft = -dLeft;
        m_odometry.process(dLeft, dRight);
        m_leftDelta = dLeft;
        m_rightDelta = dRight;
        
        m_leftPosition = leftPosition;
        m_rightPosition = rightPosition;
        FTCRobot.getInstance().getTelemetry().addData("dLeft", dLeft);
        FTCRobot.getInstance().getTelemetry().addData("dRight", dRight);
        FTCRobot.getInstance().getTelemetry().addData("OdometryPose", m_odometry.getPose().toString());
    }

    public double getLeftDelta() {
        return m_leftDelta;
    }

    public double getRightDelta() {
        return m_rightDelta;
    }
}

class TankOdometryCalculator {
    private Pose2D robotPose;
    
    public TankOdometryCalculator() {
        robotPose = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.RADIANS, 0);
    }
    
    public void process(double dLeft, double dRight) {
        double xInitial = robotPose.getX(DistanceUnit.INCH);
        double yInitial = robotPose.getY(DistanceUnit.INCH);
        double thetaInitial = robotPose.getHeading(AngleUnit.RADIANS);
        
        double phi = (dLeft-dRight)/DriveConstants.kWheelDistance;
        double xPrime;
        double yPrime;
        double thetaPrime;
        if (phi != 0) {
            double rLeft = dLeft/phi;
            double rRight= -phi*DriveConstants.kWheelDistance + dLeft;
            double rCenter = (rLeft+rRight)/2.0;
            
            double pX = xInitial - rCenter * Math.cos(thetaInitial);
            double pY = yInitial - rCenter * Math.sin(thetaInitial);
            
            xPrime = pX + rCenter*Math.cos(phi+thetaInitial);
            yPrime = pY + rCenter*Math.sin(phi+thetaInitial);
            thetaPrime = thetaInitial+phi;
        } else {
            xPrime = xInitial + Math.cos(thetaInitial) * dLeft;
            yPrime = yInitial + Math.sin(thetaInitial) * dRight;
            thetaPrime = thetaInitial;
        }
        
        robotPose = new Pose2D(DistanceUnit.INCH, xPrime, yPrime, AngleUnit.RADIANS, thetaPrime);
    }
    
    public Pose2D getPose() {
        return robotPose;
    }
}
