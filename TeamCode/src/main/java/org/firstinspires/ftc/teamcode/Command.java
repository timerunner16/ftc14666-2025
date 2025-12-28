package org.firstinspires.ftc.teamcode;

import java.util.ArrayList;


public class Command {
    public ArrayList<SubsystemBase> requirements;

    public Command(String name) {
        requirements = new ArrayList<>();
        CommandScheduler.getInstance().registerNamedCommand(this, name);
    }

    public void initialize() {}
    public void execute() {}
    public void end(boolean interrupted) {}
    public boolean isFinished() {return false;}
    
    public void schedule() {
        CommandScheduler scheduler = CommandScheduler.getInstance();
        if (!scheduler.isCommandScheduled(this)) {
            scheduler.addScheduledCommand(this);
        }
    }
    
    public void cancel() {
        CommandScheduler scheduler = CommandScheduler.getInstance();
        if (scheduler.isCommandScheduled(this)) {
            scheduler.removeScheduledCommand(this, true);
        }
    }
    
    public void addRequirements(SubsystemBase... subsystems) {
        if (requirements == null) requirements = new ArrayList<>();
        for (SubsystemBase subsystem : subsystems)
            requirements.add(0, subsystem);
    }
}
