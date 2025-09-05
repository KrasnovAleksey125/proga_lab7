package se.ifmo.ru.util;


import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Stack;

public class StackInputManager implements InputManager {

    private ConsoleIO consoleIO;

    private static class ReaderWrapper {
        final BufferedReader reader;
        final boolean isSystem;

        ReaderWrapper(BufferedReader reader, boolean isSystem) {
            this.reader = reader;
            this.isSystem = isSystem;
        }
    }

    private final Stack<ReaderWrapper> inputStack = new Stack<>();
    private final ReaderWrapper systemReader = new ReaderWrapper(
            new BufferedReader(new java.io.InputStreamReader(System.in)), true);
    private boolean scriptMode = false;

    public StackInputManager() {
        inputStack.push(systemReader);
    }

    public void setConsoleIO(ConsoleIO consoleIO) {
        this.consoleIO = consoleIO;
    }

    @Override
    public String readLine() throws IOException {
        while (!inputStack.isEmpty()) {
            BufferedReader reader = inputStack.peek().reader;
            String line = reader.readLine();
            if (line != null) {
                String trimmed = line.trim();
                if (scriptMode && !trimmed.isEmpty()) {
                    consoleIO.writeLine(trimmed);
                }
                if (!trimmed.isEmpty()) {
                    return trimmed;
                } else {
                    continue; // рекурсивный вызов заменён на continue
                }
            } else {
                popSource();
            }
        }
        return null;
    }

    @Override
    public boolean hasInput() {
        // Не можем надежно проверить без блокировки, всегда возвращаем true
        return true;
    }

    @Override
    public boolean isScriptMode() {
        return scriptMode;
    }

    @Override
    public void pushSource(Path path) throws IOException {
        BufferedReader reader = Files.newBufferedReader(path);
        inputStack.push(new ReaderWrapper(reader, false));
        scriptMode = true;
    }

    @Override
    public void popSource() throws IOException {
        if (inputStack.size() > 1) {
            ReaderWrapper removed = inputStack.pop();
            if (!removed.isSystem) {
                removed.reader.close();
            }
            scriptMode = inputStack.size() > 1;
        }
    }

    @Override
    public void exitScriptMode() throws IOException {
        while (inputStack.size() > 1) {
            popSource();
        }
        scriptMode = false;
    }

    @Override
    public Path currentSource() {
        throw new UnsupportedOperationException("currentSource is not supported for Path-based sources");
    }

    @Override
    public void startScriptMode(Path path) throws IOException {
        pushSource(path);
    }

    @Override
    public void endScriptMode() throws IOException {
        exitScriptMode();
    }
}

