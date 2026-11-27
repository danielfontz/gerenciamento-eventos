package com.danielfontz.gerenciamento_eventos.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Serviço responsável pelo controle de taxa de requisições por cliente (chave de API ou IP),
 * com limpeza periódica de janelas expiradas para evitar vazamento de memória.
 */
@Service
public class RateLimitService {

    private static final long WINDOW_MS = 60_000L;

    @Value("${app.rate-limit.requests-per-minute:60}")
    private int maxRequestsPerMinute;

    public record RateLimitResult(boolean allowed, int limit, int remaining, long resetEpochSeconds, long retryAfterSeconds) {}

    private static class ClientWindow {
        final long windowStartMs;
        final AtomicInteger count = new AtomicInteger(0);

        ClientWindow(long windowStartMs) {
            this.windowStartMs = windowStartMs;
        }
    }

    private final Map<String, ClientWindow> clients = new ConcurrentHashMap<>();
    private volatile long lastCleanup = System.currentTimeMillis();

    public RateLimitResult tryConsume(String clientKey) {
        long now = System.currentTimeMillis();
        cleanupExpired(now);

        ClientWindow window = clients.compute(clientKey, (k, existing) -> {
            if (existing == null || (now - existing.windowStartMs) >= WINDOW_MS) {
                return new ClientWindow(now);
            }
            return existing;
        });

        int currentCount = window.count.incrementAndGet();
        long resetEpochSeconds = (window.windowStartMs + WINDOW_MS) / 1000;
        long retryAfterSeconds = Math.max(1, (window.windowStartMs + WINDOW_MS - now) / 1000);
        int remaining = Math.max(0, maxRequestsPerMinute - currentCount);
        boolean allowed = currentCount <= maxRequestsPerMinute;

        return new RateLimitResult(allowed, maxRequestsPerMinute, remaining, resetEpochSeconds, retryAfterSeconds);
    }

    private void cleanupExpired(long now) {
        if (now - lastCleanup < WINDOW_MS) {
            return;
        }
        lastCleanup = now;
        clients.values().removeIf(w -> (now - w.windowStartMs) >= WINDOW_MS);
    }
}
