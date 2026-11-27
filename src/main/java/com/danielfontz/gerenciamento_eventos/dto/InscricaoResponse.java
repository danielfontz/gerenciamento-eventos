package com.danielfontz.gerenciamento_eventos.dto;

import com.danielfontz.gerenciamento_eventos.model.Inscricao;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.EntityModel;

import java.time.LocalDateTime;

@Schema(description = "Representação de uma inscrição retornada pela API")
public record InscricaoResponse(

        @Schema(description = "Identificador único da inscrição", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(description = "Data/hora da inscrição", example = "2027-01-15T10:00:00")
        LocalDateTime dataInscricao,

        @Schema(description = "Status da inscrição", example = "ATIVA")
        String status,

        @Schema(description = "Evento associado (com links HATEOAS)")
        EntityModel<EventoResponse> evento,

        @Schema(description = "Participante associado (com links HATEOAS)")
        EntityModel<ParticipanteResponse> participante
) {
    public static InscricaoResponse from(Inscricao inscricao) {
        EntityModel<EventoResponse> eventoModel = inscricao.getEvento() != null
                ? EntityModel.of(EventoResponse.from(inscricao.getEvento()))
                : null;
        EntityModel<ParticipanteResponse> participanteModel = inscricao.getParticipante() != null
                ? EntityModel.of(ParticipanteResponse.from(inscricao.getParticipante()))
                : null;

        return new InscricaoResponse(
                inscricao.getId(),
                inscricao.getDataInscricao(),
                inscricao.getStatus(),
                eventoModel,
                participanteModel
        );
    }
}
