package com.danielfontz.gerenciamento_eventos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados necessários para criar ou atualizar um local")
public record LocalRequest(

        @NotBlank(message = "O nome do local é obrigatório")
        @Size(max = 100, message = "O nome do local deve ter no máximo 100 caracteres")
        @Schema(description = "Nome único do local", example = "Teatro Municipal", requiredMode = Schema.RequiredMode.REQUIRED)
        String nome,

        @NotBlank(message = "O endereço é obrigatório")
        @Size(max = 200, message = "O endereço deve ter no máximo 200 caracteres")
        @Schema(description = "Endereço completo do local", example = "Praça Ramos de Azevedo, s/n", requiredMode = Schema.RequiredMode.REQUIRED)
        String endereco,

        @NotBlank(message = "A cidade é obrigatória")
        @Size(max = 80, message = "A cidade deve ter no máximo 80 caracteres")
        @Schema(description = "Cidade onde o local está situado", example = "São Paulo", requiredMode = Schema.RequiredMode.REQUIRED)
        String cidade
) {
}
