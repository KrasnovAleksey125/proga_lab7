package se.ifmo.ru.command;

import se.ifmo.ru.core.Receiver;

public class AverageOfMinutesOfWaitingCommand implements Command {
    private final Receiver receiver;

    public AverageOfMinutesOfWaitingCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.averageOfMinutesOfWaiting(args);

    }

    @Override
    public String getDescription() {
        return "вывести средние минуты ожидания";
    }
}

