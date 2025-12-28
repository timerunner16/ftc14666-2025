package org.firstinspires.ftc.teamcode.util;

public class AutoAction {
    public double distanceLeft;
    public double distanceRight;

    public String commandToRun;
    public double commandDuration;

    public AutoAction(double dl, double dr, String ctr, double cd) {
        distanceLeft = dl;
        distanceRight = dr;
        commandToRun = ctr;
        commandDuration = cd;
    }
}