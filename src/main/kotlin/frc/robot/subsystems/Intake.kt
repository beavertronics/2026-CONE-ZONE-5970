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

    // establish intake motor
    val motor = SparkMax(Constants.intakeMotorID, SparkLowLevel.MotorType.kBrushless)

    // configure intake motor
    init {
        val config = SparkMaxConfig()
            .smartCurrentLimit(Constants.intakeCurrentLimit)
            .idleMode(SparkBaseConfig.IdleMode.kBrake)
            .inverted(true) // todo confirm inversion

        motor.configure(
            config,
            ResetMode.kNoResetSafeParameters,
            PersistMode.kNoPersistParameters
        )
    }

    /**
     * A command to run the intake motor at an inputted voltage.
     * @param voltage the voltage to run the motor at.
     */
    fun runVoltageCommand(voltage: VoltageUnit) : Command {
        return run {
            motor.setVoltage(voltage.asVolts)
        }
    }
}