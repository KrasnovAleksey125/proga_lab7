package se.ifmo.ru.core;

import se.ifmo.ru.command.*;

import java.util.HashMap;
import java.util.Map;

public class CommandRegistry {
    private final Map<String, Command> commands = new HashMap<>();

    public CommandRegistry(Receiver receiver) {
        commands.put("execute_script", new ExecuteScriptCommand(receiver));
        commands.put("help", new HelpCommand(receiver));
        commands.put("info", new InfoCommand(receiver));
        commands.put("show", new ShowCommand(receiver));
        commands.put("insert", new InsertCommand(receiver));
        commands.put("update", new UpdateCommand(receiver));
        commands.put("remove_key", new RemoveKeyCommand(receiver));
        commands.put("clear", new ClearCommand(receiver));
        commands.put("remove_greater_key", new RemoveGreaterKeyCommand(receiver));
        commands.put("remove_lower_key", new RemoveLowerKeyCommand(receiver));
        commands.put("average_of_minutes_of_waiting", new AverageOfMinutesOfWaitingCommand(receiver));
        commands.put("max_by_coordinates", new MaxByCoordinatesCommand(receiver));
        commands.put("print_field_descending_impact_speed", new PrintFieldDescendingImpactSpeedCommand(receiver));
        commands.put("history", new HistoryCommand(receiver));
    }

    public Map<String, Command> getCommands() {
        return commands;
    }
}

