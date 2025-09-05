package se.ifmo.ru.core;

import se.ifmo.ru.command.Command;
import se.ifmo.ru.util.ConsoleIO;

import java.util.*;

public class Invoker {
    private final Map<String, Command> commandMap;
    private final ConsoleIO ioManager;
    private final LinkedList<String> commandHistory = new LinkedList<>();
    private Receiver receiver;

    public Invoker(Map<String, Command> commandMap, ConsoleIO ioManager) {
        this.commandMap = commandMap;
        this.ioManager = ioManager;
    }

    public void setReceiver(Receiver receiver) {
        this.receiver = receiver;
    }

    public boolean isAuthenticated() {
        return receiver != null && receiver.isAuthenticated();
    }

    public void execute(String commandLine) {
        try {
            String[] parts = parseCommand(commandLine);
            String commandName = parts[0];
            String[] args = Arrays.copyOfRange(parts, 1, parts.length);
            Command command = getCommand(commandName);

            if (!commandName.equals("help") && !commandName.equals("history")) {
                commandHistory.add(commandLine);
                if (commandHistory.size() > 15) commandHistory.removeFirst();
            }

            command.execute(args);
        } catch (IllegalArgumentException e) {
            ioManager.info("Введите 'help' для списка команд");
        } catch (Exception e) {
            ioManager.error("Ошибка выполнения команды: " + e.getMessage());
        }
    }

    private String[] parseCommand(String commandLine) {
        String trimmed = commandLine.trim();
        if (trimmed.isEmpty()) throw new IllegalArgumentException("Пустая команда");
        return trimmed.split("\\s+");
    }

    private Command getCommand(String name) {
        Command command = commandMap.get(name.toLowerCase());
        if (command == null) {
            throw new IllegalArgumentException("Неизвестная команда '" + name + "'");
        }
        return command;
    }

}
