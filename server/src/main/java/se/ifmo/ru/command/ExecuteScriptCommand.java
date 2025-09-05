package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.dto.Request;
import java.net.SocketAddress;

public class ExecuteScriptCommand implements Command {
    private final Receiver receiver;

    public ExecuteScriptCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(Request request, SocketAddress clientAddress) {
        receiver.sendResponse(
                "execute_script выполняется на клиенте: укажите точное имя файла (например, 'Script') " +
                        "в текущей папке или ./data.",
                true, clientAddress
        );
    }

    @Override
    public String getDescription() {
        return "execute_script <name|path> — выполнить команды из файла (ищется в ./ и ./data, без автодобавления расширений)";
    }
}
