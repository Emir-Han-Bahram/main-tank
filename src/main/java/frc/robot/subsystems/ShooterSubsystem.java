// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import frc.robot.Constants.ShooterConstants;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.DutyCycleOut;
import com.ctre.phoenix6.hardware.TalonFX;

public class ShooterSubsystem extends SubsystemBase {
  private final SparkMax shooterMotor = new SparkMax(ShooterConstants.kShooterMotorPort,SparkLowLevel.MotorType.kBrushless);
  TalonFX talonFX = new TalonFX(22);

  /** Creates a new ShooterSubsystem. */
  public ShooterSubsystem() {}

  public void forwardShooter() {
    talonFX.setVoltage(-ShooterConstants.kShooterSpeed);
  }
  public void stopShooter() {
    talonFX.setVoltage(0);
  }

  public void reverseShooter() {
    talonFX.setVoltage(ShooterConstants.kShooterSpeed);
  }


  @Override
  public void periodic() {
    // This method will be called once per scheduler run
  }
}
