package se.ifmo.ru.core;

import se.ifmo.ru.command.Command;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;
import java.util.*;

public class Invoker {
    private final Map<String, Command> commandMap;
    private static final Deque<String> commandHistory = new ArrayDeque<>();
    private static final int HISTORY_LIMIT = 6;

    public Invoker(Map<String, Command> commandMap) {
        this.commandMap = commandMap;
    }

    public void execute(Request request, SocketAddress clientAddress) {
        String commandName = request.commandName();

        Command command = getCommand(commandName);

        commandHistory.addLast(commandName);
        if (commandHistory.size() > HISTORY_LIMIT) {
            commandHistory.removeFirst();
        }

        command.execute(request, clientAddress);
    }

    public static List<String> getCommandHistory() {
        return new ArrayList<>(commandHistory);
    }

    public static void record(String name) {
        if (name == null || name.equalsIgnoreCase("history")) return;
        commandHistory.addLast(name);
        if (commandHistory.size() > HISTORY_LIMIT) {
            commandHistory.removeFirst();
        }
    }

    private Command getCommand(String name) {
        Command command = commandMap.get(name.toLowerCase());
        if (command == null) {
            throw new IllegalArgumentException("Неизвестная команда '" + name + "'");
        }
        return command;
    }
}
