package se.ifmo.ru.command;


import se.ifmo.ru.core.Receiver;

public class ExitCommand implements Command {
    private final Receiver receiver;

    public ExitCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.exit(args);
    }

    @Override
    public String getDescription() {
        return "завершить программу (без сохранения)";
    }
}

