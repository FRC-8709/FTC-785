package org.firstinspires.ftc.teamcode;
package org.firstinspires.ftc.teamcode.Utils;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

public class Motors {
    DcMotor motor;
}

@Disabled
@TeleOp(name="Motor Shall Turn", group ="Quinn Can't Code")
public class main extends LinearOpMode {

    @Override
    public void runOpMode() {
        // Wait for the DS start button to be pressed
        waitForStart();

        while (opModeIsActive()) {
            // Update the telemetry


            // Wait 2 seconds before doing another check
            sleep(2000);
        }
    }
}
