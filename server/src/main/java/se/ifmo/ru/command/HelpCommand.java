package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;

public class HelpCommand implements Command {

    private final Receiver receiver;

    public HelpCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.help(request.payload(), clientAddress);
    }

    @Override
    public String getDescription() {
        return "вывести справку по доступным командам";
    }
}

