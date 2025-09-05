package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;

public class InsertCommand implements Command {

    private final Receiver receiver;

    public InsertCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.add(request, clientAddress);
    }

    @Override
    public String getDescription() {
        return "insert <key> - добавить новый элемент с заданным ключом";
    }
}

