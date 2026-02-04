// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import edu.wpi.first.wpilibj.Joystick;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj.drive.DifferentialDrive;
import org.photonvision.PhotonCamera;
import org.photonvision.targeting.PhotonPipelineResult;
import frc.robot.subsystems.ShooterSubsystem;
import frc.robot.subsystems.IntakeSubsystem;

// REV Robotics 2025 Kütüphanesi
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.SparkBase.PersistMode;
import com.revrobotics.spark.SparkBase.ResetMode;
import com.revrobotics.spark.SparkLowLevel;


/**
 * The methods in this class are called automatically corresponding to each
 * mode, as described in
 * the TimedRobot documentation. If you change the name of this class or the
 * package after creating
 * this project, you must also update the Main.java file in the project.
 */
public class Robot extends TimedRobot {
  private Command m_autonomousCommand;

  public ShooterSubsystem shooterSubsystem = new ShooterSubsystem();
  public IntakeSubsystem intakeSubsystem = new IntakeSubsystem();

  // Motor Tanımlamaları
  private final SparkMax leftLeader = new SparkMax(11, SparkLowLevel.MotorType.kBrushless);
  private final SparkMax leftFollower = new SparkMax(12, SparkLowLevel.MotorType.kBrushless);
  private final SparkMax rightLeader = new SparkMax(13, SparkLowLevel.MotorType.kBrushless);
  private final SparkMax rightFollower = new SparkMax(14, SparkLowLevel.MotorType.kBrushless);

  private final DifferentialDrive m_drive = new DifferentialDrive(leftLeader, rightLeader);
  private final Joystick leftStick = new Joystick(0);
  private final Timer timer = new Timer();
  PhotonCamera camera = new PhotonCamera("CAM1");
  final double ROTATION_kP = 0.03;
  private final RobotContainer m_robotContainer;

  /**
   * This function is run when the robot is first started up and should be used
   * for any
   * initialization code.
   */
  public Robot() {
    // Instantiate our RobotContainer. This will perform all our button bindings,
    // and put our
    // autonomous chooser on the dashboard.
    m_robotContainer = new RobotContainer();
  }

  @Override
  public void robotPeriodic() {
    CommandScheduler.getInstance().run();
  }

  /** This function is called once each time the robot enters Disabled mode. */
  @Override
  public void disabledInit() {
  }

  @Override
  public void disabledPeriodic() {
  }

  /**
   * This autonomous runs the autonomous command selected by your
   * {@link RobotContainer} class.
   */
  @Override
  public void autonomousInit() {
    timer.reset();
    timer.start();

    // schedule the autonomous command (example)
  }

  /** This function is called periodically during autonomous. */
  @Override
  public void autonomousPeriodic() {
    if (timer.get() < 1.0) {
      // İki saniye boyunca ileri git
      m_drive.arcadeDrive(0.0, 0.5);
    } else {
      // Sonrasında dur
      m_drive.arcadeDrive(0.0, 0.0);
    }
  }

  @Override
  public void teleopInit() {
    /*
     * * 2025 Yapılandırma Sistemi (Config):
     * Ayarları tek seferde gönderip SparkMax hafızasına kaydetmek en sağlıklı
     * yöntemdir.
     */
    SparkMaxConfig leftConfig = new SparkMaxConfig();
    SparkMaxConfig rightConfig = new SparkMaxConfig();

    // Takipçi ayarları (Follower)
    leftConfig.follow(11);
    rightConfig.follow(13);

    // Sağ tarafı ters çevir (Genellikle tank drive'da bir taraf terstir)
    rightConfig.inverted(true);

    // Ayarları motorlara uygula
    leftFollower.configure(leftConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    rightFollower.configure(rightConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    // Liderler için temel ayarlar (isteğe bağlı)
    leftLeader.configure(new SparkMaxConfig(), ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    rightLeader.configure(new SparkMaxConfig().inverted(false), ResetMode.kResetSafeParameters,
        PersistMode.kPersistParameters);

    if (m_autonomousCommand != null) {
      m_autonomousCommand.cancel();
    }
  }

  /** This function is called periodically during operator control. */
  @Override
  public void teleopPeriodic() {
    // Tank Drive kontrolü: Sol çubuk sol motorları, sağ çubuk sağ motorları yönetir
    // WPILIB DifferentialDrive otomatik olarak motor güvenliğini yönetir
    m_drive.arcadeDrive(leftStick.getX(), leftStick.getY());
    // tank'ın sonu

    // shooter kodu
    if (leftStick.getRawButton(6)) {
      // 2. butona basılıysa shooter ileri döner
      shooterSubsystem.forwardShooter();
       // Doğru: shooterSubsystem nesnesinin içindeki metodu çağırır.
    } else if (leftStick.getRawButton(4)) {
      // 3. butona basılıysa shooter geri döner
      shooterSubsystem.reverseShooter();
      intakeSubsystem.reverseIntake();
    } else {
      // Hiçbir butona basılı değilse shooter durur
      shooterSubsystem.stopShooter();
    }

    //Intake Kodu
    if(leftStick.getRawButton(5)) {
      // 1. butona basılıysa intake ileri döner
      intakeSubsystem.forwardIntake();  
    } else if (leftStick.getRawButton(3)) {
      // 4. butona basılıysa intake geri döner
      intakeSubsystem.reverseIntake();
    } else {
      // Hiçbir butona basılı değilse intake durur
      intakeSubsystem.stopIntake();
    };

    double forwardSpeed = -leftStick.getY(); // İleri-Geri (Y ekseni)
    double rotationSpeed = leftStick.getX(); // Dönüş (X ekseni)

    // --- AUTO ALIGN (1. BUTON) ---
    if (leftStick.getRawButton(1)) {
      PhotonPipelineResult result = camera.getLatestResult();
      if (result.hasTargets()) {
        // AprilTag'in merkezden kaç derece saptığını al (Yaw)
        double yaw = result.getBestTarget().getYaw();
        // Sapma miktarını P kazancı ile çarpıp dönüş hızına aktar
        rotationSpeed = yaw * ROTATION_kP;
      } else {
        // Tag yoksa titrememesi için dönüşü sıfırla
        rotationSpeed = 0;
      }
    }

  }

  @Override
  public void testInit() {
    // Cancels all running commands at the start of test mode.
    CommandScheduler.getInstance().cancelAll();
  }

  /** This function is called periodically during test mode. */
  @Override
  public void testPeriodic() {
  }

  /** This function is called once when the robot is first started up. */
  @Override
  public void simulationInit() {
  }

  /** This function is called periodically whilst in simulation. */
  @Override
  public void simulationPeriodic() {
  }
}
