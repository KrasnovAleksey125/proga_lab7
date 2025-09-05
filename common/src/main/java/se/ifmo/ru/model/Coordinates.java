package se.ifmo.ru.model;

import java.io.Serial;
import java.io.Serializable;

public class Coordinates implements Comparable<Coordinates>, Serializable {
    private Integer x; //Поле не может быть null
    private Double y; //Поле не может быть null

    public Coordinates(Integer x, Double y) {
        this.x = x;
        this.y = y;
    }

    public Integer getX(){
        return x;
    }

    public Double getY(){
        return y;
    }

    @Override
    public String toString(){
        return "x: " + this.x + ", y: " + this.y;
    }

    @Override
    public int compareTo(Coordinates other) {
        int xComparison = this.x.compareTo(other.x);
        if (xComparison != 0) {
            return xComparison;
        }
        return this.y.compareTo(other.y);
    }
}
