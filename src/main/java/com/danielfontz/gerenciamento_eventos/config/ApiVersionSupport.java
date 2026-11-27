package com.danielfontz.gerenciamento_eventos.config;

import com.danielfontz.gerenciamento_eventos.exception.InvalidApiVersionException;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Utilitário central para interpretar e validar o cabeçalho X-API-Version.
 * Aceita formatos como "1", "1.1.0", "2", "2.0" ou "v2".
 */
public final class ApiVersionSupport {

    private ApiVersionSupport() {}

    public static int majorVersion(HttpServletRequest request) {
        String header = request.getHeader(WebConfig.API_VERSION_HEADER);
        if (header == null || header.isBlank()) {
            return Integer.parseInt(WebConfig.DEFAULT_API_VERSION);
        }
        int major = parseMajor(header);
        if (major != 1 && major != 2) {
            throw new InvalidApiVersionException(
                    "Versão de API não suportada: '" + header + "'. Use 1 (1.1.0) ou 2 (2.0).");
        }
        return major;
    }

    public static boolean isSecuredVersion(HttpServletRequest request) {
        return majorVersion(request) >= WebConfig.FIRST_SECURED_VERSION;
    }

    static int parseMajor(String version) {
        String text = version.trim();
        int start = 0;
        while (start < text.length() && !Character.isDigit(text.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < text.length() && Character.isDigit(text.charAt(end))) {
            end++;
        }
        if (start == end) {
            throw new InvalidApiVersionException(
                    "Cabeçalho " + WebConfig.API_VERSION_HEADER + " inválido: '" + version + "'.");
        }
        return Integer.parseInt(text.substring(start, end));
    }
}
