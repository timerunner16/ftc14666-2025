package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.MotorControlAlgorithm;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.FTCRobot;
import org.firstinspires.ftc.teamcode.SubsystemBase;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Constants.DriveConstants;


public class Drive extends SubsystemBase {
    private static Drive instance = null;
    
    private final DcMotorEx m_leftMotor;
    private final DcMotorEx m_rightMotor;
    
    private double m_leftPosition;
    private double m_rightPosition;

    private double m_leftDelta;
    private double m_rightDelta;
    
    private final TankOdometryCalculator m_odometry;
    
    private Drive() {
        super();
        HardwareMap hardwareMap = FTCRobot.getInstance().getHardwareMap();
        m_leftMotor = hardwareMap.get(DcMotorEx.class, "left_back_motor");
        m_rightMotor = hardwareMap.get(DcMotorEx.class, "right_back_motor");
        m_leftMotor.setTargetPositionTolerance(DriveConstants.kTargetPositionTolerance);
        m_rightMotor.setTargetPositionTolerance(DriveConstants.kTargetPositionTolerance);
        m_leftPosition = m_leftMotor.getCurrentPosition();
        m_rightPosition = m_rightMotor.getCurrentPosition();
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
        m_leftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        m_rightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        m_leftMotor.setPower(-left);
        m_rightMotor.setPower(right);
    }

    // Takes in inches
    // Brakes if close enough to target
    public void setTargetPositions(double left, double right) {
        int ticksLeft = (int)inchesToTicks(left);
        int ticksRight = (int)inchesToTicks(right);
        m_leftMotor.setTargetPosition(ticksLeft);
        m_rightMotor.setTargetPosition(ticksRight);
        if (leftAtTargetPosition()) m_leftMotor.setPower(0);
        else {
            m_leftMotor.setPower(DriveConstants.kMaxDrivePower);
            m_leftMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        }
        if (rightAtTargetPosition()) m_rightMotor.setPower(0);
        else {
            m_rightMotor.setPower(DriveConstants.kMaxDrivePower);
            m_rightMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        }

        FTCRobot.getInstance().getTelemetry().addData("LeftTicks", ticksLeft);
        FTCRobot.getInstance().getTelemetry().addData("RightTicks", ticksRight);
    }

    // Returns inches
    public double getLeftPosition() {return ticksToInches(m_leftPosition);}

    // Returns inches
    public double getRightPosition() {return ticksToInches(m_rightPosition);}

    public int getLeftTicks() {return (int)m_leftPosition;}
    public int getRightTicks() {return (int)m_rightPosition;}

    public boolean leftAtTargetPosition() {
        boolean isNear = Math.abs(m_leftMotor.getTargetPosition()-m_leftMotor.getCurrentPosition()) < m_leftMotor.getTargetPositionTolerance();
        boolean isSlow = Math.abs(m_leftMotor.getVelocity()*DriveConstants.kTicksPerRevolution) < 10;
        return isNear && isSlow;
    }

    public boolean rightAtTargetPosition() {
        boolean isNear = Math.abs(m_rightMotor.getTargetPosition()-m_rightMotor.getCurrentPosition()) < m_rightMotor.getTargetPositionTolerance();
        boolean isSlow = Math.abs(m_rightMotor.getVelocity()*DriveConstants.kTicksPerRevolution) < 10;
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
        try {
            PIDFCoefficients coefficientsLeft = new PIDFCoefficients();
            coefficientsLeft.p = DriveConstants.kPLeft;
            coefficientsLeft.i = DriveConstants.kILeft;
            coefficientsLeft.d = DriveConstants.kDLeft;
            coefficientsLeft.f = DriveConstants.kFLeft;
            coefficientsLeft.algorithm = MotorControlAlgorithm.PIDF;
            m_leftMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_TO_POSITION, coefficientsLeft);

            PIDFCoefficients coefficientsRight = new PIDFCoefficients();
            coefficientsRight.p = DriveConstants.kPRight;
            coefficientsRight.i = DriveConstants.kIRight;
            coefficientsRight.d = DriveConstants.kDRight;
            coefficientsRight.f = DriveConstants.kFRight;
            coefficientsRight.algorithm = MotorControlAlgorithm.PIDF;
            m_rightMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_TO_POSITION, coefficientsRight);
        } catch (Exception e) {
            e.printStackTrace();
        }
        double leftPosition = m_leftMotor.getCurrentPosition();
        double rightPosition = m_rightMotor.getCurrentPosition();
        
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

        FTCRobot.getInstance().getTelemetry().addData("ActualLeftPosition", m_leftMotor.getCurrentPosition());
        FTCRobot.getInstance().getTelemetry().addData("TargetLeftPosition", m_leftMotor.getTargetPosition());
        FTCRobot.getInstance().getTelemetry().addData("ActualRightPosition", m_rightMotor.getCurrentPosition());
        FTCRobot.getInstance().getTelemetry().addData("TargetRightPosition", m_rightMotor.getTargetPosition());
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
