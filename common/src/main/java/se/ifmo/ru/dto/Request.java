package se.ifmo.ru.dto;

import java.io.Serializable;

public record Request(
        String commandName,
        Object[] payload,
        String username,
        String password
) implements Serializable {
    private static final long serialVersionUID = 1L;
}
