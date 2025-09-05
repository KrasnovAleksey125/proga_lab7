package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;

public class HistoryCommand implements Command {
    private final Receiver receiver;

    public HistoryCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.history(request.payload(), clientAddress);
    }

    @Override
    public String getDescription() {
        return "вывести историю команд 6 штук ";
    }
}

