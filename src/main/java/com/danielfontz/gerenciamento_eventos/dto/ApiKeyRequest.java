package com.danielfontz.gerenciamento_eventos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para geração de uma nova chave de API.
 */
@Schema(description = "Dados necessários para gerar uma nova chave de API")
public record ApiKeyRequest(

        @NotBlank(message = "O nome do proprietário é obrigatório")
        @Size(max = 100, message = "O nome do proprietário deve ter no máximo 100 caracteres")
        @Schema(description = "Nome da aplicação ou responsável pela chave", example = "Aplicação Mobile", requiredMode = Schema.RequiredMode.REQUIRED)
        String proprietario,

        @Schema(description = "Nível de acesso da chave: USER (POST/PUT) ou ADMIN (POST/PUT/DELETE)", example = "ADMIN", defaultValue = "USER")
        String nivelAcesso
) {
}
