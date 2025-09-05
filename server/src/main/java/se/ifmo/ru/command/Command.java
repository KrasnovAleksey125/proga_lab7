package se.ifmo.ru.command;

import se.ifmo.ru.dto.Request;
import java.net.SocketAddress;

public interface Command {
    void execute(Request request, SocketAddress clientAddress);

    String getDescription();
}

