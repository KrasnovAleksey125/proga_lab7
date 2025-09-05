package se.ifmo.ru.util;

import se.ifmo.ru.model.HumanBeing;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.logging.Logger;


public class Serializer {
    private static final Logger log = Logger.getLogger(Serializer.class.getName());
    private final HumanBeingJsonConverter converter;
    private final Path defaultPath = Paths.get("default_workers.json");

    public Serializer() {
        this.converter = new HumanBeingJsonConverter();
    }

    public void serialize(Map<String, HumanBeing> collection, Path filePath) throws IOException {
        Path path = (filePath != null) ? filePath : defaultPath;

        try {
            String json = converter.toJson(collection);
            Files.writeString(path, json, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            log.info("Коллекция успешно сохранена в файл: " + path.toAbsolutePath());
        } catch (AccessDeniedException e) {
            log.severe("Ошибка доступа: нет прав для записи в файл " + path.toAbsolutePath());
            throw e;
        } catch (Exception e) {
            log.severe("Ошибка при сохранении файла: " + e.getLocalizedMessage());
            throw e;
        }
    }

    public Map<String, HumanBeing> deserialize(Path filePath) throws IOException {
        Path path = (filePath != null) ? filePath : defaultPath;

        try {
            if (!Files.exists(path)) {
                log.info("Файл не найден. Создается новая коллекция.");
                return Map.of();
            }

            String content = Files.readString(path);
            if (content.isBlank()) {
                log.info("Файл пуст.");
                return Map.of();
            }

            Map<String, HumanBeing> result = converter.fromJson(content);
            log.info("Загружено " + result.size() + " элементов из файла");
            return result;
        } catch (Exception e) {
            log.severe("Ошибка при чтении файла: " + e.getMessage());
            throw e;
        }
    }

    public void serialize(Map<String, HumanBeing> collection) throws IOException {
        serialize(collection, null);
    }

    public Map<String, HumanBeing> deserialize() throws IOException {
        return deserialize(null);
    }
}
