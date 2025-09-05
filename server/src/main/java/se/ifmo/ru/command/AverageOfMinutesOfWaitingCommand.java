package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;

import java.net.SocketAddress;

public class AverageOfMinutesOfWaitingCommand implements Command {

    private final Receiver receiver;

    public AverageOfMinutesOfWaitingCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.averageOfMinutesOfWaiting(request.payload(), clientAddress);
    }

    @Override
    public String getDescription() {
        return "вывести среднее время ожидания";
    }
}

