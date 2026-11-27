package com.danielfontz.gerenciamento_eventos.dto;

import com.danielfontz.gerenciamento_eventos.model.ApiKey;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * DTO de saída com os dados de uma chave de API.
 */
@Schema(description = "Representação de uma chave de API")
public record ApiKeyResponse(

        @Schema(description = "ID da chave", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(description = "Nome do proprietário ou aplicação", example = "Aplicação Mobile")
        String proprietario,

        @Schema(description = "Valor da chave a ser enviado no cabeçalho X-API-Key", example = "dev-admin-key-2026")
        String chave,

        @Schema(description = "Nível de acesso (USER ou ADMIN)", example = "ADMIN")
        String nivelAcesso,

        @Schema(description = "Indica se a chave está ativa", example = "true")
        boolean ativa,

        @Schema(description = "Data/hora de criação da chave")
        LocalDateTime criadaEm
) {
    public static ApiKeyResponse from(ApiKey apiKey) {
        return new ApiKeyResponse(
                apiKey.getId(),
                apiKey.getProprietario(),
                apiKey.getChave(),
                apiKey.getNivelAcesso(),
                apiKey.isAtiva(),
                apiKey.getCriadaEm()
        );
    }
}
