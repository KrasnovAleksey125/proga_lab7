package se.ifmo.ru.command;


import se.ifmo.ru.core.Invoker;
import se.ifmo.ru.util.ConsoleIO;
import se.ifmo.ru.util.InputManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashSet;
import java.util.NoSuchElementException;

public class ExecuteScriptCommand implements Command {
    private static final int MAX_RECURSION_DEPTH = 5;
    private static final String[] SKIPPABLE_ERRORS = new String[]{
            "рекурс",
            "неизвестная команда",
            "неверные аргументы"
    };

    private Invoker invoker;
    private ConsoleIO ioManager;
    private final InputManager inputManager;

    private final LinkedHashSet<String> executedScripts = new LinkedHashSet<>();
    private int currentLineNumber = 0;
    private int successCount = 0;
    private int skipCount = 0;
    private int errorCount = 0;

    public ExecuteScriptCommand(Invoker invoker, InputManager inputManager) {
        this.invoker = invoker;
        this.inputManager = inputManager;
    }

    public void setInvoker(Invoker invoker) {
        this.invoker = invoker;
    }

    public void setIoManager(ConsoleIO ioManager) {
        this.ioManager = ioManager;
    }

    @Override
    public void execute(String[] args) {
        validateArguments(args);
        Path scriptPath = Paths.get(args[0]).toAbsolutePath().normalize();
        checkFileExists(scriptPath);

        try {
            registerScript(scriptPath);
            inputManager.pushSource(scriptPath);
            ioManager.info("Начало выполнения скрипта: " + scriptPath.getFileName());

            processScriptLines();

        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            cleanup(scriptPath);
        }
    }

    private void processScriptLines() throws IOException {
        while (inputManager.hasInput()) {
            String line = inputManager.readLine();
            if (line == null) break;
            line = line.trim();
            currentLineNumber++;

            if (shouldSkipLine(line)) continue;

            try {
                processCommand(line);
                successCount++;
            } catch (Exception e) {
                handleCommandError(line, e);
            }
        }
    }

    private void processCommand(String line) throws NoSuchFileException {
        ioManager.info("[Строка " + currentLineNumber + "] > " + line);
        invoker.execute(line);
    }

    private void handleCommandError(String line, Exception e) {
        if (isRecursionError(e)) {
            ioManager.warning("Пропуск команды (рекурсия): " + line);
            skipCount++;
        } else if (isSkippableError(e)) {
            ioManager.error("Ошибка в строке " + currentLineNumber + ": " + e.getMessage());
            errorCount++;
        } else {
            throw new RuntimeException(e);
        }
    }

    private void registerScript(Path scriptPath) {
        if (executedScripts.size() >= MAX_RECURSION_DEPTH) {
            throw new IllegalStateException("Превышена максимальная глубина рекурсии (" + MAX_RECURSION_DEPTH + ")");
        }

        String pathStr = scriptPath.toString();
        if (executedScripts.contains(pathStr)) {
            throw new IllegalStateException("Рекурсивный вызов скрипта: " + scriptPath.getFileName());
        }

        executedScripts.add(pathStr);
    }

    private void checkFileExists(Path scriptPath) {
        if (!Files.exists(scriptPath)) {
            throw new RuntimeException("Файл скрипта не найден: " + scriptPath);
        }
        if (!Files.isRegularFile(scriptPath)) {
            throw new IllegalArgumentException("Указанный путь не является файлом: " + scriptPath);
        }
    }

    private void cleanup(Path scriptPath) {
        try {
            ioManager.popSource();
            executedScripts.remove(scriptPath.toString());

            if (executedScripts.isEmpty()) {
                ioManager.exitScriptMode();
                resetCounters();
            }
        } catch (Exception e) {
            ioManager.error("Ошибка при завершении скрипта: " + e.getMessage());
        }
    }

    private void resetCounters() {
        currentLineNumber = 0;
        successCount = 0;
        skipCount = 0;
        errorCount = 0;
    }

    private boolean shouldSkipLine(String line) {
        return line.isEmpty() || line.startsWith("#") || line.startsWith("//");
    }

    private boolean isRecursionError(Exception e) {
        String msg = e.getMessage();
        return e instanceof IllegalStateException && msg != null && msg.toLowerCase().contains("рекурс");
    }

    private boolean isSkippableError(Exception e) {
        if (e instanceof IllegalArgumentException || e instanceof NoSuchElementException) {
            return true;
        }
        String msg = e.getMessage();
        if (msg == null) return false;

        for (String err : SKIPPABLE_ERRORS) {
            if (msg.toLowerCase().contains(err)) {
                return true;
            }
        }
        return false;
    }

    private void validateArguments(String[] args) {
        if (args.length == 0) {
            throw new IllegalArgumentException("Не указан путь к скрипту");
        }
        if (args.length > 1) {
            throw new IllegalArgumentException("Слишком много аргументов");
        }
    }

    @Override
    public String getDescription() {
        return "execute_script <file_path> - выполнить скрипт из файла\n" +
                "• Поддерживает вложенные скрипты (макс. глубина: " + MAX_RECURSION_DEPTH + ")\n" +
                "• Пропускает команды с ошибками и продолжает выполнение\n" +
                "• Статистика по завершении: успешные/пропущенные/ошибочные команды";
    }
}

