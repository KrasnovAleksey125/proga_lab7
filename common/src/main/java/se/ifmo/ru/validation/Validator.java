package se.ifmo.ru.validation;

import se.ifmo.ru.model.*;

import java.time.LocalDate;

public class Validator {

    public void validateHumanBeing(HumanBeing human) {
        validateId(human.getId());
        validateName(human.getName());
        validateCoordinates(human.getCoordinates());
        validateCreationDate(human.getCreationDate());
        validateNotNull(human.getRealHero(), "realHero");
        validateNotNull(human.getHasToothpick(), "hasToothpick");
        validateImpactSpeed(human.getImpactSpeed());
        validateNotNull(human.getMinutesOfWaiting(), "minutesOfWaiting");
        validateNotNull(human.getWeaponType(), "weaponType");
        validateNotNull(human.getMood(), "mood");

        if (human.getCar() != null) {
            validateCar(human.getCar());
        }
    }

    public void validateId(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        if (id <= 0) {
            throw new IllegalArgumentException("ID должен быть положительным");
        }
    }

    public void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не может быть пустым или null");
        }
    }

    public void validateCoordinates(Coordinates coordinates) {
        if (coordinates == null) {
            throw new IllegalArgumentException("Координаты не могут быть null");
        }
        if (coordinates.getX() == null || coordinates.getY() == null) {
            throw new IllegalArgumentException("X и Y координаты не могут быть null");
        }
    }

    public void validateCreationDate(LocalDate creationDate) {
        if (creationDate == null) {
            throw new IllegalArgumentException("Дата создания не может быть null");
        }
    }

    public void validateImpactSpeed(Integer impactSpeed) {
        if (impactSpeed != null && impactSpeed > 963) {
            throw new IllegalArgumentException("Скорость удара не может превышать 963");
        }
    }

    public void validateCar(Car car) {
        if (car.getCool() == null) {
            throw new IllegalArgumentException("Поле 'cool' в Car не может быть null");
        }
    }

    private void validateNotNull(Object field, String fieldName) {
        if (field == null) {
            throw new IllegalArgumentException("Поле '" + fieldName + "' не может быть null");
        }
    }
}
