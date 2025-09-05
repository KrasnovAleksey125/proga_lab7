package se.ifmo.ru.model;

import java.io.Serializable;

public class Car implements Serializable {
    private Boolean cool; //Поле не может быть null

    public Car(Boolean cool) {
        this.cool = cool;
    }

    public Boolean getCool() {
        return cool;
    }

    @Override
    public String toString() {
        return this.cool.toString();
    }
}
