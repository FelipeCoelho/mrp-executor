package com.oncoprod.mrp.domain.exception;

public class InvalidParameterException extends MrpExecutionException {
    public InvalidParameterException(String message) {
        super("Invalid parameter: " + message);
    }
}
