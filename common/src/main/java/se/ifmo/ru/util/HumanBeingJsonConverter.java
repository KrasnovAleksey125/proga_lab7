package se.ifmo.ru.util;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import se.ifmo.ru.model.HumanBeing;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.Date;
import java.util.Map;

public class HumanBeingJsonConverter {
    private final Gson gson;

    public HumanBeingJsonConverter() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Date.class, new DateSerializer())
                .registerTypeAdapter(LocalDate.class, new LocalDateSerializer())
                .setPrettyPrinting()
                .create();
    }

    public String toJson(Map<String, HumanBeing> collection) {
        return gson.toJson(collection);
    }

    public Map<String, HumanBeing> fromJson(String json) {
        Type type = new TypeToken<Map<String, HumanBeing>>() {
        }.getType();
        return gson.fromJson(json, type);
    }
}

