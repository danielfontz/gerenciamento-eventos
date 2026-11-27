package com.danielfontz.gerenciamento_eventos.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Injeta o tema Tactile (Claro/Escuro) e o botão de alternância no Swagger UI.
 */
@Component
public class SwaggerThemeFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String uri = request.getRequestURI();
        if (uri == null || !uri.contains("/swagger-ui/index.html")) {
            filterChain.doFilter(request, response);
            return;
        }

        ContentCachingResponseWrapper wrapper = new ContentCachingResponseWrapper(response);
        filterChain.doFilter(request, wrapper);

        byte[] content = wrapper.getContentAsByteArray();
        if (content.length == 0) {
            wrapper.copyBodyToResponse();
            return;
        }

        String html = new String(content, StandardCharsets.UTF_8);
        if (html.contains("</head>") && !html.contains("swagger-custom.css")) {
            String cssLink = "<link rel=\"stylesheet\" type=\"text/css\" href=\"/swagger-custom.css\">";
            html = html.replace("</head>", cssLink + "</head>");
        }

        if (html.contains("</body>") && !html.contains("tactile-theme-toggle")) {
            String toggleWidget = """
                <button id="tactile-theme-toggle" type="button" onclick="toggleTactileTheme()" aria-label="Alternar tema">
                    <span class="tactile-icon" id="tactile-theme-icon"></span>
                    <span id="tactile-theme-label">Escuro</span>
                </button>
                <script>
                    (function() {
                        const html = document.documentElement;
                        const saved = localStorage.getItem('swagger-tactile-theme');
                        const preferDark = saved ? saved === 'dark'
                            : (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches);
                        if (preferDark) html.classList.add('dark-mode');
                        updateToggleLabel();
                    })();
                    function updateToggleLabel() {
                        const isDark = document.documentElement.classList.contains('dark-mode');
                        const icon = document.getElementById('tactile-theme-icon');
                        const label = document.getElementById('tactile-theme-label');
                        if (icon) icon.textContent = isDark ? '☀' : '☾';
                        if (label) label.textContent = isDark ? 'Claro' : 'Escuro';
                    }
                    function toggleTactileTheme() {
                        const isDark = document.documentElement.classList.toggle('dark-mode');
                        localStorage.setItem('swagger-tactile-theme', isDark ? 'dark' : 'light');
                        updateToggleLabel();
                    }
                </script>
                """;
            html = html.replace("</body>", toggleWidget + "</body>");
        }

        byte[] outBytes = html.getBytes(StandardCharsets.UTF_8);
        response.setContentType("text/html;charset=UTF-8");
        response.setContentLength(outBytes.length);
        response.getOutputStream().write(outBytes);
    }
}
