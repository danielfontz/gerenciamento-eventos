package com.danielfontz.gerenciamento_eventos.dto;

import com.danielfontz.gerenciamento_eventos.model.Local;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representação de um local retornada pela API")
public record LocalResponse(

        @Schema(description = "Identificador único do local", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(description = "Nome do local", example = "Centro de Convenções")
        String nome,

        @Schema(description = "Endereço do local", example = "Av. Paulista, 1000")
        String endereco,

        @Schema(description = "Cidade do local", example = "São Paulo")
        String cidade,

        @JsonIgnore
        Long eventoId
) {
    public static LocalResponse from(Local local) {
        Long evId = local.getEvento() != null ? local.getEvento().getId() : null;
        return new LocalResponse(local.getId(), local.getNome(), local.getEndereco(), local.getCidade(), evId);
    }
}
