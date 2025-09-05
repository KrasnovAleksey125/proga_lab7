package se.ifmo.ru.command;


import se.ifmo.ru.core.Receiver;

public class RemoveGreaterKeyCommand implements Command {
    private final Receiver receiver;

    public RemoveGreaterKeyCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.removeGreaterKey(args);
    }

    @Override
    public String getDescription() {
        return "удалить элементы с ключами больше заданного";
    }
}

