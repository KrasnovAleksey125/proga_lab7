package se.ifmo.ru.util;


public interface OutputManager {
    void write(String text);

    void writeLine(String text);

    void error(String text);

    void success(String text);

    void info(String text);

    void setSilentMode(boolean silent);

    boolean isSilentMode();
}
