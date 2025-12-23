package org.firstinspires.ftc.teamcode.util;

import android.content.res.AssetManager;

import org.firstinspires.ftc.teamcode.Constants.DriveConstants;
import org.firstinspires.ftc.teamcode.FTCRobot;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Scanner;

// Command format
// [COMMAND] [DIRECTION] [DISTANCE]
// [COMMAND]: MOVE, or TURN
// [DIRECTION]:
//      if MOVE, FORWARD or BACKWARD
//      if TURN, LEFT or RIGHT
// [DISTANCE]:
//      if MOVE, meters to travel
//      if TURN, degrees to rotate

public class AutoPathParser {
    private static AutoAction parseMovement(String command, String direction, double distance) {
        if (command.equals("MOVE")) {
            if (direction.equals("FORWARD")) {
                return new AutoAction(distance, distance);
            } else {
                return new AutoAction(-distance, -distance);
            }
        } else {
            double angle = distance*Math.PI/180;
            double dLeft = angle * DriveConstants.kWheelDistance/2;
            double dRight = -angle * DriveConstants.kWheelDistance/2;
            if (direction.equals("LEFT")) {
                dLeft = -dLeft;
                dRight = -dRight;
            }
            return new AutoAction(dLeft, dRight);
        }
    }

    public static ArrayList<AutoAction> parsePath(String autoname) {
        AssetManager assetManager = FTCRobot.getInstance().getHardwareMap().appContext.getAssets();
        try (InputStream stream = assetManager.open(autoname)) {
            Scanner textScanner = new Scanner(stream).useDelimiter("\\A");
            String fullText = textScanner.hasNext() ? textScanner.next() : "";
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
                    return null;
                }

                if (!split[0].equals("MOVE") && !split[0].equals("TURN")) {
                    System.out.println("[ERROR] Unexpected command type in line " + line);
                    System.out.println("See top of util/AutoPathParser for instructions");
                    return null;
                }

                if (split[0].equals("MOVE")) {
                    if (!split[1].equals("FORWARD") && !split[1].equals("BACKWARD")) {
                        System.out.println("[ERROR] Unexpected direction in line " + line);
                        System.out.println("See top of util/AutoPathParser for instructions");
                        return null;
                    }
                } else {
                    if (!split[1].equals("LEFT") && !split[1].equals("RIGHT")) {
                        System.out.println("[ERROR] Unexpected direction in line " + line);
                        System.out.println("See top of util/AutoPathParser for instructions");
                        return null;
                    }
                }

                if (Double.parseDouble(split[2]) == 0) {
                    System.out.println("[ERROR] Distance of 0 in line " + line);
                    System.out.println("See top of util/AutoPathParser for instructions");
                    return null;
                }

                String command = split[0];
                String direction = split[1];
                double distance = Double.parseDouble(split[2]);
                AutoAction autoAction = parseMovement(command, direction, distance);
                autoActions.add(autoAction);
            }
            return autoActions;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}