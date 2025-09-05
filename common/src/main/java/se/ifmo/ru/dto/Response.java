package se.ifmo.ru.dto;

import java.io.Serializable;

public record Response(
        String message,
        boolean success
) implements Serializable {
    private static final long serialVersionUID = 1L;
}
