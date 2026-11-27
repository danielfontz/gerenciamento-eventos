package com.danielfontz.gerenciamento_eventos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Dados necessários para criar ou atualizar uma inscrição")
public record InscricaoRequest(

        @Schema(description = "Data/hora da inscrição (opcional no POST; usa a data/hora atual se omitida)", example = "2027-01-15T10:00:00")
        LocalDateTime dataInscricao,

        @NotBlank(message = "O status da inscrição é obrigatório")
        @Size(max = 30, message = "O status deve ter no máximo 30 caracteres")
        @Schema(description = "Status da inscrição (ex: ATIVA, PENDENTE, CANCELADA)", example = "ATIVA", requiredMode = Schema.RequiredMode.REQUIRED)
        String status,

        @NotNull(message = "O evento é obrigatório")
        @Valid
        @Schema(description = "Referência ao evento", requiredMode = Schema.RequiredMode.REQUIRED)
        IdRef evento,

        @NotNull(message = "O participante é obrigatório")
        @Valid
        @Schema(description = "Referência ao participante", requiredMode = Schema.RequiredMode.REQUIRED)
        IdRef participante
) {
}
