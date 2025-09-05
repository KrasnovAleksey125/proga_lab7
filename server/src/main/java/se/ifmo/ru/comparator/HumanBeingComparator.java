package se.ifmo.ru.comparator;

import se.ifmo.ru.model.HumanBeing;

import java.util.Comparator;

public class HumanBeingComparator implements Comparator<HumanBeing> {
    @Override
    public int compare(HumanBeing h1, HumanBeing h2) {
        return Comparator
                .comparing(HumanBeing::getImpactSpeed, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(HumanBeing::getName, Comparator.nullsLast(String::compareTo))
                .thenComparing(HumanBeing::getWeaponType, Comparator.nullsLast(Enum::compareTo))
                .compare(h1, h2);
    }
}
