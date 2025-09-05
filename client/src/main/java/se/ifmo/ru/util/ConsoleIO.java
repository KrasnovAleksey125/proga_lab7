package se.ifmo.ru.util;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.Channels;
import java.nio.file.Path;
import java.util.InputMismatchException;

public class ConsoleIO implements OutputManager, InputManager {
    private final StackInputManager inputManager;
    private final OutputStream outputStream;
    private final OutputStream errorStream;

    private static final String COLOR_RESET = "\u001B[0m";
    private static final String COLOR_RED = "\u001B[31m";
    private static final String COLOR_GREEN = "\u001B[32m";
    private static final String COLOR_YELLOW = "\u001B[33m";
    private static final String COLOR_CYAN = "\u001B[36m";

    private boolean silentMode = false;
    private boolean debugMode = false;

    public ConsoleIO(StackInputManager inputManager) {
        this.inputManager = inputManager;
        this.outputStream = Channels.newOutputStream(Channels.newChannel(System.out));
        this.errorStream = Channels.newOutputStream(Channels.newChannel(System.err));
    }

    @Override
    public void write(String text) {
        if (!silentMode) {
            try {
                outputStream.write(text.getBytes());
                outputStream.flush();
            } catch (Exception e) {
                // handle exception
            }
        }
    }

    public void warning(String message) {
        writeLine("[!] " + message);
    }

    @Override
    public void writeLine(String text) {
        if (!silentMode) {
            try {
                outputStream.write((text + "\n").getBytes());
                outputStream.flush();
            } catch (Exception e) {
                // handle exception
            }
        }
    }

    @Override
    public void error(String text) {
        try {
            errorStream.write((COLOR_RED + "[ERROR] " + text + COLOR_RESET + "\n").getBytes());
            errorStream.flush();
        } catch (Exception e) {
            // handle exception
        }
    }

    @Override
    public void success(String text) {
        if (!silentMode) {
            try {
                outputStream.write((COLOR_GREEN + "[SUCCESS] " + text + COLOR_RESET + "\n").getBytes());
                outputStream.flush();
            } catch (Exception e) {
                // handle exception
            }
        }
    }

    @Override
    public void info(String text) {
        if (!silentMode) {
            try {
                outputStream.write((COLOR_CYAN + "[INFO] " + text + COLOR_RESET + "\n").getBytes());
                outputStream.flush();
            } catch (Exception e) {
                // handle exception
            }
        }
    }

    @Override
    public void setSilentMode(boolean silent) {
        this.silentMode = silent;
        if (debugMode) writeDebug("Тихий режим: " + silent);
    }

    @Override
    public boolean isSilentMode() {
        return silentMode;
    }

    public String readWithRetry(String prompt, int maxAttempts) {
        int attempts = 0;
        while (attempts < maxAttempts) {
            try {
                write(prompt);
                String line = inputManager.readLine();
                if (line == null) throw new IllegalArgumentException("Пустой ввод");
                return line;
            } catch (Exception e) {
                attempts++;
                error("Некорректный ввод (попытка " + attempts + "/" + maxAttempts + "): " + e.getMessage());
            }
        }
        throw new InputMismatchException("Превышено максимальное количество попыток ввода");
    }

    public void writeDebug(String message) {
        try {
            errorStream.write((COLOR_YELLOW + "[DEBUG] " + message + COLOR_RESET + "\n").getBytes());
            errorStream.flush();
        } catch (Exception e) {
            // handle exception
        }
    }

    // Делегируем методы InputManager

    @Override
    public String readLine() throws IOException {
        return inputManager.readLine();
    }

    @Override
    public boolean hasInput() {
        return inputManager.hasInput();
    }

    @Override
    public void startScriptMode(Path path) throws IOException {
        inputManager.startScriptMode(path);
    }

    @Override
    public void endScriptMode() throws IOException {
        inputManager.endScriptMode();
    }

    @Override
    public boolean isScriptMode() {
        return inputManager.isScriptMode();
    }

    @Override
    public void pushSource(Path path) throws IOException {
        inputManager.pushSource(path);
    }

    @Override
    public void popSource() throws IOException {
        inputManager.popSource();
    }

    @Override
    public Path currentSource() {
        return inputManager.currentSource();
    }


    @Override
    public void exitScriptMode() throws IOException {
        inputManager.exitScriptMode();
    }
}
