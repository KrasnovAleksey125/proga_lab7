package se.ifmo.ru.util;

import se.ifmo.ru.model.*;

import java.io.IOException;
import java.time.LocalDate;

public class InteractiveReader {
    private final InputManager inputManager;
    private final ConsoleIO ioManager;

    public InteractiveReader(InputManager inputManager, ConsoleIO ioManager) {
        this.inputManager = inputManager;
        this.ioManager = ioManager;
    }

    public HumanBeing readHumanBeing() throws IOException {
        ioManager.info("\nСоздание нового HumanBeing:");

        int id = generateId();
        String name = readString("Имя", false, null);
        Coordinates coordinates = readCoordinates();
        LocalDate creationDate = LocalDate.now();
        boolean realHero = readBoolean("Настоящий герой?");
        boolean hasToothpick = readBoolean("Есть зубочистка?");
        Integer impactSpeed = readNullableInt("Скорость удара (можно пропустить)", 0, 963, true);
        int minutesOfWaiting = readInt("Минуты ожидания", 0, false);
        WeaponType weaponType = readEnum(WeaponType.class, WeaponType.values(), false);
        Mood mood = readEnum(Mood.class, Mood.values(), false);
        Car car = readCar();

        return new HumanBeing(id, name, coordinates, creationDate, realHero, hasToothpick,
                impactSpeed, minutesOfWaiting, weaponType, mood, car);
    }

    private int generateId() {
        return (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
    }

    private Coordinates readCoordinates() throws IOException {
        ioManager.info("Введите координаты:");
        Integer x = readInt("Координата X (целое число)", null, false);
        Double y = readDouble("Координата Y (вещественное число)", null, false);
        return new Coordinates(x, y);
    }

    private Car readCar() throws IOException {
        if (!readBoolean("Добавить машину?")) {
            return null;
        }
        boolean cool = readBoolean("Машина крутая?");
        return new Car(cool);
    }

    public String readString(String prompt, boolean allowEmpty, Integer maxLength) throws IOException {
        while (true) {
            ioManager.write(prompt + ": ");
            String input = inputManager.readLine();
            if (input == null) throw new IOException("Ввод прерван");

            if (!allowEmpty && input.trim().isEmpty()) {
                ioManager.error("Значение не может быть пустым");
            } else if (maxLength != null && input.length() > maxLength) {
                ioManager.error("Длина не должна превышать " + maxLength + " символов");
            } else {
                return input;
            }
        }
    }

    public boolean readBoolean(String prompt) throws IOException {
        while (true) {
            String input = readString(prompt + " (yes/no)", false, null).trim().toLowerCase();
            switch (input) {
                case "yes", "y", "да", "д" -> {
                    return true;
                }
                case "no", "n", "нет", "н" -> {
                    return false;
                }
                default -> ioManager.error("Введите 'yes' или 'no'");
            }
        }
    }

    public <T extends Enum<T>> T readEnum(Class<T> enumClass, T[] values, boolean nullable) throws IOException {
        printEnumValues(values);
        while (true) {
            String input = readString("Выберите " + enumClass.getSimpleName(), nullable, null);
            if (nullable && input.isEmpty()) return null;
            try {
                return Enum.valueOf(enumClass, input.toUpperCase());
            } catch (IllegalArgumentException e) {
                ioManager.error("Недопустимое значение");
            }
        }
    }

    private void printEnumValues(Enum<?>[] values) {
        ioManager.info("Доступные значения:");
        for (Enum<?> val : values) {
            ioManager.writeLine("- " + val.name());
        }
    }

    public Integer readNullableInt(String prompt, Integer min, Integer max, boolean nullable) throws IOException {
        while (true) {
            String input = readString(prompt, nullable, null);
            if (nullable && input.isEmpty()) return null;
            try {
                int value = Integer.parseInt(input);
                if (min != null && value < min) throw new IllegalArgumentException("Меньше минимального");
                if (max != null && value > max) throw new IllegalArgumentException("Больше максимального");
                return value;
            } catch (NumberFormatException e) {
                ioManager.error("Введите целое число");
            } catch (IllegalArgumentException e) {
                ioManager.error(e.getMessage());
            }
        }
    }

    public int readInt(String prompt, Integer min, boolean allowZero) throws IOException {
        while (true) {
            try {
                int value = Integer.parseInt(readString(prompt, false, null));
                if (!allowZero && value <= 0) throw new IllegalArgumentException("Значение должно быть > 0");
                if (min != null && value < min) throw new IllegalArgumentException("Значение должно быть ≥ " + min);
                return value;
            } catch (NumberFormatException e) {
                ioManager.error("Введите целое число");
            } catch (IllegalArgumentException e) {
                ioManager.error(e.getMessage());
            }
        }
    }

    public Double readDouble(String prompt, Double min, boolean nullable) throws IOException {
        while (true) {
            String input = readString(prompt, nullable, null);
            if (nullable && input.isEmpty()) return null;
            try {
                double value = Double.parseDouble(input);
                if (min != null && value < min) {
                    throw new IllegalArgumentException("Значение должно быть ≥ " + min);
                }
                return value;
            } catch (NumberFormatException e) {
                ioManager.error("Введите число");
            } catch (IllegalArgumentException e) {
                ioManager.error(e.getMessage());
            }
        }
    }
}
