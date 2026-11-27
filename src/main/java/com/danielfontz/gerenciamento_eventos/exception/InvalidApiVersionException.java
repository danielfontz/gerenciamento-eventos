package com.danielfontz.gerenciamento_eventos.exception;

public class InvalidApiVersionException extends RuntimeException {
    public InvalidApiVersionException(String message) {
        super(message);
    }
}
