package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;

public class PrintFieldDescendingImpactSpeedCommand implements Command {
    private final Receiver receiver;

    public PrintFieldDescendingImpactSpeedCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.printFieldDescendingImpactSpeed(request.payload(), clientAddress);
    }

    @Override
    public String getDescription() {
        return "вывести скорость в порядке убывания";
    }
}

