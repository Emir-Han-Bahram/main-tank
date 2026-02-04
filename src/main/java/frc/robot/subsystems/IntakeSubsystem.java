// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import frc.robot.Constants.IntakeConstants;
import frc.robot.subsystems.ShooterSubsystem;

public class IntakeSubsystem extends SubsystemBase {
  private final SparkMax intakeMotor = new SparkMax(IntakeConstants.kIntakeMotorPort, SparkLowLevel.MotorType.kBrushless);
  /** Creates a new IntakeSubsystem. */
  public IntakeSubsystem() {}

  public void forwardIntake() {
    intakeMotor.setVoltage(IntakeConstants.kIntakeSpeed);
  }
  public void stopIntake() {
    intakeMotor.setVoltage(0);
  }
  public void reverseIntake() {
    intakeMotor.setVoltage(-IntakeConstants.kIntakeSpeed);
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
  }
}
