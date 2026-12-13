package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp(name = "Joystick Drive")
public class JoystickDrive extends LinearOpMode {

    DcMotor leftMotorFront;
    DcMotor leftMotorBack;
    DcMotor rightMotorFront;
    DcMotor rightMotorBack;
    DcMotor shooter;
    DcMotorEx intake1;   // DcMotorEx is needed for setVelocity()
    DcMotorEx intake2;

    // 7 PPR x 4 (quadrature) = 28 ticks per revolution for the 1:1 motor
    final double TICKS_PER_REV = 28;
    final double INTAKE1_RPM = 2000;
    final double INTAKE2_RPM = 2000;

    // Tuning knob for the feedforward. The real free speed is 6600,
    // but a lower number makes the controller push harder.
    final double MOTOR_FREE_RPM = 4500;

    double shooterPower = 0.5;      // starting shooter power
    boolean xWasPressed = false;    // for detecting a fresh X press

    @Override
    public void runOpMode() {
        // All other motors
        shooter = hardwareMap.get(DcMotor.class, "shooter");
        intake1 = hardwareMap.get(DcMotorEx.class, "intake1");
        intake2 = hardwareMap.get(DcMotorEx.class, "intake2");

        //  Drive motors
        leftMotorFront = hardwareMap.get(DcMotor.class, "LMF");
        leftMotorBack = hardwareMap.get(DcMotor.class, "LMB");
        rightMotorFront = hardwareMap.get(DcMotor.class, "RMF");
        rightMotorBack = hardwareMap.get(DcMotor.class, "RMB");

        // Reverse the right side so all wheels drive forward together
        rightMotorFront.setDirection(DcMotorSimple.Direction.REVERSE);
        rightMotorBack.setDirection(DcMotorSimple.Direction.REVERSE);

        // Intake directions are set once here. Reversing is done with a negative speed below.
        intake2.setDirection(DcMotorSimple.Direction.FORWARD);
        intake1.setDirection(DcMotorSimple.Direction.REVERSE);

        // Tell the intake motors to use their encoders to hold a target speed
        intake1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        intake2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Velocity tuning. A generic motor type has no feedforward, so we set it ourselves.
        double maxTicksPerSec = MOTOR_FREE_RPM * TICKS_PER_REV / 60.0;
        double f = 32767 / maxTicksPerSec;   // feedforward: does most of the work
        double p = 0.05 * f;                 // small correction for error
        double i = 0.01 * f;                 // very small, fixes slow drift
        double d = 0.1;
        intake1.setVelocityPIDFCoefficients(p, i, d, f);
        intake2.setVelocityPIDFCoefficients(p, i, d, f);

        // Braking behavior
        leftMotorFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftMotorBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightMotorFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightMotorBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        waitForStart();

        while (opModeIsActive()) {
            double forward = -gamepad1.left_stick_y;  // up = positive
            double strafe = gamepad1.left_stick_x;    // right = positive
            double turn = gamepad1.right_stick_x;     // right = turn clockwise

            // X raises shooter power by 0.01 per press, capped at 1.0
            if (gamepad1.x && !xWasPressed) {
                shooterPower = Math.min(1.0, shooterPower + 0.01);
                shooterPower = Math.round(shooterPower * 100) / 100.0;  // avoid 0.7999999 drift
            }
            xWasPressed = gamepad1.x;

            // Hold right bumper to shoot
            if (gamepad1.right_bumper) {
                shooter.setPower(shooterPower);
            } else {
                shooter.setPower(0);
            }

            double speed = 0.70;                      // normal speed
            if (gamepad1.dpad_down) {
                speed = 0.5;                          // slower while held
            }

            drive(forward * speed, strafe * speed, turn * speed);

            // Hold left bumper to run the intakes at their own RPMs.
            // Hold left trigger too to run both in reverse.
            if (gamepad1.left_bumper) {
                double direction = 1;
                if (gamepad1.left_trigger_pressed) {
                    direction = -1;
                }
                setIntakeRpm(INTAKE1_RPM * direction, INTAKE2_RPM * direction);
            } else {
                setIntakeRpm(0, 0);
            }

            // Voltage numbers for telemetry
            double batteryVolts = hardwareMap.voltageSensor.iterator().next().getVoltage();
            double intake1Volts = intake1.getPower() * batteryVolts;  // estimate, not measured
            double intake2Volts = intake2.getPower() * batteryVolts;

            telemetry.addData("Forward", forward);
            telemetry.addData("Strafe", strafe);
            telemetry.addData("Turn", turn);
            telemetry.addData("Speed multiplier", speed);
            telemetry.addData("Shooter power (X to raise)", shooterPower);
            telemetry.addData("Shooting", gamepad1.right_bumper);
            telemetry.addData("Intake1 RPM", intake1.getVelocity() * 60 / TICKS_PER_REV);
            telemetry.addData("Intake2 RPM", intake2.getVelocity() * 60 / TICKS_PER_REV);
            telemetry.addData("Intake1 power", intake1.getPower());
            telemetry.addData("Intake2 power", intake2.getPower());
            telemetry.addData("Intake1 current (A)", intake1.getCurrent(CurrentUnit.AMPS));
            telemetry.addData("Intake2 current (A)", intake2.getCurrent(CurrentUnit.AMPS));
            telemetry.addData("Intake1 applied (V)", intake1Volts);
            telemetry.addData("Intake2 applied (V)", intake2Volts);
            telemetry.addData("Battery (V)", batteryVolts);
            telemetry.update();
        }
    }

    // Converts each RPM to ticks per second and sends it to its own motor
    void setIntakeRpm(double rpm1, double rpm2) {
        intake1.setVelocity(rpm1 * TICKS_PER_REV / 60.0);
        intake2.setVelocity(rpm2 * TICKS_PER_REV / 60.0);
    }

    void drive(double forward, double strafe, double turn) {
        double leftFront = forward + strafe + turn;
        double leftBack = forward - strafe + turn;
        double rightFront = forward - strafe - turn;
        double rightBack = forward + strafe - turn;

        // Keep every value within -1 to 1 without changing the direction
        double max = Math.max(1.0, Math.max(Math.abs(leftFront),
                Math.max(Math.abs(leftBack),
                        Math.max(Math.abs(rightFront), Math.abs(rightBack)))));

        leftMotorFront.setPower(leftFront / max);
        leftMotorBack.setPower(leftBack / max);
        rightMotorFront.setPower(rightFront / max);
        rightMotorBack.setPower(rightBack / max);
    }
}