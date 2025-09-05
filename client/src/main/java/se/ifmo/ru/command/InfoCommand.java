package se.ifmo.ru.command;


import se.ifmo.ru.core.Receiver;

public class InfoCommand implements Command {
    private final Receiver receiver;

    public InfoCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.info(args);
    }

    @Override
    public String getDescription() {
        return "вывести информацию о коллекции";
    }
}

