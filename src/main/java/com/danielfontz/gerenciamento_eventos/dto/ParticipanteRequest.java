package com.danielfontz.gerenciamento_eventos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados necessários para criar ou atualizar um participante")
public record ParticipanteRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        @Schema(description = "Nome completo do participante", example = "Fernanda Alves", requiredMode = Schema.RequiredMode.REQUIRED)
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Schema(description = "E-mail único do participante", example = "fernanda@exemplo.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,

        @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres")
        @Schema(description = "Telefone para contato (opcional)", example = "(51) 95555-4444")
        String telefone
) {
}
