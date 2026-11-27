package com.danielfontz.gerenciamento_eventos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados necessários para criar ou atualizar um palestrante")
public record PalestranteRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        @Schema(description = "Nome completo do palestrante", example = "Diego Lima", requiredMode = Schema.RequiredMode.REQUIRED)
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Schema(description = "E-mail único do palestrante", example = "diego@exemplo.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,

        @Size(max = 100, message = "A especialidade deve ter no máximo 100 caracteres")
        @Schema(description = "Área de especialidade (opcional)", example = "Kotlin")
        String especialidade
) {
}
