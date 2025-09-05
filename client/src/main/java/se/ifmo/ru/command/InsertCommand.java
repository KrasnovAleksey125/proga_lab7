package se.ifmo.ru.command;


import se.ifmo.ru.core.Receiver;

public class InsertCommand implements Command {
    private final Receiver receiver;

    public InsertCommand(Receiver receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(String[] args) {
        receiver.insert(args);
    }

    @Override
    public String getDescription() {
        return "insert <key> - добавить новый элемент с заданным ключом";
    }
}

