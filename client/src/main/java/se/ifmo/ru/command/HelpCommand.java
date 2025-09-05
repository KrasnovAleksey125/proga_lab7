package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;

public class HelpCommand implements Command {
    private final Receiver receiver;

    public HelpCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.help(args);
    }

    @Override
    public String getDescription() {
        return "вывести справку по доступным командам";
    }
}

