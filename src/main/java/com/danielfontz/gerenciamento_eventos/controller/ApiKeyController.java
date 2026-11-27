package com.danielfontz.gerenciamento_eventos.controller;

import com.danielfontz.gerenciamento_eventos.config.WebConfig;
import com.danielfontz.gerenciamento_eventos.dto.ApiError;
import com.danielfontz.gerenciamento_eventos.dto.ApiKeyRequest;
import com.danielfontz.gerenciamento_eventos.dto.ApiKeyResponse;
import com.danielfontz.gerenciamento_eventos.service.ApiKeyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api-keys")
@Tag(name = "Chaves de API", description = "Geração e gerenciamento de chaves de API (X-API-Key)")
public class ApiKeyController {

    private final ApiKeyService service;

    public ApiKeyController(ApiKeyService service) {
        this.service = service;
    }

    @Operation(
            summary = "Lista todas as chaves de API cadastradas",
            description = "Retorna todas as chaves de API (ativas e revogadas) com seus respectivos níveis de acesso."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de chaves retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>> listar() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @Operation(
            summary = "Gera uma nova chave de API",
            description = """
            Cria uma nova chave de API para autenticação via cabeçalho `X-API-Key`.
            
            **Níveis de acesso:**
            - `USER`: permite operações `POST` e `PUT`.
            - `ADMIN`: permite operações `POST`, `PUT` e `DELETE`.
            """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Chave de API gerada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<ApiKeyResponse> gerar(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados para geração da chave",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiKeyRequest.class),
                            examples = @ExampleObject(
                                    name = "Gerar chave ADMIN",
                                    value = """
                                {
                                  "proprietario": "Aplicação Mobile",
                                  "nivelAcesso": "ADMIN"
                                }
                                """
                            )
                    )
            )
            @RequestBody @Valid ApiKeyRequest request) {
        ApiKeyResponse criada = service.gerarChave(request.proprietario(), request.nivelAcesso());
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @Operation(
            summary = "Revoga uma chave de API",
            description = "Desativa a chave de API informada pelo ID para que não possa mais autenticar requisições."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Chave revogada com sucesso", content = @Content),
            @ApiResponse(responseCode = "404", description = "Chave não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> revogar(@PathVariable Long id) {
        service.revogarChave(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Valida uma chave de API (Login)",
            description = "Verifica se a chave informada no cabeçalho `X-API-Key` é válida e ativa."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Chave válida"),
            @ApiResponse(responseCode = "401", description = "Chave ausente, inválida ou revogada",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/validar")
    public ResponseEntity<ApiKeyResponse> validar(
            @RequestHeader(value = WebConfig.API_KEY_HEADER, required = false) String chave) {
        return ResponseEntity.ok(service.validarChaveOuFalhar(chave));
    }
}
