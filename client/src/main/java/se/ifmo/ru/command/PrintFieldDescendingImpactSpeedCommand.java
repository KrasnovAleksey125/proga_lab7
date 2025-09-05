package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;

public class PrintFieldDescendingImpactSpeedCommand implements Command {
    private final Receiver receiver;

    public PrintFieldDescendingImpactSpeedCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.printFieldDescendingImpactSpeed(args);
    }

    @Override
    public String getDescription() {
        return "вывести скорость в порядке убывания";
    }
}