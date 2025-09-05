package se.ifmo.ru.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


public class HumanBeing implements Comparable<HumanBeing>, Serializable {
    private Integer id; //Поле не может быть null, Значение поля должно быть больше 0, Значение этого поля должно быть уникальным, Значение этого поля должно генерироваться автоматически
    private String name; //Поле не может быть null, Строка не может быть пустой
    private Coordinates coordinates; //Поле не может быть null
    private LocalDate creationDate; //Поле не может быть null, Значение этого поля должно генерироваться автоматически
    private Boolean realHero; //Поле не может быть null
    private Boolean hasToothpick; //Поле не может быть null
    private Integer impactSpeed; //Максимальное значение поля: 963, Поле может быть null
    private Integer minutesOfWaiting; //Поле не может быть null
    private WeaponType weaponType; //Поле не может быть null
    private Mood mood; //Поле не может быть null
    private Car car; //Поле может быть null

    public HumanBeing() {
    }

    public HumanBeing(Integer id, String name, Coordinates coordinates,
                      LocalDate creationDate, Boolean realHero, Boolean hasToothpick,
                      Integer impactSpeed, Integer minutesOfWaiting, WeaponType weaponType,
                      Mood mood, Car car) {
        this.id = id;
        this.name = name;
        this.coordinates = coordinates;
        this.creationDate = creationDate;
        this.realHero = realHero;
        this.hasToothpick = hasToothpick;
        this.impactSpeed = impactSpeed;
        this.minutesOfWaiting = minutesOfWaiting;
        this.weaponType = weaponType;
        this.mood = mood;
        this.car = car;
    }

    public String showMinutesOfWaiting() {
        return "---" + "\n" + minutesOfWaiting + "\n";
    }

    @Override
    public String toString() {
        return "---" + "\n" +
                "id: " + id + "\n" +
                "name: " + name + "\n" +
                "coordinates: " + coordinates.toString() + "\n" +
                "creationDate: " + creationDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + "\n" +
                "realHero: " + realHero + "\n" +
                "hasToothpick: " + hasToothpick + "\n" +
                "impactSpeed: " + impactSpeed + "\n" +
                "minutesOfWaiting: " + minutesOfWaiting + "\n" +
                "weaponType: " + weaponType + "\n" +
                "mood: " + mood + "\n" +
                "car: " + (car != null ? car.toString() : "нет машины");
    }


    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public Boolean getRealHero() {
        return realHero;
    }

    public Boolean getHasToothpick() {
        return hasToothpick;
    }

    public Integer getImpactSpeed() {
        return impactSpeed;
    }

    public Integer getMinutesOfWaiting() {
        return minutesOfWaiting;
    }

    public WeaponType getWeaponType() {
        return weaponType;
    }

    public Mood getMood() {
        return mood;
    }

    public Car getCar() {
        return car;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRealHero(Boolean realHero) {
        this.realHero = realHero;
    }

    public void setMood(Mood mood) {
        this.mood = mood;
    }

    public void setWeaponType(WeaponType weaponType) {
        this.weaponType = weaponType;
    }

    public void setImpactSpeed(Integer impactSpeed) {
        this.impactSpeed = impactSpeed;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public void setHasToothpick(Boolean hasToothpick) {
        this.hasToothpick = hasToothpick;
    }

    public void setCreationDate(String creationDate) {
        this.creationDate = LocalDate.parse(creationDate, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    public void setMinutesOfWaiting(Integer minutesOfWaiting) {
        this.minutesOfWaiting = minutesOfWaiting;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    @Override
    public int compareTo(HumanBeing other) {
        return this.impactSpeed.compareTo(other.impactSpeed);
    }

}
