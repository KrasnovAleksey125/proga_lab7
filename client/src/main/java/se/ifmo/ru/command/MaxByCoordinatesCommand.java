package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;

public class MaxByCoordinatesCommand implements Command {
    private final Receiver receiver;

    public MaxByCoordinatesCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.maxByCoordinates(args);
    }

    @Override
    public String getDescription() {
        return "вывести макисмальный по кординатам";
    }
}

