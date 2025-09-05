package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;

public class RemoveLowerKeyCommand implements Command {
    private final Receiver receiver;

    public RemoveLowerKeyCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.removeLowerKey(args);
    }

    @Override
    public String getDescription() {
        return "удалить элементы с ключами меньше заданного";
    }
}

