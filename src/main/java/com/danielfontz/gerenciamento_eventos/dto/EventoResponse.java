package com.danielfontz.gerenciamento_eventos.dto;

import com.danielfontz.gerenciamento_eventos.model.Evento;
import com.danielfontz.gerenciamento_eventos.model.StatusEvento;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.EntityModel;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Representação de um evento retornada pela API (v1.1.0)")
public record EventoResponse(

        @Schema(description = "Identificador único do evento", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(description = "Título do evento", example = "Workshop de Spring Boot")
        String titulo,

        @Schema(description = "Data do evento", example = "2027-06-15")
        LocalDate data,

        @Schema(description = "Status do evento", example = "PLANEJADO")
        StatusEvento status,

        @Schema(description = "Local onde o evento ocorre (com links HATEOAS)")
        EntityModel<LocalResponse> local,

        @Schema(description = "Palestrantes confirmados no evento (com links HATEOAS)")
        List<EntityModel<PalestranteResponse>> palestrantes
) {
    public static EventoResponse from(Evento evento) {
        EntityModel<LocalResponse> localModel = evento.getLocal() != null
                ? EntityModel.of(LocalResponse.from(evento.getLocal()))
                : null;

        List<EntityModel<PalestranteResponse>> palestrantesModel = evento.getPalestrantes() == null
                ? List.of()
                : evento.getPalestrantes().stream()
                .map(p -> EntityModel.of(PalestranteResponse.from(p)))
                .toList();

        return new EventoResponse(
                evento.getId(),
                evento.getTitulo(),
                evento.getData(),
                evento.getStatus(),
                localModel,
                palestrantesModel
        );
    }
}
