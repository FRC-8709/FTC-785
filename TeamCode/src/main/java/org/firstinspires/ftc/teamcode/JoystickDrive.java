package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Joystick Drive")
public class JoystickDrive extends LinearOpMode {

    DcMotor leftMotorFront;
    DcMotor leftMotorBack;
    DcMotor rightMotorFront;
    DcMotor rightMotorBack;

    @Override
    public void runOpMode() {
        // Names must match your Robot Configuration exactly
        leftMotorFront = hardwareMap.get(DcMotor.class, "LMF");
        leftMotorBack = hardwareMap.get(DcMotor.class, "LMB");
        rightMotorFront = hardwareMap.get(DcMotor.class, "RMF");
        rightMotorBack = hardwareMap.get(DcMotor.class, "RMB");

        // Reverse the right side so all wheels drive forward together
        rightMotorFront.setDirection(DcMotorSimple.Direction.REVERSE);
        rightMotorBack.setDirection(DcMotorSimple.Direction.REVERSE);

        leftMotorFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftMotorBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightMotorFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightMotorBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        waitForStart();

        while (opModeIsActive()) {
            double forward = -gamepad1.left_stick_y;  // up = positive
            double strafe = gamepad1.left_stick_x;    // right = positive

            double speed = 1.0;                       // normal speed
            if (gamepad1.dpad_down) {
                speed = 0.5;                          // half speed while held
            }

            if (gamepad1.left_bumper) {
                // Test mode: hold left bumper, then X/Y/A/B to spin one motor
                testMotors();
            } else {
                drive(forward * speed, strafe * speed);
            }

            telemetry.addData("Forward", forward);
            telemetry.addData("Strafe", strafe);
            telemetry.addData("Speed multiplier", speed);
            telemetry.addData("Test mode (hold LB)", gamepad1.left_bumper);
            telemetry.addData("Test buttons", "X=LF  Y=RF  A=LB  B=RB");
            telemetry.update();
        }
    }

    void drive(double forward, double strafe) {
        double leftFront = forward + strafe;
        double leftBack = forward - strafe;
        double rightFront = forward - strafe;
        double rightBack = forward + strafe;

        // Keep every value within -1 to 1 without changing the direction
        double max = Math.max(1.0, Math.max(Math.abs(leftFront),
                Math.max(Math.abs(leftBack),
                        Math.max(Math.abs(rightFront), Math.abs(rightBack)))));

        leftMotorFront.setPower(leftFront / max);
        leftMotorBack.setPower(leftBack / max);
        rightMotorFront.setPower(rightFront / max);
        rightMotorBack.setPower(rightBack / max);
    }

    void testMotor(DcMotor motor, boolean button) {
        if (button) {
            motor.setPower(0.5);
        } else {
            motor.setPower(0);
        }
    }

    void testMotors() {
        testMotor(leftMotorFront, gamepad1.x);
        testMotor(rightMotorFront, gamepad1.y);
        testMotor(leftMotorBack, gamepad1.a);
        testMotor(rightMotorBack, gamepad1.b);
    }
}