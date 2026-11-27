package com.danielfontz.gerenciamento_eventos.config;

import com.danielfontz.gerenciamento_eventos.controller.EventoController;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.headers.Header;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Define os grupos de versão exibidos no seletor "Select a definition" do Swagger UI:
 * - Versão 1.1.0: documentação original da v1.1.0.
 * - Versão 2.0: documentação completa no formato de referência de API (estilo Scryfall),
 *   com exemplos exatos de erro por código HTTP e rota (sem divergências entre código e exemplo).
 */
@Configuration
public class OpenApiVersionGroups {

    private static final String SAMPLE_TIMESTAMP = "2026-11-26T22:00:00";

    private static final Set<String> ERROR_CODES = Set.of("400", "401", "403", "404", "409", "422", "429");

    private static final String V1_DESCRIPTION = """
            ## Visão Geral
            
            API RESTful para gerenciamento de eventos, locais, palestrantes, 
            participantes e inscrições.
            
            ## Recursos
            
            - **Eventos** — CRUD + busca por título, status, cidade e período
            - **Locais** — CRUD + busca por cidade, nome e endereço
            - **Palestrantes** — CRUD + busca por nome e especialidade
            - **Participantes** — CRUD + busca por nome
            - **Inscrições** — CRUD + busca por status, evento, participante e período
            
            ## Padrões
            
            - Spring Boot 4.1.1 + Java 27
            - Spring Data JPA + H2
            - HATEOAS (links `self`, `update`, `delete`)
            - Paginação (`page`, `size`, `sort`)
            - Bean Validation
            """;

    private static final String V2_DESCRIPTION = """
            ## Visão Geral
            
            A **API de Gerenciamento de Eventos (v2.0)** oferece uma interface RESTful em **JSON (UTF-8)** para administrar **eventos**, **locais**, **palestrantes**, **participantes**, **inscrições** e **chaves de API**.
            
            Todas as respostas de recursos seguem **HATEOAS** (incluindo `_links` no recurso principal e nos objetos relacionados aninhados) e usam **DTOs** imutáveis desacoplados da camada de persistência.
            
            ---
            
            ## Detalhes do Endpoint e Formatos
            
            | Propriedade | Especificação |
            |---|---|
            | **Formato** | `application/json` e `application/hal+json` (UTF-8) |
            | **Datas** | ISO-8601 (`yyyy-MM-dd` para datas e `yyyy-MM-ddTHH:mm:ss` para data/hora) |
            | **Rotas** | Substantivos no plural: `/eventos`, `/locais`, `/palestrantes`, `/participantes`, `/inscricoes`, `/api-keys` |
            | **Persistência** | H2 em memória pré-populado na inicialização (`LoadDatabase`) |
            
            ---
            
            ## Cabeçalhos (Headers)
            
            ### Cabeçalhos de Requisição
            
            | Cabeçalho | Obrigatório | Descrição |
            |---|---|---|
            | `Content-Type` | Em `POST` e `PUT` | Deve ser `application/json`. |
            | `Accept` | Não | `application/json` ou `application/hal+json`. |
            | `X-API-Version` | Em `GET /eventos` e `GET /eventos/{id}` da v2 | Seleciona a versão da API: `1` (padrão, v1.1.0) ou `2` (v2.0). |
            | `X-API-Key` | **Sim em `POST`, `PUT` e `DELETE`** (exceto `/api-keys`) | Chave de autenticação. Clique em **Authorize** acima para configurar. |
            | `X-Idempotency-Key` | Opcional em `POST` | Chave única (máx. 255 caracteres) para evitar duplicidade acidental. |
            
            ### Cabeçalhos de Resposta
            
            | Cabeçalho | Quando aparece | Descrição |
            |---|---|---|
            | `Location` | `201 Created` | URI do recurso recém-criado. |
            | `X-API-Version` | Endpoints v2 | Confirma a versão processada (`2`). |
            | `X-RateLimit-Limit` | Toda resposta | Limite máximo de requisições por janela de 60 segundos. |
            | `X-RateLimit-Remaining` | Toda resposta | Requisições restantes na janela atual. |
            | `X-RateLimit-Reset` | Toda resposta | Timestamp Unix (segundos) em que a janela é reiniciada. |
            | `Retry-After` | `429 Too Many Requests` | Segundos de espera antes de tentar novamente. |
            | `X-Idempotency-Replayed` | `POST` com chave | `false` na 1ª execução; `true` quando a resposta veio do cache. |
            
            ---
            
            ## Autenticação e Níveis de Acesso (`X-API-Key`)
            
            Operações de leitura (`GET`) são públicas. Operações de escrita (`POST`, `PUT` e `DELETE`) nos recursos de domínio exigem uma chave ativa no cabeçalho `X-API-Key`:
            
            | Nível | Permissões | Chave de Teste Pré-carregada |
            |---|---|---|
            | `USER` | `GET`, `POST` e `PUT` | `dev-user-key-2026` |
            | `ADMIN` | `GET`, `POST`, `PUT` e `DELETE` | `dev-admin-key-2026` |
            
            - Gere novas chaves em `POST /api-keys`, valide em `GET /api-keys/validar` ou revogue em `DELETE /api-keys/{id}`.
            - Chave ausente/inválida retorna **`401 Unauthorized`**; chave `USER` tentando `DELETE` retorna **`403 Forbidden`**.
            
            ---
            
            ## Rate Limiting e Boas Práticas
            
            A API aplica controle de taxa de **60 requisições por minuto** por cliente (identificado por `X-API-Key` ou IP):
            
            - Acompanhe `X-RateLimit-Remaining` e `X-RateLimit-Reset` em cada resposta.
            - Ao atingir o limite, a API responde **`429 Too Many Requests`** com o cabeçalho `Retry-After`. Aguarde o tempo indicado antes de reenviar.
            
            ---
            
            ## Idempotência em `POST`
            
            Envie o cabeçalho `X-Idempotency-Key` (ex.: um UUID) em requisições `POST` para tornar a criação segura contra cliques duplos ou retries de rede:
            
            - **Chave nova:** processa normalmente e armazena a resposta em cache por **24 horas** (`X-Idempotency-Replayed: false`).
            - **Mesma chave + mesmo corpo:** devolve a resposta original (`201`, `Location` e corpo) sem duplicar o registro (`X-Idempotency-Replayed: true`).
            - **Mesma chave + corpo diferente:** retorna **`422 Unprocessable Content`** (verificação por hash SHA-256).
            
            ---
            
            ## Versionamento (`X-API-Version`)
            
            A versão é negociada pelo cabeçalho `X-API-Version` sem alterar as URLs:
            
            - **`X-API-Version: 1`** (ou omitido): retorna o contrato `v1.1.0` (`EventoResponse`).
            - **`X-API-Version: 2`** (ou `2.0`): em `GET /eventos` e `GET /eventos/{id}`, retorna `EventoV2Response` enriquecido com `apiVersion`, `totalPalestrantes`, `totalInscricoes` e `resumo`.
            - Versões desconhecidas retornam **`400 Bad Request`**.
            
            ---
            
            ## Paginação e Listas (`PagedModel`)
            
            Todas as listagens aceitam `page` (inicia em `0`), `size` (padrão `10`, máximo `50`) e `sort` (ex.: `sort=data,asc`), retornando `_embedded`, `_links` (`self`, `first`, `next`, `prev`, `last`) e metadados `page`.
            
            ---
            
            ## Objeto de Erro (`ApiError`)
            
            Todos os erros seguem uma estrutura JSON única:
            
            ```json
            {
              "timestamp": "2026-11-26T22:00:00",
              "status": 404,
              "error": "NOT_FOUND",
              "message": "Não foi possível encontrar o evento com id 999",
              "path": "/eventos/999"
            }
            ```
            """;

    @Bean
    public GroupedOpenApi apiVersion1() {
        return GroupedOpenApi.builder()
                .group("1.1.0")
                .displayName("v1.1.0")
                .pathsToMatch("/eventos/**", "/locais/**", "/palestrantes/**", "/participantes/**", "/inscricoes/**")
                .addOpenApiMethodFilter(method -> !method.getName().endsWith("V2"))
                .addOpenApiCustomizer(this::customizeV1)
                .build();
    }

    @Bean
    public GroupedOpenApi apiVersion2() {
        return GroupedOpenApi.builder()
                .group("2.0")
                .displayName("v2.0")
                .pathsToMatch("/**")
                .addOpenApiMethodFilter(method -> !(
                        method.getDeclaringClass().equals(EventoController.class)
                                && (method.getName().equals("getAllEventos") || method.getName().equals("getEventoById"))
                ))
                .addOpenApiCustomizer(this::customizeV2)
                .build();
    }

    private void customizeV1(OpenAPI openApi) {
        if (openApi.getInfo() != null) {
            openApi.getInfo().setTitle("API de Gerenciamento de Eventos");
            openApi.getInfo().setVersion("1.1.0");
            openApi.getInfo().setDescription(V1_DESCRIPTION);
        }

        openApi.setTags(List.of(
                new Tag().name("Eventos").description("Gerenciamento de eventos"),
                new Tag().name("Locais").description("Gerenciamento de locais"),
                new Tag().name("Palestrantes").description("Gerenciamento de palestrantes"),
                new Tag().name("Participantes").description("Gerenciamento de participantes"),
                new Tag().name("Inscrições").description("Gerenciamento de inscrições")
        ));

        openApi.setSecurity(List.of());
        if (openApi.getComponents() != null && openApi.getComponents().getSecuritySchemes() != null) {
            openApi.getComponents().getSecuritySchemes().remove(OpenApiConfig.API_KEY_SCHEME);
        }

        removeNotFoundFromPosts(openApi);
        standardizeErrorResponses(openApi);
    }

    private void customizeV2(OpenAPI openApi) {
        if (openApi.getInfo() != null) {
            openApi.getInfo().setTitle("API de Gerenciamento de Eventos — v2.0");
            openApi.getInfo().setVersion("2.0.0");
            openApi.getInfo().setDescription(V2_DESCRIPTION);
        }

        if (openApi.getPaths() == null) {
            return;
        }

        for (Map.Entry<String, PathItem> entry : openApi.getPaths().entrySet()) {
            String path = entry.getKey();
            PathItem pathItem = entry.getValue();
            boolean protectedResource = isProtectedResourcePath(path);

            for (Map.Entry<PathItem.HttpMethod, Operation> opEntry : pathItem.readOperationsMap().entrySet()) {
                PathItem.HttpMethod method = opEntry.getKey();
                Operation operation = opEntry.getValue();

                // Rate limit (429 + header Retry-After) vale para todas as rotas monitoradas
                addRateLimitResponse(operation);

                // Autenticação X-API-Key: exigida em POST, PUT e DELETE das rotas de domínio
                if (protectedResource && isWriteMethod(method)) {
                    operation.addSecurityItem(new SecurityRequirement().addList(OpenApiConfig.API_KEY_SCHEME));
                    addErrorResponseIfMissing(operation, "401",
                            "Chave de API ausente, inválida ou revogada (cabeçalho X-API-Key)");
                    if (method == PathItem.HttpMethod.DELETE) {
                        addErrorResponseIfMissing(operation, "403",
                                "Acesso negado. Operações DELETE exigem uma chave de API com nível ADMIN");
                    }
                }

                // Idempotência em POST (sem 404, com header X-Idempotency-Key e resposta 422)
                if (method == PathItem.HttpMethod.POST) {
                    if (operation.getResponses() != null) {
                        operation.getResponses().remove("404");
                    }
                    boolean hasIdem = operation.getParameters() != null && operation.getParameters().stream()
                            .anyMatch(p -> WebConfig.IDEMPOTENCY_KEY_HEADER.equalsIgnoreCase(p.getName()));
                    if (!hasIdem) {
                        operation.addParametersItem(new HeaderParameter()
                                .name(WebConfig.IDEMPOTENCY_KEY_HEADER)
                                .description("Chave de idempotência opcional para evitar processamento duplicado em requisições POST")
                                .required(false)
                                .schema(new StringSchema().example("req-evento-001")));
                    }
                    addErrorResponseIfMissing(operation, "422",
                            "X-Idempotency-Key já utilizada com um corpo de requisição diferente");
                }
            }
        }

        standardizeErrorResponses(openApi);
    }

    private boolean isProtectedResourcePath(String path) {
        return path.startsWith("/eventos")
                || path.startsWith("/locais")
                || path.startsWith("/palestrantes")
                || path.startsWith("/participantes")
                || path.startsWith("/inscricoes");
    }

    private boolean isWriteMethod(PathItem.HttpMethod method) {
        return method == PathItem.HttpMethod.POST
                || method == PathItem.HttpMethod.PUT
                || method == PathItem.HttpMethod.DELETE;
    }

    private void removeNotFoundFromPosts(OpenAPI openApi) {
        if (openApi.getPaths() == null) {
            return;
        }
        for (PathItem pathItem : openApi.getPaths().values()) {
            if (pathItem.getPost() != null && pathItem.getPost().getResponses() != null) {
                pathItem.getPost().getResponses().remove("404");
            }
        }
    }

    private void addErrorResponseIfMissing(Operation operation, String code, String description) {
        ApiResponses responses = operation.getResponses();
        if (responses == null || responses.containsKey(code)) {
            return;
        }
        Schema<?> apiError = new Schema<>().$ref("#/components/schemas/ApiError");
        responses.addApiResponse(code, new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json", new MediaType().schema(apiError))));
    }

    private void addRateLimitResponse(Operation operation) {
        ApiResponses responses = operation.getResponses();
        if (responses == null || responses.containsKey("429")) {
            return;
        }
        Schema<?> apiError = new Schema<>().$ref("#/components/schemas/ApiError");
        ApiResponse response429 = new ApiResponse()
                .description("Limite de requisições excedido (veja o cabeçalho Retry-After)")
                .content(new Content().addMediaType("application/json", new MediaType().schema(apiError)));
        response429.addHeaderObject("Retry-After", new Header()
                .description("Segundos até a liberação de novas requisições")
                .schema(new IntegerSchema().example(45)));
        responses.addApiResponse("429", response429);
    }

    /**
     * Garante que TODA resposta de erro (400, 401, 403, 404, 409, 422, 429)
     * use application/json + schema ApiError + um exemplo exato coerente com
     * o código HTTP, o verbo e a rota — eliminando qualquer divergência no Swagger UI.
     */
    private void standardizeErrorResponses(OpenAPI openApi) {
        if (openApi.getPaths() == null) {
            return;
        }

        for (Map.Entry<String, PathItem> entry : openApi.getPaths().entrySet()) {
            String path = entry.getKey();
            PathItem pathItem = entry.getValue();

            for (Map.Entry<PathItem.HttpMethod, Operation> opEntry : pathItem.readOperationsMap().entrySet()) {
                PathItem.HttpMethod method = opEntry.getKey();
                Operation operation = opEntry.getValue();
                ApiResponses responses = operation.getResponses();
                if (responses == null) {
                    continue;
                }

                for (Map.Entry<String, ApiResponse> respEntry : responses.entrySet()) {
                    String code = respEntry.getKey();
                    if (!ERROR_CODES.contains(code)) {
                        continue;
                    }

                    ApiResponse apiResponse = respEntry.getValue();
                    Map<String, Object> exampleBody = buildErrorExample(code, path, method);

                    Schema<?> apiErrorSchema = new Schema<>().$ref("#/components/schemas/ApiError");
                    MediaType mediaType = new MediaType();
                    mediaType.setSchema(apiErrorSchema);
                    mediaType.setExamples(null);
                    mediaType.setExample(exampleBody);

                    Content content = new Content();
                    content.addMediaType("application/json", mediaType);
                    apiResponse.setContent(content);
                }
            }
        }
    }

    private Map<String, Object> buildErrorExample(String code, String path, PathItem.HttpMethod method) {
        String samplePath = resolveSamplePath(path);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", SAMPLE_TIMESTAMP);

        switch (code) {
            case "400" -> {
                body.put("status", 400);
                body.put("error", "BAD_REQUEST");
                if (method == PathItem.HttpMethod.POST || method == PathItem.HttpMethod.PUT) {
                    body.put("message", "Erro de validação nos dados enviados.");
                    body.put("path", samplePath);
                    body.put("errors", List.of(validationErrorForPath(path)));
                } else {
                    body.put("message", queryErrorForPath(path));
                    body.put("path", samplePath);
                }
            }
            case "401" -> {
                body.put("status", 401);
                body.put("error", "UNAUTHORIZED");
                if (path.startsWith("/api-keys/validar")) {
                    body.put("message", "Chave de API inválida ou revogada.");
                } else {
                    body.put("message", "Chave de API ausente ou inválida. Informe uma chave válida no cabeçalho X-API-Key (gere uma em POST /api-keys).");
                }
                body.put("path", samplePath);
            }
            case "403" -> {
                body.put("status", 403);
                body.put("error", "FORBIDDEN");
                body.put("message", "Acesso negado. Operações DELETE exigem uma chave de API com nível ADMIN.");
                body.put("path", samplePath);
            }
            case "404" -> {
                body.put("status", 404);
                body.put("error", "NOT_FOUND");
                body.put("message", notFoundMessageForPath(path));
                body.put("path", samplePath);
            }
            case "409" -> {
                body.put("status", 409);
                body.put("error", "CONFLICT");
                body.put("message", conflictMessageForPath(path, method));
                body.put("path", samplePath);
            }
            case "422" -> {
                body.put("status", 422);
                body.put("error", "UNPROCESSABLE_CONTENT");
                body.put("message", "A chave de idempotência informada já foi usada com um corpo de requisição diferente. Use uma chave nova para uma nova operação.");
                body.put("path", samplePath);
            }
            case "429" -> {
                body.put("status", 429);
                body.put("error", "TOO_MANY_REQUESTS");
                body.put("message", "Limite de 60 requisições por minuto excedido. Tente novamente em 45 segundos.");
                body.put("path", samplePath);
            }
            default -> {
                body.put("status", Integer.parseInt(code));
                body.put("error", "ERROR");
                body.put("message", "Erro ao processar a requisição.");
                body.put("path", samplePath);
            }
        }
        return body;
    }

    private String resolveSamplePath(String path) {
        return path
                .replace("{id}", "999")
                .replace("{eventoId}", "999")
                .replace("{participanteId}", "999")
                .replace("{status}", "INVALIDO")
                .replace("{cidade}", "SaoPaulo");
    }

    private String validationErrorForPath(String path) {
        if (path.startsWith("/eventos")) return "titulo: O título é obrigatório";
        if (path.startsWith("/locais")) return "nome: O nome do local é obrigatório";
        if (path.startsWith("/palestrantes")) return "email: E-mail inválido";
        if (path.startsWith("/participantes")) return "email: E-mail inválido";
        if (path.startsWith("/inscricoes")) return "status: O status da inscrição é obrigatório";
        if (path.startsWith("/api-keys")) return "proprietario: O nome do proprietário é obrigatório";
        return "campo: Valor inválido";
    }

    private String queryErrorForPath(String path) {
        if (path.contains("/status/{status}")) return "Valor inválido para o parâmetro 'status': INVALIDO";
        if (path.contains("/periodo")) return "Valor inválido para o parâmetro 'inicio': data-invalida";
        if (path.equals("/eventos/buscar")) return "O parâmetro obrigatório 'titulo' não foi informado.";
        if (path.equals("/locais/buscar")) return "O parâmetro obrigatório 'cidade' não foi informado.";
        if (path.equals("/participantes/buscar")) return "O parâmetro obrigatório 'nome' não foi informado.";
        if (path.endsWith("/nome")) return "O parâmetro obrigatório 'nome' não foi informado.";
        if (path.endsWith("/endereco")) return "O parâmetro obrigatório 'endereco' não foi informado.";
        if (path.endsWith("/especialidade")) return "O parâmetro obrigatório 'especialidade' não foi informado.";
        if (path.equals("/inscricoes/status")) return "O parâmetro obrigatório 'status' não foi informado.";
        return "Parâmetro de consulta ou ordenação inválido.";
    }

    private String notFoundMessageForPath(String path) {
        if (path.startsWith("/inscricoes/evento/")) return "Não foi possível encontrar o evento com id 999";
        if (path.startsWith("/inscricoes/participante/")) return "Não foi possível encontrar o participante com id 999";
        if (path.startsWith("/eventos")) return "Não foi possível encontrar o evento com id 999";
        if (path.startsWith("/locais")) return "Não foi possível encontrar o local com id 999";
        if (path.startsWith("/palestrantes")) return "Não foi possível encontrar o palestrante com id 999";
        if (path.startsWith("/participantes")) return "Não foi possível encontrar o participante com id 999";
        if (path.startsWith("/inscricoes")) return "Não foi possível encontrar a inscrição com id 999";
        if (path.startsWith("/api-keys")) return "Chave de API não encontrada com id 999";
        return "Recurso não encontrado com id 999";
    }

    private String conflictMessageForPath(String path, PathItem.HttpMethod method) {
        if (path.startsWith("/eventos")) {
            if (method == PathItem.HttpMethod.PUT) {
                return "O local 'Centro de Convenções' (id 1) já está associado a outro evento";
            }
            return "Já existe um evento com o título 'DevOps Day' na data 2027-06-15";
        }
        if (path.startsWith("/locais")) return "Já existe um local com o nome 'Teatro Municipal'";
        if (path.startsWith("/palestrantes")) return "Já existe um palestrante com o e-mail diego@exemplo.com";
        if (path.startsWith("/participantes")) return "Já existe um participante com o e-mail fernanda@exemplo.com";
        if (path.startsWith("/inscricoes")) return "O participante 2 já está inscrito no evento 2";
        return "Violação de integridade de dados (registro duplicado ou vinculado a outro recurso).";
    }
}
