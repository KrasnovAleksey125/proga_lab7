package se.ifmo.ru.core;

import se.ifmo.ru.database.CollectionManager;
import se.ifmo.ru.database.UserManager;
import se.ifmo.ru.dto.Request;
import se.ifmo.ru.dto.Response;
import se.ifmo.ru.model.HumanBeing;
import se.ifmo.ru.network.MultithreadedUdpServer;

import java.io.*;
import java.net.SocketAddress;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.logging.Logger;
import java.util.regex.Pattern;

public class Receiver {
    private static final Logger logger = Logger.getLogger(Receiver.class.getName());
    private final MultithreadedUdpServer udpServer;
    private CommandRegistry commandRegistry;
    private final Map<String, HumanBeing> collection = new TreeMap<>();
    private final LocalDateTime initDate = LocalDateTime.now();
    private final ReadWriteLock collectionLock = new ReentrantReadWriteLock();

    // Кэш аутентифицированных пользователей для сессии
    private final Map<String, UserManager.User> authenticatedUsers = new HashMap<>();

    public Receiver(MultithreadedUdpServer server) {
        this.udpServer = server;
    }

    public void setCommandRegistry(CommandRegistry commandRegistry) {
        this.commandRegistry = commandRegistry;
    }

    public void sendResponse(String responseMessage, boolean success, SocketAddress clientAddress) {
        try {
            Response response = new Response(responseMessage, success);
            byte[] responseData = serialize(response);
            udpServer.sendResponse(responseData, clientAddress);
        } catch (Exception e) {
            logger.severe("Error sending response: " + e.getMessage());
        }
    }

    private byte[] serialize(Object obj) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(obj);
            return bos.toByteArray();
        }
    }

    public Object deserialize(byte[] data) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            return ois.readObject();
        }
    }

    public void processRequest(Request request, SocketAddress clientAddress) {
        // Проверка авторизации для всех команд кроме регистрации и входа
        if (!isAuthCommand(request.commandName())) {
            UserManager.User user = authenticateUser(request.username(), request.password());
            if (user == null) {
                sendResponse("Ошибка авторизации. Неверный логин или пароль.", false, clientAddress);
                return;
            }

            // Проверка прав доступа для команд модификации
            if (isModificationCommand(request.commandName()) && request.payload() != null && request.payload().length > 0) {
                String key = (String) request.payload()[0];
                if (key != null && !CollectionManager.isItemOwnedBy(key, user.getId())) {
                    sendResponse("Ошибка доступа. Вы можете модифицировать только свои объекты.", false, clientAddress);
                    return;
                }
            }
        }

        // Выполнение команды в отдельном потоке
        new Thread(() -> {
            try { Invoker.record(request.commandName());
            } catch (Throwable ignored) {}
            try {
                executeCommand(request, clientAddress);
            } catch (Exception e) {
                logger.severe("Error executing command: {" + request.commandName() + "} " + e.getMessage());
                sendResponse("Ошибка выполнения команды: " + e.getMessage(), false, clientAddress);
            }
        }).start();
    }

    private boolean isAuthCommand(String commandName) {
        return "register".equals(commandName) || "login".equals(commandName) || "help".equals(commandName);
    }

    private boolean isModificationCommand(String commandName) {
        return Arrays.asList("add", "update", "remove", "remove_greater_key", "remove_lower_key", "clear")
                .contains(commandName);
    }

    public UserManager.User authenticateUser(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        String cacheKey = username + ":" + password;
        return authenticatedUsers.computeIfAbsent(cacheKey, k -> UserManager.authenticateUser(username, password));
    }

    private void executeCommand(Request request, SocketAddress clientAddress) {
        switch (request.commandName()) {
            case "register" -> register(request, clientAddress);
            case "login" -> login(request, clientAddress);
            case "help" -> help(request.payload(), clientAddress);
            case "info" -> info(request.payload(), clientAddress);
            case "show" -> show(request.payload(), clientAddress);
            case "add" -> add(request, clientAddress);
            case "insert" -> add(request, clientAddress);
            case "update" -> update(request, clientAddress);
            case "remove" -> remove(request, clientAddress);
            case "clear" -> clear(request, clientAddress);
            case "remove_greater_key" -> removeGreaterKey(request, clientAddress);
            case "remove_lower_key" -> removeLowerKey(request, clientAddress);
            case "average_of_minutes_of_waiting" -> averageOfMinutesOfWaiting(request.payload(), clientAddress);
            case "print_field_descending_impact_speed" ->
                    printFieldDescendingImpactSpeed(request.payload(), clientAddress);
            case "max_by_coordinates" -> maxByCoordinates(request.payload(), clientAddress);
            case "history" -> history(request.payload(), clientAddress);
            default -> sendResponse("Неизвестная команда: " + request.commandName(), false, clientAddress);
        }
    }

    private void register(Request request, SocketAddress clientAddress) {
        if (request.payload() == null || request.payload().length < 2) {
            sendResponse("Ошибка: требуется логин и пароль", false, clientAddress);
            return;
        }

        String username = (String) request.payload()[0];
        String password = (String) request.payload()[1];

        if (UserManager.registerUser(username, password)) {
            sendResponse("Пользователь успешно зарегистрирован", true, clientAddress);
        } else {
            sendResponse("Ошибка регистрации. Возможно, пользователь уже существует.", false, clientAddress);
        }
    }

    private void login(Request request, SocketAddress clientAddress) {
        if (request.payload() == null || request.payload().length < 2) {
            sendResponse("Ошибка: требуется логин и пароль", false, clientAddress);
            return;
        }

        String username = (String) request.payload()[0];
        String password = (String) request.payload()[1];

        UserManager.User user = UserManager.authenticateUser(username, password);
        if (user != null) {
            sendResponse("Успешная авторизация. Добро пожаловать, " + username + "!", true, clientAddress);
        } else {
            sendResponse("Ошибка авторизации. Неверный логин или пароль.", false, clientAddress);
        }
    }

    public void help(Object[] args, SocketAddress clientAddress) {
        if (args != null && args.length > 0) {
            sendResponse("Команда не требует аргументов", false, clientAddress);
            return;
        }

        String responseMessage = commandRegistry.getCommands().entrySet().stream()
                .map(entry -> entry.getKey() + " — " + entry.getValue().getDescription())
                .sorted()
                .reduce("Список доступных команд:\n", (acc, line) -> acc + line + "\n")
                + "register <username> <password> — регистрация нового пользователя\n"
                + "login <username> <password> — авторизация пользователя\n\n"
                + "Все команды требуют авторизации, кроме register, login и help\n";
        sendResponse(responseMessage, true, clientAddress);
    }

    public void info(Object[] args, SocketAddress clientAddress) {
        if (args != null && args.length > 0) {
            sendResponse("Команда не требует аргументов", false, clientAddress);
            return;
        }

        collectionLock.readLock().lock();
        try {
            String info = String.format(
                    "Тип коллекции: %s%n" +
                            "Количество элементов: %d%n" +
                            "Дата инициализации: %s",
                    getCollectionType(),
                    getSize(),
                    getInitDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
            sendResponse(info, true, clientAddress);
        } finally {
            collectionLock.readLock().unlock();
        }
    }

    public void show(Object[] args, SocketAddress clientAddress) {
        if (args != null && args.length != 0) {
            sendResponse("Ошибка: команда 'show' не принимает аргументы", false, clientAddress);
            return;
        }

        collectionLock.readLock().lock();
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("Элементы коллекции (").append(collection.size()).append(" шт.):");
            sb.append("\n");
            sb.append("─".repeat(50));
            sb.append("\n");

            collection.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEachOrdered(entry -> {
                        String key = entry.getKey();
                        HumanBeing humanBeing = entry.getValue();
                        sb.append((collection.keySet().stream().toList().indexOf(key) + 1)).append(". ").append(key).append(":");
                        sb.append("   ").append(humanBeing.toString().replace("\n", "\n   "));
                        sb.append("\n");
                        sb.append("─".repeat(50));
                        sb.append("\n");
                    });
            sendResponse(sb.toString(), true, clientAddress);
        } finally {
            collectionLock.readLock().unlock();
        }
    }

    public void add(Request request, SocketAddress clientAddress) {
        try {
            Object[] args = request.payload();
            if (args == null || args.length == 0) {
                sendResponse("Ошибка: требуется объект HumanBeing.", false, clientAddress);
                return;
            }

            HumanBeing humanBeing = null;
            if (args[0] instanceof HumanBeing) {
                humanBeing = (HumanBeing) args[0];
            } else if (args.length >= 2 && args[1] instanceof HumanBeing) {
                humanBeing = (HumanBeing) args[1];
            }

            if (humanBeing == null) {
                sendResponse("Ошибка: требуется объект HumanBeing.", false, clientAddress);
                return;
            }


            int nextId = computeNextId();
            humanBeing.setId(nextId);
            String key = String.valueOf(nextId);


            collectionLock.readLock().lock();
            try {
                if (collection.containsKey(key)) {
                    sendResponse("Элемент с id='" + key + "' уже существует.", false, clientAddress);
                    return;
                }
            } finally {
                collectionLock.readLock().unlock();
            }

            UserManager.User user = authenticateUser(request.username(), request.password());

            if (CollectionManager.addItem(key, humanBeing, user.getId())) {

                collectionLock.writeLock().lock();
                try {
                    collection.put(key, humanBeing);
                } finally {
                    collectionLock.writeLock().unlock();
                }
                sendResponse("Элемент добавлен. Присвоен id=" + nextId, true, clientAddress);
            } else {
                sendResponse("Ошибка при добавлении элемента в базу данных.", false, clientAddress);
            }

        } catch (Exception e) {
            logger.severe("Error adding element: " + e.getMessage());
            sendResponse("Ошибка при добавлении элемента: " + e.getMessage(), false, clientAddress);
        }
    }


    public void update(Request request, SocketAddress clientAddress) {
        try {
            Object[] args = request.payload();
            if (args == null || args.length < 1 || !(args[0] instanceof HumanBeing)) {
                sendResponse("Ошибка: требуется объект HumanBeing (без ключа).", false, clientAddress);
                return;
            }

            HumanBeing humanBeing = (HumanBeing) args[0];
            if (humanBeing.getId() == null) {
                sendResponse("Ошибка: у объекта должен быть установлен id для обновления.", false, clientAddress);
                return;
            }

            String key = String.valueOf(humanBeing.getId());
            UserManager.User user = authenticateUser(request.username(), request.password());

            if (CollectionManager.updateItem(key, humanBeing, user.getId())) {
                collectionLock.writeLock().lock();
                try {
                    collection.put(key, humanBeing);
                } finally {
                    collectionLock.writeLock().unlock();
                }
                sendResponse("Элемент с id='" + key + "' успешно обновлён.", true, clientAddress);
            } else {
                sendResponse("Элемент не найден или не принадлежит вам.", false, clientAddress);
            }
        } catch (Exception e) {
            logger.severe("Error updating element " + e.getMessage());
            sendResponse("Ошибка при обновлении элемента: " + e.getMessage(), false, clientAddress);
        }
    }

    private int computeNextId() {
        collectionLock.readLock().lock();
        try {
            return collection.keySet().stream()
                    .mapToInt(k -> {
                        try { return Integer.parseInt(k); }
                        catch (NumberFormatException e) { return 0; }
                    })
                    .max()
                    .orElse(0) + 1;
        } finally {
            collectionLock.readLock().unlock();
        }
    }

    public void remove(Request request, SocketAddress clientAddress) {
        Object[] args = request.payload();
        if (args == null || args.length < 1) {
            sendResponse("Ошибка: требуется id элемента.", false, clientAddress);
            return;
        }

        String key;
        if (args[0] instanceof Number) {
            key = String.valueOf(((Number) args[0]).longValue());
        } else {
            key = String.valueOf(args[0]);
        }

        try {
            validateNumericKey(key);
        } catch (IllegalArgumentException e) {
            sendResponse(e.getMessage(), false, clientAddress);
            return;
        }

        UserManager.User user = authenticateUser(request.username(), request.password());

        if (CollectionManager.removeItem(key, user.getId())) {
            collectionLock.writeLock().lock();
            try {
                collection.remove(key);
            } finally {
                collectionLock.writeLock().unlock();
            }
            sendResponse("Элемент с id='" + key + "' успешно удалён.", true, clientAddress);
        } else {
            sendResponse("Элемент не найден или не принадлежит вам.", false, clientAddress);
        }
    }


    public void clear(Request request, SocketAddress clientAddress) {
        Object[] args = request.payload();
        if (args != null && args.length > 0) {
            sendResponse("Команда не требует аргументов", false, clientAddress);
            return;
        }

        UserManager.User user = authenticateUser(request.username(), request.password());

        if (CollectionManager.clearUserItems(user.getId())) {
            collectionLock.writeLock().lock();
            try {
                collection.entrySet().removeIf(entry ->
                        CollectionManager.isItemOwnedBy(entry.getKey(), user.getId()));
            } finally {
                collectionLock.writeLock().unlock();
            }
            sendResponse("Ваши элементы коллекции очищены", true, clientAddress);
        } else {
            sendResponse("Ошибка при очистке коллекции", false, clientAddress);
        }
    }

    public void removeGreaterKey(Request request, SocketAddress clientAddress) {
        Object[] args = request.payload();
        if (args == null || args.length < 1) {
            sendResponse("Ошибка: требуется ключ", false, clientAddress);
            return;
        }

        String key = (String) args[0];
        UserManager.User user = authenticateUser(request.username(), request.password());

        collectionLock.writeLock().lock();
        try {
            int initialSize = collection.size();
            collection.keySet().removeIf(k -> k.compareTo(key) > 0 &&
                    CollectionManager.isItemOwnedBy(k, user.getId()));
            int count = initialSize - collection.size();
            sendResponse("Удалено " + count + " элементов с ключами больше '" + key + "'", true, clientAddress);
        } finally {
            collectionLock.writeLock().unlock();
        }
    }

    public void removeLowerKey(Request request, SocketAddress clientAddress) {
        Object[] args = request.payload();
        if (args == null || args.length < 1) {
            sendResponse("Ошибка: требуется ключ", false, clientAddress);
            return;
        }

        String key = (String) args[0];
        UserManager.User user = authenticateUser(request.username(), request.password());

        try {
            int numericKey = Integer.parseInt(key);

            collectionLock.writeLock().lock();
            try {
                List<String> keysToRemove = collection.keySet().stream()
                        .filter(k -> {
                            try {
                                return Integer.parseInt(k) < numericKey &&
                                        CollectionManager.isItemOwnedBy(k, user.getId());
                            } catch (NumberFormatException ex) {
                                return false;
                            }
                        })
                        .toList();

                for (String k : keysToRemove) {
                    collection.remove(k);
                }
                sendResponse("Удалено " + keysToRemove.size() + " элементов с ключами меньше '" + key + "'", true, clientAddress);
            } finally {
                collectionLock.writeLock().unlock();
            }
        } catch (NumberFormatException e) {
            sendResponse("Ключ должен быть числом", false, clientAddress);
        }
    }

    public void averageOfMinutesOfWaiting(Object[] args, SocketAddress clientAddress) {
        if (args != null && args.length > 0) {
            sendResponse("Команда не требует аргументов", false, clientAddress);
            return;
        }

        collectionLock.readLock().lock();
        try {
            double average = collection.values().stream()
                    .mapToDouble(HumanBeing::getMinutesOfWaiting)
                    .average().orElse(0.0);
            sendResponse("Средние минуты ожидания: " + average, true, clientAddress);
        } finally {
            collectionLock.readLock().unlock();
        }
    }

    public void printFieldDescendingImpactSpeed(Object[] args, SocketAddress clientAddress) {
        if (args != null && args.length > 0) {
            sendResponse("Команда не требует аргументов", false, clientAddress);
            return;
        }

        collectionLock.readLock().lock();
        try {
            List<Integer> impactSpeeds = collection.values().stream()
                    .map(HumanBeing::getImpactSpeed)
                    .distinct()
                    .sorted(Comparator.reverseOrder())
                    .toList();

            StringBuilder sb = new StringBuilder();
            sb.append("Скорость в порядке убывания:");
            for (Integer impactSpeed : impactSpeeds) {
                sb.append("\n").append(impactSpeed.toString());
            }
            sendResponse(sb.toString(), true, clientAddress);
        } finally {
            collectionLock.readLock().unlock();
        }
    }

    public void maxByCoordinates(Object[] args, SocketAddress clientAddress) {
        if (args != null && args.length > 0) {
            sendResponse("Команда не требует аргументов", false, clientAddress);
            return;
        }

        collectionLock.readLock().lock();
        try {
            var maxCoordinates = collection.values().stream()
                    .map(HumanBeing::getCoordinates)
                    .distinct()
                    .max(Comparator.naturalOrder());
            sendResponse("Максимальный по координатам: " + maxCoordinates, true, clientAddress);
        } finally {
            collectionLock.readLock().unlock();
        }
    }

    public void history(Object[] args, SocketAddress clientAddress) {
        if (args != null && args.length > 0) {
            sendResponse("Команда не принимает аргументы.", false, clientAddress);
            return;
        }

        List<String> history = Invoker.getCommandHistory();
        if (history.isEmpty()) {
            sendResponse("История команд пуста.", true, clientAddress);
            return;
        }

        StringBuilder response = new StringBuilder("Последние команды:\n");
        for (String commandName : history) {
            response.append("- ").append(commandName).append("\n");
        }
        sendResponse(response.toString(), true, clientAddress);
    }

    private void validateNumericKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("id не может быть пустым");
        }
        try {
            Long.parseLong(key);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("id должен быть числом");
        }
    }


    public void loadCollection() {
        try {
            Map<String, HumanBeing> data = CollectionManager.loadCollection();
            collectionLock.writeLock().lock();
            try {
                collection.clear();
                collection.putAll(data);
            } finally {
                collectionLock.writeLock().unlock();
            }
            logger.info("Collection loaded from database. Size: " + getSize());
        } catch (Exception e) {
            logger.severe("Error loading collection from database " + e.getMessage());
        }
    }

    public int getSize() {
        collectionLock.readLock().lock();
        try {
            return this.collection.size();
        } finally {
            collectionLock.readLock().unlock();
        }
    }

    public LocalDateTime getInitDate() {
        return this.initDate;
    }

    public String getCollectionType() {
        return this.collection.getClass().getName();
    }
}
