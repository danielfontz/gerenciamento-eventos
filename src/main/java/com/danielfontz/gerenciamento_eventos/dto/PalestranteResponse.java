package com.danielfontz.gerenciamento_eventos.dto;

import com.danielfontz.gerenciamento_eventos.model.Evento;
import com.danielfontz.gerenciamento_eventos.model.Palestrante;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representação de um palestrante retornada pela API")
public record PalestranteResponse(

        @Schema(description = "Identificador único do palestrante", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(description = "Nome do palestrante", example = "Ana Silva")
        String nome,

        @Schema(description = "E-mail do palestrante", example = "ana@exemplo.com")
        String email,

        @Schema(description = "Área de especialidade", example = "Java")
        String especialidade,

        @JsonIgnore
        List<Long> eventoIds
) {
    public static PalestranteResponse from(Palestrante p) {
        List<Long> ids = p.getEventos() == null ? List.of() :
                p.getEventos().stream().map(Evento::getId).filter(id -> id != null).toList();
        return new PalestranteResponse(p.getId(), p.getNome(), p.getEmail(), p.getEspecialidade(), ids);
    }
}
