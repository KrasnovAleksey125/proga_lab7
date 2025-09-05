package se.ifmo.ru;

import se.ifmo.ru.command.Command;
import se.ifmo.ru.command.ExecuteScriptCommand;
import se.ifmo.ru.core.*;
import se.ifmo.ru.network.UdpClient;
import se.ifmo.ru.util.*;

import java.io.IOException;
import java.util.Map;

public class Application {
    private final static String HOST = "localhost";
    private final static int PORT = 6789;
    private ConsoleIO ioManager;
    private StackInputManager inputManager;
    private Invoker invoker;
    private UdpClient udpClient;

    public void run() {
        initialize();
        startCommandLoop();
    }

    private void initialize() {
        inputManager = new StackInputManager();
        ioManager = new ConsoleIO(inputManager);
        inputManager.setConsoleIO(ioManager);
        InteractiveReader reader = new InteractiveReader(inputManager, ioManager);
        udpClient = new UdpClient(HOST, PORT);
        Receiver receiver = new Receiver(ioManager, reader, udpClient);

        CommandRegistry registry = new CommandRegistry(receiver, inputManager);
        Map<String, Command> commands = registry.getCommands();

        invoker = new Invoker(commands, ioManager);
        invoker.setReceiver(receiver);

        ExecuteScriptCommand command = (ExecuteScriptCommand) registry.getCommands().get("execute_script");
        command.setInvoker(invoker);
        command.setIoManager(ioManager);

    }

    private void startCommandLoop() {
        ioManager.info("Попытка соединения с сервером");
        try {
            udpClient.connect();
            ioManager.info("Соединение установлено успешно!");
            
            // Автоматически отправляем команду help для приветствия
            ioManager.info("Добро пожаловать! Получение справки по командам...");
            invoker.execute("help");
            
        } catch (IOException e) {
            ioManager.error("Не удалось подключиться к серверу");
            return;
        }
        
        ioManager.info("Введите команду (help для справки):");
        while (true) {
            try {
                if (!inputManager.isScriptMode()) {
                    String prompt = invoker.isAuthenticated() ? "> " : "[не авторизован] > ";
                    ioManager.write(prompt);
                }
                String userInput = ioManager.readLine();
                if (userInput == null) {
                    if (inputManager.isScriptMode()) {
                        continue;
                    } else {
                        ioManager.info("\nЗавершение работы...");
                        return;
                    }
                }
                invoker.execute(userInput);
            } catch (Exception e) {
                ioManager.error("Ошибка: " + e.getMessage());
                if (!inputManager.isScriptMode()) {
                    break;
                }
            }
        }
    }

    public static void main(String[] args) {
        new Application().run();
    }
}
