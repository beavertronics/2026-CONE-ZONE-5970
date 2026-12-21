package frc.robot

import Engine.utils.Sugar.within
import Engine.utils.Units.Electrical.volts
import Engine.utils.Units.Linear.inches
import Engine.utils.Units.Linear.meters
import kotlin.math.*
import edu.wpi.first.wpilibj.GenericHID
import edu.wpi.first.wpilibj.Timer
import edu.wpi.first.wpilibj2.command.Command
import edu.wpi.first.wpilibj2.command.SubsystemBase
import edu.wpi.first.wpilibj2.command.button.CommandJoystick
import edu.wpi.first.wpilibj2.command.button.CommandXboxController
import frc.robot.commands.drive.ChildModeDriveCommand
import frc.robot.commands.drive.TeleopDriveCommand
import frc.robot.subsystems.Arm
import frc.robot.subsystems.Drivetrain
import frc.robot.subsystems.Elevator
import frc.robot.subsystems.Intake

/*
Sets up the operator interface (controller inputs), as well as
setting up the commands for running the drivetrain and the subsystems
 */

/**
 * class for managing systems and inputs
 */
object TeleOp {
    // basic command for teleop drive
    val teleOpDrive: TeleopDriveCommand =
        TeleopDriveCommand(
            { OI.C1_LY },
            { OI.C1_LX },
            { OI.C1_RX },
            { OI.C1_RT.asBoolean },
            { OI.C1_LT.asBoolean }
        )

    init {
        // SWAP THIS WITH WHATEVER COMMAND YOU WANT TO BE DRIVING THE ROBOT!
        Drivetrain.defaultCommand = teleOpDrive
//        Arm.defaultCommand = Arm.runVoltage((12.0 * OI.C2_LY).volts)
        Intake.defaultCommand = Intake.runVoltage(0.0)
    }

    /**
     * configures things to run on specific inputs. You can put code that runs subsystems here.
     */
    fun configureBindings() {
        OI.C2_X.whileTrue(Elevator.runVoltage((6.0).volts))
        OI.C2_Y.whileTrue(Elevator.runVoltage((-6.0).volts))
        OI.C2_A.whileTrue(Intake.runVoltage(6.0))
        OI.C2_B.whileTrue(Intake.runVoltage((-6.0)))
        OI.C2_LB.whileTrue(Arm.runVoltage(6.0.volts))
        OI.C2_LT.whileTrue(Arm.runVoltage((-12.0).volts))
    }

    /**
     * Class for the operator interface
     * getting inputs from controllers and whatnot.
     */
    object OI : SubsystemBase() {
        val xboxController1 = CommandXboxController(0)
        val xboxController2 = CommandXboxController(1)
//        val leftJoystick = CommandJoystick(1)
//        val rightJoystick = CommandJoystick(2)

        /**
         * Allows you to tweak controller inputs (ie get rid of deadzone, make input more sensitive by squaring or cubing it, etc).
         */
        private fun Double.processInput(
            deadzone: Double = 0.1,
            squared: Boolean = false,
            cubed: Boolean = false,
            readjust: Boolean = true
        ): Double {
            var processed = this
            if (readjust) processed = ((this.absoluteValue - deadzone) / (1 - deadzone)) * this.sign
            return when {
                this.within(deadzone) -> 0.0
                squared -> processed.pow(2) * this.sign
                cubed -> processed.pow(3)
                else -> processed
            }
        }

        private fun Double.abs_GreaterThan(target: Double): Boolean {
            return this.absoluteValue > target
        }

        /**
         * Allows the inputted controller to rumble
         */
        class Rumble(
            val controller: CommandXboxController,
            val time: Double = 1.0,
            val rumblePower: Double = 1.0,
            val rumbleSide: GenericHID.RumbleType = GenericHID.RumbleType.kRightRumble
        ) : Command() {
            val timer = Timer()

            init {
                addRequirements(OI)
            }

            override fun initialize() {
                timer.restart(); controller.setRumble(rumbleSide, rumblePower)
            }

            override fun execute() {
                controller.setRumble(rumbleSide, rumblePower)
            }

            override fun end(interrupted: Boolean) {
                controller.setRumble(rumbleSide, 0.0)
            }

            override fun isFinished(): Boolean {
                return timer.hasElapsed(time)
            }
        }

        /**
         * Values for inputs go here
         */
        //===== DRIVETRAIN =====//
        val C1_LX get() = xboxController1.leftX.processInput()
        val C1_LY get() = xboxController1.leftY.processInput()
        val C1_RX get() = xboxController1.rightX.processInput()
        val C1_LB get() = xboxController1.leftBumper()
        val C1_RB get() = xboxController1.rightBumper()
        val C1_LT get() = xboxController1.leftTrigger()
        val C1_RT get() = xboxController1.rightTrigger()
        val C1_A get() = xboxController1.a()
        val C1_X get() = xboxController1.x()
//        val LJS_X get() = leftJoystick.x.processInput()
//        val LJS_Y get() = leftJoystick.y.processInput()
//        val RJS_X get() = rightJoystick.x.processInput()
//        val RJS_Y get() = rightJoystick.y.processInput()
        //===== SUBSYSTEMS =====//
        val C2_Y get() = xboxController2.y()
        val C2_X get() = xboxController2.x()
        val C2_A get() = xboxController2.a()
        val C2_B get() = xboxController2.b()
        val C2_LY get() = xboxController2.leftY.processInput()
        val C2_LT get() = xboxController2.leftTrigger()
        val C2_LB get() = xboxController2.leftBumper()
    }
}