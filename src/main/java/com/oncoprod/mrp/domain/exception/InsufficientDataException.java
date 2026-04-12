package com.oncoprod.mrp.domain.exception;

public class InsufficientDataException extends MrpExecutionException {
    public InsufficientDataException(String message) {
        super("Insufficient data: " + message);
    }
}
