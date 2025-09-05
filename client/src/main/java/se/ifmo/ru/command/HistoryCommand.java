package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;

public class HistoryCommand implements Command {
    private final Receiver receiver;

    public HistoryCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.history(args);
    }

    @Override
    public String getDescription() {
        return "вывести историю команд 6 штук";
    }
}

