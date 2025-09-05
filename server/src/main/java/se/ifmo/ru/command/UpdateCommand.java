package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;


public class UpdateCommand implements Command {

    private final Receiver receiver;

    public UpdateCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.update(request, clientAddress);
    }

    @Override
    public String getDescription() {
        return "обновить значение элемента по ключу";
    }
}

