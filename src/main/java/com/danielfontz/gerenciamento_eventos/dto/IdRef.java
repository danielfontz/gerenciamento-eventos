package com.danielfontz.gerenciamento_eventos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Referência simples por ID para relacionamentos em requisições JSON (ex: {"id": 1}).
 */
@Schema(description = "Referência a um recurso existente pelo seu ID")
public record IdRef(

        @NotNull(message = "O ID é obrigatório")
        @Positive(message = "O ID deve ser maior que zero")
        @Schema(description = "Identificador numérico do recurso relacionado", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id
) {
}
