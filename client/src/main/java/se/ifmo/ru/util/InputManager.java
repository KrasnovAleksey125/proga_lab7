package se.ifmo.ru.util;

import java.io.IOException;
import java.nio.file.Path;

public interface InputManager {
    String readLine() throws IOException;

    boolean hasInput();

    void startScriptMode(Path path) throws IOException;

    void endScriptMode() throws IOException;

    boolean isScriptMode();

    void pushSource(Path path) throws IOException;

    void popSource() throws IOException;

    Path currentSource();

    void exitScriptMode() throws IOException;
}
