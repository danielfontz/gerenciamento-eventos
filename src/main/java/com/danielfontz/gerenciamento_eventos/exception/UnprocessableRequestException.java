package com.danielfontz.gerenciamento_eventos.exception;

public class UnprocessableRequestException extends RuntimeException {
    public UnprocessableRequestException(String message) {
        super(message);
    }
}
