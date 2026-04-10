package com.mrp.executor.application.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
    String message,
    int status,
    LocalDateTime timestamp,
    List<String> errors
) {
    public ErrorResponse(String message, int status) {
        this(message, status, LocalDateTime.now(), List.of());
    }

    public ErrorResponse(String message, int status, List<String> errors) {
        this(message, status, LocalDateTime.now(), errors);
    }
}
