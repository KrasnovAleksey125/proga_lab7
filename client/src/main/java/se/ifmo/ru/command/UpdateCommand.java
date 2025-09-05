package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;


public class UpdateCommand implements Command {
    private final Receiver receiver;

    public UpdateCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.update(args);
    }

    @Override
    public String getDescription() {
        return "обновить значение элемента по ключу";
    }
}

