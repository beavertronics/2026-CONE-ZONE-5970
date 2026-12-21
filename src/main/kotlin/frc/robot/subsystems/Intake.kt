package frc.robot.subsystems

import Engine.utils.Units.Electrical.VoltageUnit
import com.revrobotics.PersistMode
import com.revrobotics.ResetMode
import com.revrobotics.spark.SparkLowLevel
import com.revrobotics.spark.SparkMax
import com.revrobotics.spark.config.SparkBaseConfig
import com.revrobotics.spark.config.SparkMaxConfig
import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.SubsystemBase
import frc.robot.Constants

object Intake : SubsystemBase() {
    val motor = SparkMax(Constants.intakeMotorID, SparkLowLevel.MotorType.kBrushless)

    init {
        val config = SparkMaxConfig()
            .smartCurrentLimit(Constants.intakeCurrentLimit)
            .idleMode(SparkBaseConfig.IdleMode.kBrake)
            .inverted(false) // todo

        motor.configure(
            config,
            ResetMode.kNoResetSafeParameters,
            PersistMode.kNoPersistParameters
        )
    }

    fun runVoltage(vol: Double) : Command {
        return run {
            motor.setVoltage(vol)
        }
    }
}