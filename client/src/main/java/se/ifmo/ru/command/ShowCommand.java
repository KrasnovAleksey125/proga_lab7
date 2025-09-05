package se.ifmo.ru.command;


import se.ifmo.ru.core.Receiver;

public class ShowCommand implements Command {
    private final Receiver receiver;

    public ShowCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.show(args);
    }

    @Override
    public String getDescription() {
        return "show - вывести все элементы коллекции с подробной информацией";
    }
}

