//package se.ifmo.ru.core.old;
//
//import com.google.gson.Gson;
//import com.google.gson.GsonBuilder;
//import se.ifmo.ru.comparator.HumanBeingComparator;
//import se.ifmo.ru.dto.Response;
//import se.ifmo.ru.model.Coordinates;
//import se.ifmo.ru.model.HumanBeing;
//import se.ifmo.ru.network.UdpServer;
//import se.ifmo.ru.util.DateSerializer;
//import se.ifmo.ru.util.LocalDateSerializer;
//import se.ifmo.ru.util.HumanBeingJsonConverter;
//
//import java.io.*;
//import java.net.SocketAddress;
//import java.nio.file.AccessDeniedException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.StandardOpenOption;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//import java.util.logging.Logger;
//import java.util.regex.Pattern;
//
//public class Receiver {
//    private static final Logger log = Logger.getLogger(Receiver.class.getName());
//    private final UdpServer udpServer;
//    private CommandRegistry commandRegistry;
//    private final Map<String, HumanBeing> collection = new TreeMap<>();
//    private final Path defaultPath = Path.of("data/collection.json");
//    private final LocalDateTime initDate = LocalDateTime.now();
//    private final HumanBeingComparator humanBeingComparator = new HumanBeingComparator();
//    private final HumanBeingJsonConverter converter = new HumanBeingJsonConverter();
//
//
//    public Receiver(UdpServer server) {
//        this.udpServer = server;
//    }
//
//    public void setCommandRegistry(CommandRegistry commandRegistry) {
//        this.commandRegistry = commandRegistry;
//    }
//
//    public void sendResponse(String responseMessage, SocketAddress clientAddress) {
//        if (responseMessage != null) {
//            log.info(responseMessage);
//        } else {
//            log.severe("Ответ сервера пустой или недоступен");
//        }
//        try {
//            Response response = new Response(responseMessage);
//            byte[] requestData = serialize(response);
//            udpServer.sendResponse(requestData, clientAddress);
//        } catch (Exception e) {
//            log.severe("Ошибка при отправке ответа: " + e.getMessage());
//        }
//    }
//
//    private byte[] serialize(Object obj) throws IOException {
//        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
//             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
//            oos.writeObject(obj);
//            return bos.toByteArray();
//        }
//    }
//
//    public Object deserialize(byte[] data) throws IOException, ClassNotFoundException {
//        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
//             ObjectInputStream ois = new ObjectInputStream(bis)) {
//            return ois.readObject();
//        }
//    }
//
//    public void help(Object[] args, SocketAddress clientAddress) {
//        if (args.length > 0) {
//            log.severe("Команда не требует аргументов");
//            throw new IllegalArgumentException();
//        }
//        String responseMessage = commandRegistry.getCommands().entrySet().stream()
//                .map(entry -> entry.getKey() + " — " + entry.getValue().getDescription())
//                .sorted()
//                .reduce("Список доступных команд:\n", (acc, line) -> acc + line + "\n")
//                + "execute_script — выполнение скрипта из файла\n\n"
//                + "сохранение происходит автоматически после каждой команды\n";
//        sendResponse(responseMessage, clientAddress);
//    }
//
//    public void clear(Object[] args, SocketAddress clientAddress) {
//        if (args.length > 0) {
//            log.severe("Команда не требует аргументов");
//            throw new IllegalArgumentException();
//        }
//        collection.clear();
//        String responseMessage = "Коллекция очищена";
//        sendResponse(responseMessage, clientAddress);
//    }
//
//    public void add(Object[] args, SocketAddress clientAddress) {
//        try {
//            String key = (String) args[0];
//            validateKey(key);
//            if (collection.containsKey(key)) sendResponse("Ключ '" + key + "' уже существует", clientAddress);
//            HumanBeing humanBeing = (HumanBeing) args[1];
//            collection.put(key, humanBeing);
//            sendResponse("Элемент с ключом '" + key + "' успешно добавлен", clientAddress);
//        } catch (IllegalArgumentException e) {
//            log.severe(e.getMessage() != null ? e.getMessage() : "Ошибка в аргументах команды");
//            throw e;
//        } catch (Exception e) {
//            log.severe("Не удалось добавить элемент: " + e.getMessage());
//            throw e;
//        }
//    }
//
//    public void update(Object[] args, SocketAddress clientAddress) {
//        String key = (String) args[0];
//        if (key == null || key.isBlank()) {
//            sendResponse("Ключ не может быть пустым", clientAddress);
//            return;
//        }
//        HumanBeing humanBeing = (HumanBeing) args[1];
//        collection.put(key, humanBeing);
//        sendResponse("Элемент с ключом '" + key + "' успешно обновлен", clientAddress);
//    }
//
//    public void info(Object[] args, SocketAddress clientAddress) {
//        if (args.length > 0) {
//            log.severe("Команда не требует аргументов");
//            throw new IllegalArgumentException();
//        }
//        String info = String.format(
//                "Тип коллекции: %s%n" +
//                        "Количество элементов: %d%n" +
//                        "Дата инициализации: %s",
//                getCollectionType(),
//                getSize(),
//                getInitDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
//        sendResponse(info, clientAddress);
//    }
//
//    public void removeGreaterKey(Object[] args, SocketAddress clientAddress) {
//        if (args.length != 1) {
//            log.severe("Требуется 1 аргумент - ключ");
//            throw new IllegalArgumentException();
//        }
//        String key = (String) args[0];
//        int initialSize = collection.size();
//        collection.keySet().removeIf(k -> k.compareTo(key) > 0);
//        int count = initialSize - collection.size();
//        String responseMessage = "Удалено " + count + " элементов с ключами больше '" + key + "'";
//        sendResponse(responseMessage, clientAddress);
//    }
//
//    public void removeLowerKey(Object[] args, SocketAddress clientAddress) {
//        if (args.length != 1) {
//            log.severe("Требуется 1 аргумент - ключ");
//            throw new IllegalArgumentException();
//        }
//        String key = (String) args[0];
//        try {
//            int numericKey = Integer.parseInt(key);
//            List<String> keysToRemove = collection.keySet().stream()
//                    .filter(k -> {
//                        try {
//                            return Integer.parseInt(k) < numericKey;
//                        } catch (NumberFormatException ex) {
//                            return false;
//                        }
//                    })
//                    .toList();
//
//            for (String k : keysToRemove) {
//                collection.remove(k);
//            }
//            int count = keysToRemove.size();
//            String responseMessage = "Удалено " + count + " элементов с ключами меньше '" + key + "'";
//            sendResponse(responseMessage, clientAddress);
//        } catch (NumberFormatException e) {
//            sendResponse("Ключ должен быть числом", clientAddress);
//        }
//    }
//
//    public void remove(Object[] args, SocketAddress clientAddress) {
//        if (args.length != 1) {
//            log.severe("Требуется 1 аргумент - ключ");
//            throw new IllegalArgumentException();
//        }
//        String key = (String) args[0];
//        boolean removed = collection.remove(key) != null;
//        String responseMessage;
//        if (removed) {
//            responseMessage = "Элемент с ключом '" + key + "' успешно удален";
//        } else {
//            responseMessage = "Элемент с ключом '" + key + "' не найден";
//        }
//        sendResponse(responseMessage, clientAddress);
//    }
//
//    public List<Integer> getImpactSpeedsDescending() {
//        return collection.values().stream()
//                .map(HumanBeing::getImpactSpeed)
//                .distinct()
//                .sorted(Comparator.reverseOrder())
//                .toList();
//    }
//
//    private void validateKey(String key) {
//        if (key == null || key.isBlank()) {
//            throw new IllegalArgumentException("Ключ не может быть пустым");
//        }
//        if (!Pattern.matches("[a-zA-Z0-9_]+", key)) {
//            throw new IllegalArgumentException("Ключ может содержать только буквы, цифры и подчеркивание");
//        }
//    }
//
//    public void loadData(Map<String, HumanBeing> data) {
//        if (data == null) {
//            throw new IllegalArgumentException("Полученные данные равны null");
//        }
//        collection.clear();
//        collection.putAll(data);
//        log.info("Данные успешно загружены. Размер коллекции: " + getSize());
//    }
//
//    public int getSize() {
//        return this.collection.size();
//    }
//
//    public LocalDateTime getInitDate() {
//        return this.initDate;
//    }
//
//    public String getCollectionType() {
//        return this.collection.getClass().getName();
//    }
//
//    public void show(Object[] args, SocketAddress clientAddress) {
//        if (args.length != 0) {
//            throw new IllegalArgumentException("Ошибка: команда 'show' не принимает аргументы");
//        }
//        StringBuilder sb = new StringBuilder();
//        sb.append("Элементы коллекции (").append(collection.size()).append(" шт.):");
//        sb.append("\n");
//        sb.append("─".repeat(50));  // Разделитель
//        sb.append("\n");
//
//        collection.entrySet().stream()
//                .sorted(Map.Entry.comparingByKey())
//                .forEachOrdered(entry -> {
//                    String key = entry.getKey();
//                    HumanBeing humanBeing = entry.getValue();
//                    sb.append((collection.keySet().stream().toList().indexOf(key) + 1)).append(". ").append(key).append(":");
//                    sb.append("   ").append(humanBeing.toString().replace("\n", "\n   "));
//                    sb.append("\n");
//                    sb.append("─".repeat(50));  // Разделитель между элементами
//                    sb.append("\n");
//                });
//        String responseMessage = sb.toString();
//        sendResponse(responseMessage, clientAddress);
//    }
//
//    public void saveCollection() {
//        Path path = defaultPath;
//
//        try {
//            if (Files.notExists(path.getParent())) {
//                Files.createDirectories(path.getParent());
//            }
//
//            Gson gson = new GsonBuilder()
//                    .registerTypeAdapter(Date.class, new DateSerializer())
//                    .registerTypeAdapter(LocalDate.class, new LocalDateSerializer())
//                    .setPrettyPrinting()
//                    .create();
//
//            String json = gson.toJson(collection);
//            Files.writeString(
//                    path,
//                    json,
//                    StandardOpenOption.CREATE,
//                    StandardOpenOption.TRUNCATE_EXISTING
//            );
//            log.info("Коллекция успешно сохранена в файл: " + path.toAbsolutePath());
//
//        } catch (AccessDeniedException e) {
//            log.severe("Ошибка доступа: нет прав для записи в файл " + path.toAbsolutePath());
//            throw new RuntimeException("Ошибка доступа: нет прав для записи в файл " + path.toAbsolutePath());
//        } catch (Exception e) {
//            e.printStackTrace();
//            log.severe("Ошибка при сохранении файла: " + e.getLocalizedMessage());
//            throw new RuntimeException("Ошибка при сохранении файла: " + e.getLocalizedMessage());
//        }
//    }
//
//    public void loadCollection() {
//        try {
//            if (Files.exists(defaultPath)) {
//                String json = Files.readString(defaultPath);
//                HumanBeingJsonConverter converter = new HumanBeingJsonConverter();
//                Map<String, HumanBeing> data = converter.fromJson(json);
//
//                loadData(data);
//                log.info("Коллекция загружена. Элементов: " + getSize());
//            } else {
//                log.info("Файл не найден. Будет создана новая коллекция.");
//            }
//        } catch (Exception e) {
//            log.severe("Ошибка при загрузке коллекции: " + e.getMessage());
//        }
//    }
//
//    public void averageOfMinutesOfWaiting(Object[] args, SocketAddress clientAddress) {
//        if (args.length > 0) {
//            log.severe("Команда не требует аргументов");
//            throw new IllegalArgumentException();
//        }
//        double averageSalary = collection.values().stream()
//                .mapToDouble(HumanBeing::getMinutesOfWaiting)
//                .average().orElse(0.0);
//        String responseMessage = "Средние минуты ожидания: " + averageSalary;
//        sendResponse(responseMessage, clientAddress);
//    }
//
//    public void printFieldDescendingImpactSpeed(Object[] args, SocketAddress clientAddress) {
//        if (args.length > 0) {
//            log.severe("Команда не требует аргументов");
//            throw new IllegalArgumentException();
//        }
//        List<Integer> impactSpeeds = getImpactSpeedsDescending();
//        StringBuilder sb = new StringBuilder();
//        sb.append("Скорость в порядке убывания:");
//        for (Integer impactSpeed : impactSpeeds) {
//            sb.append("\n").append(impactSpeed.toString());
//        }
//        String responseMessage = sb.toString();
//        sendResponse(responseMessage, clientAddress);
//    }
//
//    public void history(Object[] args, SocketAddress clientAddress) {
//        if (args.length > 0) {
//            log.severe("Команда не принимает аргументы.");
//            throw new IllegalArgumentException();
//        }
//        List<String> history = Invoker.getCommandHistory();
//        if (history.isEmpty()) {
//            sendResponse("История команд пуста.", clientAddress);
//            return;
//        }
//        StringBuilder response = new StringBuilder("Последние команды:\n");
//        for (String commandName : history) {
//            response.append("- ").append(commandName).append("\n");
//        }
//        sendResponse(response.toString(), clientAddress);
//    }
//
//
//    public void maxByCoordinates(Object[] args, SocketAddress clientAddress) {
//        if (args.length > 0) {
//            log.severe("Команда не требует аргументов");
//            throw new IllegalArgumentException();
//        }
//        Optional<Coordinates> maxCoordinates = collection.values().stream()
//                .map(HumanBeing::getCoordinates)
//                .distinct()
//                .max(Comparator.naturalOrder());
//        String responseMessage = "Максимальный по координатам: " + maxCoordinates;
//        sendResponse(responseMessage, clientAddress);
//    }
//}
