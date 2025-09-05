package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;

public class RegisterCommand implements Command {
    private final Receiver receiver;

    public RegisterCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.register(args);
    }

    @Override
    public String getDescription() {
        return "register [username] [password] - зарегистрировать нового пользователя";
    }
}
