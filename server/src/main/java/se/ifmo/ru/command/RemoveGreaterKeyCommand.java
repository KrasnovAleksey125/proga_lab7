package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;

public class RemoveGreaterKeyCommand implements Command {
    private final Receiver receiver;

    public RemoveGreaterKeyCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.removeGreaterKey(request, clientAddress);
    }

    @Override
    public String getDescription() {
        return "удалить элементы с ключами больше заданного";
    }
}

