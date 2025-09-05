package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;

public class MaxByCoordinatesCommand implements Command {
    private final Receiver receiver;

    public MaxByCoordinatesCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.maxByCoordinates(request.payload(), clientAddress);
    }
    @Override
    public String getDescription() {
        return "вывести макисмальный по кординатам";
    }
}

