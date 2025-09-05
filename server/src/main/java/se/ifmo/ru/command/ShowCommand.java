package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;

public class ShowCommand implements Command {
    private final Receiver receiver;

    public ShowCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.show(request.payload(), clientAddress);
    }

    @Override
    public String getDescription() {
        return "show - вывести все элементы коллекции с подробной информацией";
    }
}

