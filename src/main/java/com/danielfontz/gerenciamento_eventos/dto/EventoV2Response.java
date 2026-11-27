package com.danielfontz.gerenciamento_eventos.dto;

import com.danielfontz.gerenciamento_eventos.model.Evento;
import com.danielfontz.gerenciamento_eventos.model.StatusEvento;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.EntityModel;

import java.time.LocalDate;
import java.util.List;

/**
 * Representação da versão 2 (X-API-Version: 2) de Evento,
 * adicionando metadados de versão, contadores e resumo consolidado.
 */
@Schema(description = "Representação enriquecida de um evento na versão 2.0 (X-API-Version: 2)")
public record EventoV2Response(

        @Schema(description = "Versão da API", example = "2")
        String apiVersion,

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
        List<EntityModel<PalestranteResponse>> palestrantes,

        @Schema(description = "Quantidade total de palestrantes vinculados", example = "2")
        int totalPalestrantes,

        @Schema(description = "Quantidade total de inscrições registradas", example = "2")
        int totalInscricoes,

        @Schema(description = "Resumo legível do evento", example = "Workshop de Spring Boot (2027-06-15) — São Paulo")
        String resumo
) {
    public static EventoV2Response from(Evento evento) {
        EventoResponse base = EventoResponse.from(evento);
        int totPal = evento.getPalestrantes() != null ? evento.getPalestrantes().size() : 0;
        int totIns = evento.getInscricoes() != null ? evento.getInscricoes().size() : 0;
        String cidade = (evento.getLocal() != null && evento.getLocal().getCidade() != null)
                ? evento.getLocal().getCidade()
                : "Local a definir";
        String resumo = String.format("%s (%s) — %s", evento.getTitulo(), evento.getData(), cidade);

        return new EventoV2Response(
                "2",
                base.id(),
                base.titulo(),
                base.data(),
                base.status(),
                base.local(),
                base.palestrantes(),
                totPal,
                totIns,
                resumo
        );
    }
}
