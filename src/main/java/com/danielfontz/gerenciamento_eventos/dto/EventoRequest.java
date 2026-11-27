package com.danielfontz.gerenciamento_eventos.dto;

import com.danielfontz.gerenciamento_eventos.model.StatusEvento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Set;

@Schema(description = "Dados necessários para criar ou atualizar um evento")
public record EventoRequest(

        @NotBlank(message = "O título é obrigatório")
        @Schema(description = "Título do evento", example = "DevOps Day", requiredMode = Schema.RequiredMode.REQUIRED)
        String titulo,

        @NotNull(message = "A data é obrigatória")
        @FutureOrPresent(message = "A data deve ser hoje ou no futuro")
        @Schema(description = "Data do evento (hoje ou futura)", example = "2027-06-15", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate data,

        @NotNull(message = "O status é obrigatório")
        @Schema(description = "Status do evento", example = "PLANEJADO", requiredMode = Schema.RequiredMode.REQUIRED)
        StatusEvento status,

        @Valid
        @Schema(description = "Local associado ao evento (opcional, informe apenas o id)")
        IdRef local,

        @Schema(description = "Lista de palestrantes associados (opcional, informe apenas os ids)")
        Set<@Valid IdRef> palestrantes
) {
}
