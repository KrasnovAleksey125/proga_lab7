package se.ifmo.ru.command;


public interface Command {
    void execute(String[] args);

    String getDescription();
}

