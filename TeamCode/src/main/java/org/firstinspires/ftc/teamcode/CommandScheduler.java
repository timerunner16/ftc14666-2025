package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.util.Trigger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class CommandScheduler {
    private static CommandScheduler instance = null;

    private final Map<String, Command> namedCommands;
    private final ArrayList<Command> scheduledCommands;
    private final ArrayList<SubsystemBase> registeredSubsystems;
    private final ArrayList<Trigger> registeredTriggers;

    private CommandScheduler() {
        namedCommands = new HashMap<>();
        scheduledCommands = new ArrayList<>();
        registeredSubsystems = new ArrayList<>();
        registeredTriggers = new ArrayList<>();
    }

    public static CommandScheduler getInstance() {
        if (instance == null) instance = new CommandScheduler();
        return instance;
    }

    public static void cleanup() {
        if (instance == null) return;
        for (int i = 0; i < instance.registeredSubsystems.size(); i++) {
            instance.registeredSubsystems.get(i).cleanup();
        }
        instance.registeredSubsystems.clear();
        instance.scheduledCommands.clear();
        instance.namedCommands.clear();
    }

    public void process() {
        for (SubsystemBase subsystem : registeredSubsystems) {
            subsystem.periodic();
            Command command = subsystem.getDefaultCommand();
            if (command != null && !isBlockedByRequirements(command)) {
                scheduledCommands.add(0, command);
                command.initialize();
            }
        }
        for (Trigger trigger : registeredTriggers)
            trigger.process();

        int i = 0;
        while (i < scheduledCommands.size()) {
            Command scheduledCommand = scheduledCommands.get(i);
            scheduledCommand.execute();
            if (scheduledCommand.isFinished()) {
                removeScheduledCommand(scheduledCommand, false);
            } else i++;
        }
    }

    public boolean isCommandScheduled(Command command) {
        return scheduledCommands.contains(command);
    }

    public void addScheduledCommand(Command command) {
        if (isCommandScheduled(command)) return;
        removeWithMatchedRequirements(command);
        scheduledCommands.add(0, command);
        command.initialize();
    }

    private boolean isBlockedByRequirements(Command command) {
        for (int i = 0; i < scheduledCommands.size(); i++) {
            Command scheduledCommand = scheduledCommands.get(i);

            for (SubsystemBase requiredSubsystem : command.requirements) {
                if (scheduledCommand.requirements.contains(requiredSubsystem))
                    return true;
            }
        }
        return false;
    }

    private void removeWithMatchedRequirements(Command command) {
        int i = 0;
        while (i < scheduledCommands.size()) {
            Command scheduledCommand = scheduledCommands.get(i);
            boolean blocked = false;

            for (SubsystemBase requiredSubsystem : command.requirements) {
                if (scheduledCommand.requirements.contains(requiredSubsystem)) {
                    blocked = true;
                    break;
                }
            }

            if (blocked) {
                removeScheduledCommand(scheduledCommand, true);
            } else i++;
        }
    }

    public void removeScheduledCommand(Command command, boolean interrupted) {
        if (isCommandScheduled(command)) {
            command.end(interrupted);
            scheduledCommands.remove(command);
        }
    }

    public void registerSubsystem(SubsystemBase subsystem) {
        registeredSubsystems.add(0, subsystem);
    }

    public void registerTrigger(Trigger trigger) {
        registeredTriggers.add(0, trigger);
    }

    public void registerNamedCommand(Command command, String name) {
        if (namedCommands.containsKey(name)) return;

        namedCommands.put(name, command);
    }

    public Command getNamedCommand(String name) {
        return namedCommands.getOrDefault(name, null);
    }
}
