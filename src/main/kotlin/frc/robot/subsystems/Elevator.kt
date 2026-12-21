package frc.robot.subsystems

import Engine.utils.Sugar.clamp
import Engine.utils.Units.Angular.RPM
import Engine.utils.Units.Angular.asDegrees
import Engine.utils.Units.Angular.asRPM
import Engine.utils.Units.Angular.asRotations
import Engine.utils.Units.Angular.degrees
import Engine.utils.Units.Angular.rotations
import Engine.utils.Units.Electrical.VoltageUnit
import Engine.utils.Units.Electrical.volts
import Engine.utils.Units.Linear.DistanceUnit
import Engine.utils.Units.Linear.asInches
import Engine.utils.Units.Linear.inches
import Engine.utils.Units.Linear.meters
import com.revrobotics.PersistMode
import com.revrobotics.ResetMode
import com.revrobotics.spark.SparkBase
import com.revrobotics.spark.SparkLowLevel
import com.revrobotics.spark.SparkMax
import com.revrobotics.spark.config.ClosedLoopConfig
import com.revrobotics.spark.config.EncoderConfig
import com.revrobotics.spark.config.FeedForwardConfig
import com.revrobotics.spark.config.MAXMotionConfig
import com.revrobotics.spark.config.SparkBaseConfig
import com.revrobotics.spark.config.SparkMaxConfig
import edu.wpi.first.wpilibj.DigitalInput
import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.SubsystemBase
import frc.robot.Constants

object Elevator : SubsystemBase() {

    // establish motors, sensors, etc
    val motor = SparkMax(Constants.elevatorMotorID, SparkLowLevel.MotorType.kBrushless)
    val controller = motor.closedLoopController
    val upperSwitch = DigitalInput(Constants.elevatorLowerSwitch)

    // establish values
    val rotationLimit = 0.0.rotations // how many rotations it takes to get to the bottom limit from the top todo units
    val elevatorHeight = 0.0.inches // the distance from the top limit (switch) to bottom limit (via rotationLiimt) // todo find
    var heightSetpoint = 0.0.inches // our target height to be at
    var zero = 0.0.rotations // the zero of the elevator once it goes up to hit the switch
    var adjustedPosition = 0.0.rotations
        get() = (motor.encoder.position.rotations.asRotations - zero.asRotations).rotations

    init {
        // configure motor
        val config = SparkMaxConfig()
            .smartCurrentLimit(Constants.elevatorCurrentLimit)
            .idleMode(SparkBaseConfig.IdleMode.kBrake)
            .inverted(true)

        // for PID, FF, encoder and motion profiling
        // todo https://docs.wpilib.org/en/stable/docs/software/advanced-controls/introduction/tuning-elevator.html
        // todo https://docs.revrobotics.com/revlib/spark/closed-loop/maxmotion-position-control
        val controlConfig = ClosedLoopConfig()
            .pid(0.0, 0.0, 0.0)
        val ffConfig = FeedForwardConfig()
            .kS(0.0)
            .kV(0.0)
            .kA(0.0)
            .kG(0.0)
        val motionConfig = MAXMotionConfig()
            .maxAcceleration(50.0) // rpm per second
            .cruiseVelocity(30.0.RPM.asRPM)
            .allowedProfileError(5.0.rotations.asRotations)

        // applying all configs
        controlConfig
            .apply(ffConfig)
            .apply(motionConfig)
        config
            .apply(controlConfig)
        motor.configure(
            config,
            ResetMode.kNoResetSafeParameters,
            PersistMode.kNoPersistParameters
        )
    }

    override fun periodic() {
        // holds the elevator at a position
        println(adjustedPosition.asRotations)
        controller.setSetpoint(heightSetpoint.asInches, SparkBase.ControlType.kMAXMotionPositionControl)
    }

    /**
     * Moves the elevator to an inputted height.
     * @param position the height, in inches, to move the elevator to.
     */
    fun setPositionCommand(height: DistanceUnit) : Command {
        return run {
            val heightPercent = height.asInches / elevatorHeight.asInches // figure out how far along the total height we are
            val targetRotations = heightPercent * rotationLimit.asRotations // multiply it by our rotation limit to figure out our target rotations
            heightSetpoint = targetRotations.inches
        }.until { controller.isAtSetpoint() }
    }

    /**
     * Finds the upper limit switch and zeros the elevator.
     */
    fun zeroElevatorCommand() : Command {
        return run {
            motor.setVoltage(6.0.volts.asVolts) // run the elevator all the way up
        }
            .until { upperSwitch.get() } // until we hit the limit switch
            .andThen({ // stop the elevator and set the zero
                motor.stopMotor()
                zero = motor.encoder.position.rotations
            })
    }

    /**
     * Run the elevator at an inputted voltage.
     * @param voltage the voltage to run the elevator motor at.
     */
    fun runVoltageCommand(voltage: VoltageUnit) : Command {
        return run {
            motor.setVoltage(voltage.asVolts)
        }
    }
}