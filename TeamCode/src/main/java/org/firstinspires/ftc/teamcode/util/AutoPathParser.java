package org.firstinspires.ftc.teamcode.util;

import android.content.res.AssetManager;

import org.firstinspires.ftc.teamcode.Constants.DriveConstants;
import org.firstinspires.ftc.teamcode.FTCRobot;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

// Command format
// [COMMAND] [DIRECTION] [DISTANCE]
// [COMMAND]: MOVE, TURN, or RUN
// [DIRECTION]:
//      if MOVE, FORWARD or BACKWARD
//      if TURN, LEFT or RIGHT
//      if RUN, name of command
// [DISTANCE]:
//      if MOVE, meters to travel
//      if TURN, degrees to rotate
//      if RUN, max duration of command
//
// NOTES ON RUN:
//      RUN will continue to next action even if the duration hasn't been reached,
//      in the condition that the command ends early or isn't registered in the NamedCommands map
//
//      The name of a named command should be the name of the class exactly, so avoid name conflict
//      For example, expect the command in ShooterSpinUp.java to be named ShooterSpinUp
//      This is not automatically defined, so be careful when running super(name)!

class AutoPathParseFailureException extends Exception {}

public class AutoPathParser {
    private static AutoAction parseAction(String action, String direction, double distance) {
        if (action.equals("MOVE")) {
            if (direction.equals("FORWARD")) {
                return new AutoAction(distance, distance, null, 0);
            } else {
                return new AutoAction(-distance, -distance, null, 0);
            }
        } else if (action.equals("TURN")) {
            double angle = distance*Math.PI/180;
            double dLeft = angle * DriveConstants.kWheelDistance/2;
            double dRight = -angle * DriveConstants.kWheelDistance/2;
            if (direction.equals("LEFT")) {
                dLeft = -dLeft;
                dRight = -dRight;
            }
            return new AutoAction(dLeft, dRight, null, 0);
        } else {
            return new AutoAction(0, 0, direction, distance);
        }
    }

    public static ArrayList<AutoAction> parsePath(String autoname) {
        AssetManager assetManager = FTCRobot.getInstance().getHardwareMap().appContext.getAssets();
        try (InputStream stream = assetManager.open(autoname)) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            int nRead;
            byte[] bytedata = new byte[16384];
            while ((nRead = stream.read(bytedata, 0, bytedata.length)) != -1) {
                buffer.write(bytedata, 0, nRead);
            }
            String fullText = buffer.toString();
            String[] lines = fullText.split("\n");

            ArrayList<AutoAction> autoActions = new ArrayList<>();
            for (int i = 0; i < lines.length; i++) {
                int line = i + 1;
                String data = lines[i];
                if (data.charAt(0) == '#' || data.charAt(0) == '\n') continue;

                String[] split = data.split(" ");

                if (split.length != 3) {
                    System.out.println("[ERROR] Unexpected command format in line " + line);
                    System.out.println("See top of util/AutoPathParser for instructions");
                    throw new AutoPathParseFailureException();
                }

                if (!split[0].equals("MOVE") && !split[0].equals("TURN") && !split[0].equals("RUN")) {
                    System.out.println("[ERROR] Unexpected action [" + split[0] + "] in line " + line);
                    System.out.println("See top of util/AutoPathParser for instructions");
                    throw new AutoPathParseFailureException();
                }

                if (split[0].equals("MOVE")) {
                    if (!split[1].equals("FORWARD") && !split[1].equals("BACKWARD")) {
                        System.out.println("[ERROR] Unexpected direction [" + split[1] + "] in line " + line);
                        System.out.println("See top of util/AutoPathParser for instructions");
                        throw new AutoPathParseFailureException();
                    }
                } else if (split[0].equals("TURN")) {
                    if (!split[1].equals("LEFT") && !split[1].equals("RIGHT")) {
                        System.out.println("[ERROR] Unexpected direction [" + split[1] + "] in line " + line);
                        System.out.println("See top of util/AutoPathParser for instructions");
                        throw new AutoPathParseFailureException();
                    }
                }

                if (Double.parseDouble(split[2]) == 0) {
                    System.out.println("[ERROR] Distance of 0 in line " + line);
                    System.out.println("See top of util/AutoPathParser for instructions");
                    throw new AutoPathParseFailureException();
                }

                String action = split[0];
                String direction = split[1];
                double distance = Double.parseDouble(split[2]);
                AutoAction autoAction = parseAction(action, direction, distance);
                autoActions.add(autoAction);
            }
            return autoActions;
        } catch (Exception e) {
            System.out.println("CODE EXCEPTION!! WEE WOO WEE WOO!");
            System.out.println(e.getMessage());
        }
        return null;
    }
}