package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;

public class RemoveLowerKeyCommand implements Command {

    private final Receiver receiver;

    public RemoveLowerKeyCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.removeLowerKey(request, clientAddress);
    }

    @Override
    public String getDescription() {
        return "удалить элементы с ключами меньше заданного";
    }
}

