package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;

public class RemoveKeyCommand implements Command {
    private final Receiver receiver;

    public RemoveKeyCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.remove(args);
    }

    @Override
    public String getDescription() {
        return "удалить элемент по ключу";
    }
}

