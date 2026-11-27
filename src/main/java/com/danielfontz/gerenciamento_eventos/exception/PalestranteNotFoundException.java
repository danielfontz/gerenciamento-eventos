package com.danielfontz.gerenciamento_eventos.exception;

public class PalestranteNotFoundException extends ResourceNotFoundException {
    public PalestranteNotFoundException(Long id) {
        super("Não foi possível encontrar o palestrante com id " + id);
    }
}
