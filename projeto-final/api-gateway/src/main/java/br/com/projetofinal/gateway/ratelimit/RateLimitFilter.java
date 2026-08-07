package br.com.projetofinal.gateway.ratelimit;

import br.com.projetofinal.gateway.config.GatewayProperties;
import br.com.projetofinal.gateway.security.SecurityErrorWriter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int WINDOW_SECONDS = 60;

    private final int limit;
    private final SecurityErrorWriter errorWriter;
    private final ConcurrentHashMap<String, RequestWindow> windows = new ConcurrentHashMap<>();

    public RateLimitFilter(GatewayProperties properties, SecurityErrorWriter errorWriter) {
        if (properties.rateLimitPerMinute() < 1) {
            throw new IllegalArgumentException("Rate limit must be positive");
        }
        this.limit = properties.rateLimitPerMinute();
        this.errorWriter = errorWriter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Instant now = Instant.now();
        RequestWindow window = windows.compute(request.getRemoteAddr(), (ip, oldWindow) ->
                oldWindow == null || oldWindow.startedAt.plusSeconds(WINDOW_SECONDS).isBefore(now)
                        ? new RequestWindow(now)
                        : oldWindow);

        int used = window.requestCount.incrementAndGet();
        response.setHeader("X-RateLimit-Limit", Integer.toString(limit));
        response.setHeader("X-RateLimit-Remaining", Integer.toString(Math.max(0, limit - used)));

        if (used > limit) {
            long secondsUntilReset = Math.max(1,
                    WINDOW_SECONDS - Duration.between(window.startedAt, now).toSeconds());
            response.setHeader("Retry-After", Long.toString(secondsUntilReset));
            errorWriter.write(response, HttpStatus.TOO_MANY_REQUESTS, "Limite de requisicoes excedido");
            return;
        }
        chain.doFilter(request, response);
    }

    private static final class RequestWindow {
        private final Instant startedAt;
        private final AtomicInteger requestCount = new AtomicInteger();

        private RequestWindow(Instant startedAt) {
            this.startedAt = startedAt;
        }
    }
}
