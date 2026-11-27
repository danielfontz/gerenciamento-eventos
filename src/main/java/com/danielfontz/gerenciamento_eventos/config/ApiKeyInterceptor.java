package com.danielfontz.gerenciamento_eventos.config;

import com.danielfontz.gerenciamento_eventos.exception.ForbiddenException;
import com.danielfontz.gerenciamento_eventos.exception.UnauthorizedException;
import com.danielfontz.gerenciamento_eventos.model.ApiKey;
import com.danielfontz.gerenciamento_eventos.service.ApiKeyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor de autenticação por Chave de API (X-API-Key).
 * - Libera requisições OPTIONS (CORS preflight) e leituras GET públicas.
 * - Exige X-API-Key válida para operações de escrita (POST, PUT, DELETE).
 * - Exige nível ADMIN para operações DELETE.
 */
@Component
public class ApiKeyInterceptor implements HandlerInterceptor {

    public static final String API_KEY_ATTRIBUTE = "eventos.apiKey";

    private final ApiKeyService apiKeyService;

    public ApiKeyInterceptor(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        if ("OPTIONS".equalsIgnoreCase(method) || "GET".equalsIgnoreCase(method)) {
            return true;
        }

        String headerKey = request.getHeader(WebConfig.API_KEY_HEADER);
        ApiKey apiKey = apiKeyService.validarChave(headerKey)
                .orElseThrow(() -> new UnauthorizedException(
                        "Chave de API ausente ou inválida. Informe uma chave válida no cabeçalho "
                                + WebConfig.API_KEY_HEADER + " (gere uma em POST /api-keys)."));

        if ("DELETE".equalsIgnoreCase(method) && !"ADMIN".equalsIgnoreCase(apiKey.getNivelAcesso())) {
            throw new ForbiddenException(
                    "Acesso negado. Operações DELETE exigem uma chave de API com nível ADMIN.");
        }

        request.setAttribute(API_KEY_ATTRIBUTE, apiKey.getChave());
        return true;
    }
}
