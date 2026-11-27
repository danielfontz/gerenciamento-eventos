package com.danielfontz.gerenciamento_eventos.dto;

import com.danielfontz.gerenciamento_eventos.model.Participante;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representação de um participante retornada pela API")
public record ParticipanteResponse(

        @Schema(description = "Identificador único do participante", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(description = "Nome do participante", example = "João Souza")
        String nome,

        @Schema(description = "E-mail do participante", example = "joao@exemplo.com")
        String email,

        @Schema(description = "Telefone do participante", example = "(11) 99999-0000")
        String telefone
) {
    public static ParticipanteResponse from(Participante p) {
        return new ParticipanteResponse(p.getId(), p.getNome(), p.getEmail(), p.getTelefone());
    }
}
