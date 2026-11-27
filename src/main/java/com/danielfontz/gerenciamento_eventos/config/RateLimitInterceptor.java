package com.danielfontz.gerenciamento_eventos.config;

import com.danielfontz.gerenciamento_eventos.exception.TooManyRequestsException;
import com.danielfontz.gerenciamento_eventos.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor de limitação de taxa (Rate Limiting).
 * Identifica o cliente pela chave de API (se presente) ou pelo endereço IP.
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimitService rateLimitService;

    public RateLimitInterceptor(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // Valida a versão da API se o cabeçalho foi enviado
        ApiVersionSupport.majorVersion(request);

        String clientKey = resolveClientKey(request);
        RateLimitService.RateLimitResult result = rateLimitService.tryConsume(clientKey);

        response.setHeader("X-RateLimit-Limit", String.valueOf(result.limit()));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(result.remaining()));
        response.setHeader("X-RateLimit-Reset", String.valueOf(result.resetEpochSeconds()));

        if (!result.allowed()) {
            throw new TooManyRequestsException(
                    String.format("Limite de %d requisições por minuto excedido. Tente novamente em %d segundos.",
                            result.limit(), result.retryAfterSeconds()),
                    result.retryAfterSeconds()
            );
        }

        return true;
    }

    private String resolveClientKey(HttpServletRequest request) {
        Object validatedKey = request.getAttribute(ApiKeyInterceptor.API_KEY_ATTRIBUTE);
        if (validatedKey instanceof String key && !key.isBlank()) {
            return "key:" + key;
        }
        String headerKey = request.getHeader(WebConfig.API_KEY_HEADER);
        if (headerKey != null && !headerKey.isBlank()) {
            return "key:" + headerKey;
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return "ip:" + forwarded.split(",")[0].trim();
        }
        return "ip:" + request.getRemoteAddr();
    }
}
