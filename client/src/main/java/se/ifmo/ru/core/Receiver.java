package se.ifmo.ru.core;

import se.ifmo.ru.dto.Request;
import se.ifmo.ru.dto.Response;
import se.ifmo.ru.model.HumanBeing;
import se.ifmo.ru.network.UdpClient;
import se.ifmo.ru.util.ConsoleIO;
import se.ifmo.ru.util.InteractiveReader;

import java.io.*;
import java.util.regex.Pattern;

public class Receiver {
    private final ConsoleIO ioManager;
    private final InteractiveReader reader;
    private final UdpClient udpClient;
    private String username;
    private String password;
    private boolean isAuthenticated = false;

    public Receiver(ConsoleIO ioManager, InteractiveReader reader, UdpClient client) {
        this.ioManager = ioManager;
        this.reader = reader;
        this.udpClient = client;
    }

    private Response sendRequest(String commandName, Object[] payload) {
        try {
            Request request = new Request(commandName, payload, username, password);
            byte[] requestData = serialize(request);
            byte[] responseData = udpClient.sendWithRetry(requestData);

            return (Response) deserialize(responseData);
        } catch (Exception e) {
            e.printStackTrace();
            ioManager.error("Ошибка: " + e.getMessage());
            return null;
        }
    }

    private byte[] serialize(Object obj) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(obj);
            return bos.toByteArray();
        }
    }

    private Object deserialize(byte[] data) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            return ois.readObject();
        }
    }

    public void register(String[] args) {
        try {
            String username = args.length > 0 ? args[0] : ioManager.readWithRetry("Введите имя пользователя: ", 3);
            String password = args.length > 1 ? args[1] : ioManager.readWithRetry("Введите пароль: ", 3);
            
            Response response = sendRequest("register", new Object[]{username, password});
            if (response != null && response.message() != null) {
                if (response.success()) {
                    ioManager.success(response.message());
                    this.username = username;
                    this.password = password;
                    this.isAuthenticated = true;
                } else {
                    ioManager.error(response.message());
                }
            } else {
                ioManager.error("Ответ сервера пустой или недоступен");
            }
        } catch (Exception e) {
            ioManager.error("Ошибка регистрации: " + e.getMessage());
        }
    }

    public void login(String[] args) {
        try {
            String username = args.length > 0 ? args[0] : ioManager.readWithRetry("Введите имя пользователя: ", 3);
            String password = args.length > 1 ? args[1] : ioManager.readWithRetry("Введите пароль: ", 3);
            
            Response response = sendRequest("login", new Object[]{username, password});
            if (response != null && response.message() != null) {
                if (response.success()) {
                    ioManager.success(response.message());
                    this.username = username;
                    this.password = password;
                    this.isAuthenticated = true;
                } else {
                    ioManager.error(response.message());
                }
            } else {
                ioManager.error("Ответ сервера пустой или недоступен");
            }
        } catch (Exception e) {
            ioManager.error("Ошибка входа: " + e.getMessage());
        }
    }

    public boolean isAuthenticated() {
        return isAuthenticated;
    }

    public void insert(String[] args) {
        if (!isAuthenticated) {
            ioManager.error("Необходимо авторизоваться. Используйте команду 'login' или 'register'");
            return;
        }
        
        try {
            String key = args.length > 0 ? args[0] : ioManager.readWithRetry("Введите ключ для нового элемента: ", 3);
            validateKey(key);
            ioManager.info("Введите данные нового элемента:");
            HumanBeing humanBeing = readHumanBeingWithRetry();
            Response response = sendRequest("insert", new Object[]{key, humanBeing});
            if (response != null && response.message() != null) {
                if (response.success()) {
                    ioManager.success(response.message());
                } else {
                    ioManager.error(response.message());
                }
            } else {
                ioManager.error("Ответ сервера пустой или недоступен");
            }
        } catch (IllegalArgumentException e) {
            ioManager.error(e.getMessage() != null ? e.getMessage() : "Ошибка в аргументах команды");
            throw e;
        } catch (Exception e) {
            ioManager.error("Не удалось добавить элемент: " + e.getMessage());
            throw e;
        }
    }

    public void remove(String[] args) {
        if (!isAuthenticated) {
            ioManager.error("Необходимо авторизоваться. Используйте команду 'login' или 'register'");
            return;
        }
        
        if (args.length != 1) {
            ioManager.error("Требуется 1 аргумент - ключ");
            throw new IllegalArgumentException();
        }
        String key = args[0];
        Response response = sendRequest("remove", new Object[]{key});
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }

    public void clear(String[] args) {
        if (!isAuthenticated) {
            ioManager.error("Необходимо авторизоваться. Используйте команду 'login' или 'register'");
            return;
        }
        
        if (args.length > 0) {
            ioManager.error("Команда не требует аргументов");
            throw new IllegalArgumentException();
        }
        Response response = sendRequest("clear", null);
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }

    public void removeGreaterKey(String[] args) {
        if (!isAuthenticated) {
            ioManager.error("Необходимо авторизоваться. Используйте команду 'login' или 'register'");
            return;
        }
        
        if (args.length != 1) {
            ioManager.error("Требуется 1 аргумент - ключ");
            throw new IllegalArgumentException();
        }
        String key = args[0];
        Response response = sendRequest("remove_greater_key", new Object[]{key});
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }

    public void removeLowerKey(String[] args) {
        if (!isAuthenticated) {
            ioManager.error("Необходимо авторизоваться. Используйте команду 'login' или 'register'");
            return;
        }
        
        if (args.length != 1) {
            ioManager.error("Требуется 1 аргумент - ключ");
            throw new IllegalArgumentException();
        }
        String key = args[0];
        Response response = sendRequest("remove_lower_key", new Object[]{key});
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }

    public void update(String[] args) {
        if (!isAuthenticated) {
            ioManager.error("Необходимо авторизоваться. Используйте команду 'login' или 'register'");
            return;
        }
        
        String key;
        if (args.length == 0) {
            key = ioManager.readWithRetry("Введите ключ элемента для обновления: ", 3);
        } else {
            key = args[0];
        }
        if (key == null || key.isBlank()) {
            ioManager.error("Ключ не может быть пустым");
            return;
        }
        ioManager.info("Введите новые данные для элемента:");
        HumanBeing humanBeing = readHumanBeingWithRetry();
        Response response = sendRequest("update", new Object[]{key, humanBeing});
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }

    public void info(String[] args) {
        if (args.length > 0) {
            ioManager.error("Команда не требует аргументов");
            throw new IllegalArgumentException();
        }
        Response response = sendRequest("info", null);
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }

    public void show(String[] args) {
        if (args.length > 0) {
            ioManager.error("Команда не требует аргументов");
            throw new IllegalArgumentException();
        }
        Response response = sendRequest("show", null);
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }

    public void help(String[] args) {
        if (args.length > 0) {
            ioManager.error("Команда не требует аргументов");
            throw new IllegalArgumentException();
        }
        
        if (isAuthenticated) {
            // Полная справка для авторизованных пользователей
            Response response = sendRequest("help", null);
            if (response != null && response.message() != null) {
                if (response.success()) {
                    ioManager.success(response.message());
                } else {
                    ioManager.error(response.message());
                }
            } else {
                ioManager.error("Ответ сервера пустой или недоступен");
            }
        } else {
            // Справка для неавторизованных пользователей
            String helpText = """
                    Добро пожаловать в систему управления коллекцией!
                    
                    Для начала работы необходимо авторизоваться.
                    
                    ДОСТУПНЫЕ КОМАНДЫ:
                    register [username] [password] — регистрация нового пользователя
                    login [username] [password] — вход в систему
                    help — показать эту справку
                    
                    
                    После авторизации вы получите доступ ко всем командам для работы с коллекцией.
                    """;
            ioManager.success(helpText);
        }
    }

    private HumanBeing readHumanBeingWithRetry() {
        final int maxAttempts = 3;
        int attempts = 0;

        while (attempts < maxAttempts) {
            try {
                return reader.readHumanBeing();
            } catch (Exception ex) {
                attempts++;
                ioManager.error("Ошибка ввода (попытка " + attempts + "/" + maxAttempts + "): " + ex.getMessage());
                if (attempts < maxAttempts) {
                    ioManager.info("Пожалуйста, попробуйте еще раз:");
                }
            }
        }

        throw new RuntimeException("Превышено количество попыток ввода. Операция отменена.");
    }

    private void validateKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Ключ не может быть пустым");
        }
        if (!Pattern.matches("[a-zA-Z0-9_]+", key)) {
            throw new IllegalArgumentException("Ключ может содержать только буквы, цифры и подчеркивание");
        }
    }

    public void exit(String[] args) {
        if (args.length > 0) {
            ioManager.error("Команда не требует аргументов");
            throw new IllegalArgumentException();
        }

        ioManager.info("Завершение работы программы");
        System.exit(0);
    }

    public void maxByCoordinates(String[] args) {
        if (args.length > 0) {
            ioManager.error("Команда не требует аргументов");
            throw new IllegalArgumentException();
        }
        Response response = sendRequest("max_by_coordinates", null);
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }

    public void printFieldDescendingImpactSpeed(String[] args) {
        if (args.length > 0) {
            ioManager.error("Команда не требует аргументов");
            throw new IllegalArgumentException();
        }
        Response response = sendRequest("print_field_descending_impact_speed", null);
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }

    public void history(String[] args) {
        if (args.length > 0) {
            ioManager.error("Команда не требует аргументов");
            throw new IllegalArgumentException();
        }
        Response response = sendRequest("history", null);
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }

    public void averageOfMinutesOfWaiting(String[] args) {
        if (args.length > 0) {
            ioManager.error("Команда не требует аргументов");
            throw new IllegalArgumentException();
        }
        Response response = sendRequest("average_of_minutes_of_waiting", null);
        if (response != null && response.message() != null) {
            if (response.success()) {
                ioManager.success(response.message());
            } else {
                ioManager.error(response.message());
            }
        } else {
            ioManager.error("Ответ сервера пустой или недоступен");
        }
    }
}