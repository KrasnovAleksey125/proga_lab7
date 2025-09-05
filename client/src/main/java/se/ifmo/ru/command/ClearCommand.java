package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;

public class ClearCommand implements Command {
    private final Receiver receiver;

    public ClearCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.clear(args);
    }

    @Override
    public String getDescription() {
        return "очистить коллекцию";
    }
}

