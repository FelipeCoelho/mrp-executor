package com.oncoprod.mrp.domain.exception;

public class MrpExecutionException extends RuntimeException {
    public MrpExecutionException(String message) {
        super(message);
    }

    public MrpExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
