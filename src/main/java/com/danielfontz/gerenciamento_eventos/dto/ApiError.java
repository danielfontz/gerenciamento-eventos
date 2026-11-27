package com.danielfontz.gerenciamento_eventos.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Estrutura padronizada para respostas de erro da API.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Schema(description = "Estrutura padronizada para retorno de erros da API")
public record ApiError(

        @Schema(description = "Momento exato em que o erro ocorreu")
        LocalDateTime timestamp,

        @Schema(description = "Código de status HTTP")
        int status,

        @Schema(description = "Nome descritivo do status HTTP")
        String error,

        @Schema(description = "Mensagem explicativa detalhada do erro")
        String message,

        @Schema(description = "Caminho da rota onde o erro ocorreu")
        String path,

        @Schema(description = "Lista de detalhes de validação (presente apenas em erros 400 de validação)")
        List<String> errors
) {
    public ApiError(LocalDateTime timestamp, int status, String error, String message, String path) {
        this(timestamp, status, error, message, path, List.of());
    }
}
