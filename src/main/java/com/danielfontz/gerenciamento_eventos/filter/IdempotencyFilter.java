package com.danielfontz.gerenciamento_eventos.filter;

import com.danielfontz.gerenciamento_eventos.config.WebConfig;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Garante idempotência em requisições POST que enviam o cabeçalho X-Idempotency-Key.
 * - Mesma chave + mesmo corpo: reaproveita a resposta original (X-Idempotency-Replayed: true).
 * - Mesma chave + corpo diferente: retorna 422 Unprocessable Entity no formato ApiError.
 */
@Component
@Order(1)
public class IdempotencyFilter extends OncePerRequestFilter {

    private static final long TTL_MS = 24 * 60 * 60 * 1000L;
    private static final long CLEANUP_INTERVAL_MS = 60_000L;
    private static final int MAX_KEY_LENGTH = 255;

    private record CachedResponse(
            String requestBodyHash,
            int status,
            String contentType,
            String location,
            byte[] body,
            long createdAt
    ) {}

    private final Map<String, CachedResponse> cache = new ConcurrentHashMap<>();
    private volatile long lastCleanup = System.currentTimeMillis();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String idempotencyKey = request.getHeader(WebConfig.IDEMPOTENCY_KEY_HEADER);
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        String normalizedKey = idempotencyKey.trim();
        if (normalizedKey.length() > MAX_KEY_LENGTH) {
            writeApiError(response, HttpStatus.BAD_REQUEST,
                    "O cabeçalho " + WebConfig.IDEMPOTENCY_KEY_HEADER + " deve ter no máximo " + MAX_KEY_LENGTH + " caracteres.",
                    request.getRequestURI());
            return;
        }

        cleanupExpired();

        CachedBodyRequestWrapper cachedRequest = new CachedBodyRequestWrapper(request);
        String bodyHash = sha256(cachedRequest.getCachedBody());
        String compositeKey = request.getRequestURI() + "::" + normalizedKey;

        CachedResponse cached = cache.get(compositeKey);
        if (cached != null && (System.currentTimeMillis() - cached.createdAt()) < TTL_MS) {
            if (!cached.requestBodyHash().equals(bodyHash)) {
                writeApiError(response, HttpStatus.UNPROCESSABLE_CONTENT,
                        "A chave de idempotência informada já foi usada com um corpo de requisição diferente. Use uma chave nova para uma nova operação.",
                        request.getRequestURI());
                return;
            }

            response.setStatus(cached.status());
            if (cached.contentType() != null) {
                response.setContentType(cached.contentType());
            }
            if (cached.location() != null) {
                response.setHeader("Location", cached.location());
            }
            response.setHeader(WebConfig.IDEMPOTENCY_KEY_HEADER, normalizedKey);
            response.setHeader("X-Idempotency-Replayed", "true");
            response.getOutputStream().write(cached.body());
            return;
        }

        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
        filterChain.doFilter(cachedRequest, wrappedResponse);

        int status = wrappedResponse.getStatus();
        byte[] body = wrappedResponse.getContentAsByteArray();

        if (status >= 200 && status < 300) {
            cache.put(compositeKey, new CachedResponse(
                    bodyHash,
                    status,
                    wrappedResponse.getContentType(),
                    wrappedResponse.getHeader("Location"),
                    body,
                    System.currentTimeMillis()
            ));
            wrappedResponse.setHeader(WebConfig.IDEMPOTENCY_KEY_HEADER, normalizedKey);
            wrappedResponse.setHeader("X-Idempotency-Replayed", "false");
        }

        wrappedResponse.copyBodyToResponse();
    }

    private void cleanupExpired() {
        long now = System.currentTimeMillis();
        if (now - lastCleanup < CLEANUP_INTERVAL_MS) {
            return;
        }
        lastCleanup = now;
        cache.values().removeIf(entry -> (now - entry.createdAt()) >= TTL_MS);
    }

    private void writeApiError(HttpServletResponse response, HttpStatus status, String message, String path) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json;charset=UTF-8");
        String json = String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\"}",
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS),
                status.value(),
                status.name(),
                message.replace("\"", "\\\""),
                path
        );
        response.getWriter().write(json);
    }

    private String sha256(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 não disponível", e);
        }
    }

    /**
     * Wrapper leve para permitir leitura repetida do corpo da requisição POST (hash + @RequestBody).
     */
    private static class CachedBodyRequestWrapper extends HttpServletRequestWrapper {
        private final byte[] cachedBody;

        CachedBodyRequestWrapper(HttpServletRequest request) throws IOException {
            super(request);
            this.cachedBody = request.getInputStream().readAllBytes();
        }

        byte[] getCachedBody() {
            return cachedBody;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream bais = new ByteArrayInputStream(cachedBody);
            return new ServletInputStream() {
                @Override
                public boolean isFinished() { return bais.available() == 0; }
                @Override
                public boolean isReady() { return true; }
                @Override
                public void setReadListener(ReadListener readListener) {}
                @Override
                public int read() { return bais.read(); }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }
    }
}
