package com.danielfontz.gerenciamento_eventos.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Metadados globais da documentação OpenAPI/Swagger.
 * Os grupos de versão (1.1.0 e 2.0) ficam isolados em OpenApiVersionGroups.
 */
@Configuration
public class OpenApiConfig {

    public static final String API_KEY_SCHEME = "ApiKeyAuth";

    @Bean
    public OpenAPI gerenciamentoEventosOpenAPI() {

        Info info = new Info()
                .title("API de Gerenciamento de Eventos")
                .version("2.0.0")
                .description("""
                        ## Visão Geral
                        
                        API RESTful para gerenciamento de eventos, locais, palestrantes, 
                        participantes e inscrições.
                        
                        ## Recursos Avançados
                        
                        - **Autenticação (`X-API-Key`):** operações `POST`, `PUT` e `DELETE` exigem chave válida (clique em **Authorize**). Chaves padrão: `dev-admin-key-2026` (`ADMIN`) e `dev-user-key-2026` (`USER`).
                        - **Idempotência (`X-Idempotency-Key`):** envie uma chave única em requisições `POST` para evitar duplicidade acidental.
                        - **Rate Limiting:** limite por cliente/IP com headers `X-RateLimit-Limit`, `X-RateLimit-Remaining`, `X-RateLimit-Reset` e `Retry-After` (HTTP 429).
                        - **Versionamento (`X-API-Version`):** suporte às versões `1` (1.1.0) e `2` (2.0) em `GET /eventos` e `GET /eventos/{id}`.
                        - **CORS, HATEOAS & Paginação:** origens configuradas, links navegáveis em recursos e relacionamentos, e limite seguro de página.
                        """)
                .contact(new Contact()
                        .name("Daniel David Fuentes")
                        .email("danielfontz056@gmail.com")
                        .url("https://github.com/danielfontz"))
                .license(new License()
                        .name("MIT License")
                        .url("https://opensource.org/licenses/MIT"));

        List<Server> servers = List.of(
                new Server()
                        .url("/")
                        .description("Servidor Atual")
        );

        List<Tag> tags = List.of(
                new Tag().name("Chaves de API").description("Geração e gerenciamento de chaves de API (X-API-Key)"),
                new Tag().name("Eventos").description("Gerenciamento de eventos (suporta X-API-Version 1 e 2)"),
                new Tag().name("Locais").description("Gerenciamento de locais"),
                new Tag().name("Palestrantes").description("Gerenciamento de palestrantes"),
                new Tag().name("Participantes").description("Gerenciamento de participantes"),
                new Tag().name("Inscrições").description("Gerenciamento de inscrições")
        );

        ExternalDocumentation externalDocs = new ExternalDocumentation()
                .description("Repositório do projeto")
                .url("https://github.com/danielfontz/gerenciamento-eventos");

        SecurityScheme apiKeyScheme = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name(WebConfig.API_KEY_HEADER)
                .description("Chave de API para operações de escrita (ex: dev-admin-key-2026)");

        return new OpenAPI()
                .info(info)
                .servers(servers)
                .tags(tags)
                .externalDocs(externalDocs)
                .components(new Components().addSecuritySchemes(API_KEY_SCHEME, apiKeyScheme));
    }
}
