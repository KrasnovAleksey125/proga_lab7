package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;

public class LoginCommand implements Command {
    private final Receiver receiver;

    public LoginCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.login(args);
    }

    @Override
    public String getDescription() {
        return "login [username] [password] - войти в систему";
    }
}
