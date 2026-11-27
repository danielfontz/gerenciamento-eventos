package com.danielfontz.gerenciamento_eventos.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configurações centrais do Spring MVC: constantes de cabeçalhos/versões e registro de interceptors.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    public static final String API_VERSION_HEADER = "X-API-Version";
    public static final String DEFAULT_API_VERSION = "1";
    public static final int FIRST_SECURED_VERSION = 2;

    public static final String API_KEY_HEADER = "X-API-Key";
    public static final String IDEMPOTENCY_KEY_HEADER = "X-Idempotency-Key";

    private final ApiKeyInterceptor apiKeyInterceptor;
    private final RateLimitInterceptor rateLimitInterceptor;

    public WebConfig(ApiKeyInterceptor apiKeyInterceptor, RateLimitInterceptor rateLimitInterceptor) {
        this.apiKeyInterceptor = apiKeyInterceptor;
        this.rateLimitInterceptor = rateLimitInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Ordem: 1) Autenticação por chave de API -> 2) Rate Limit (usa a chave validada ou IP)
        registry.addInterceptor(apiKeyInterceptor)
                .addPathPatterns("/eventos/**", "/locais/**", "/palestrantes/**", "/participantes/**", "/inscricoes/**");

        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/eventos/**", "/locais/**", "/palestrantes/**", "/participantes/**", "/inscricoes/**", "/api-keys/**");
    }
}
