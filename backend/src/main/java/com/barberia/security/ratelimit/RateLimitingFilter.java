package com.barberia.security.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class RateLimitingFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> loginBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> bookingBuckets = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Login: 5 solicitudes por minuto por IP
    private Bucket createLoginBucket() {
        Refill refill = Refill.greedy(5, Duration.ofMinutes(1));
        Bandwidth limit = Bandwidth.classic(5, refill);
        return Bucket.builder().addLimit(limit).build();
    }

    // Reservas: 10 solicitudes por hora por IP
    private Bucket createBookingBucket() {
        Refill refill = Refill.greedy(10, Duration.ofHours(1));
        Bandwidth limit = Bandwidth.classic(10, refill);
        return Bucket.builder().addLimit(limit).build();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String uri = request.getRequestURI();
        String method = request.getMethod();
        String clientIp = getClientIp(request);

        // 1. Proteger endpoint de Login contra fuerza bruta
        if (uri.contains("/auth/login") && "POST".equalsIgnoreCase(method)) {
            Bucket bucket = loginBuckets.computeIfAbsent(clientIp, k -> createLoginBucket());
            if (!bucket.tryConsume(1)) {
                log.warn("Rate limit excedido en intento de Login desde IP: {}", clientIp);
                sendRateLimitResponse(response, "Demasiados intentos de inicio de sesión. Por seguridad, intente de nuevo en 1 minuto.");
                return;
            }
        }

        // 2. Proteger endpoint de Creación de Citas contra Spam
        if (uri.endsWith("/citas") && "POST".equalsIgnoreCase(method)) {
            Bucket bucket = bookingBuckets.computeIfAbsent(clientIp, k -> createBookingBucket());
            if (!bucket.tryConsume(1)) {
                log.warn("Rate limit excedido en creación de citas desde IP: {}", clientIp);
                sendRateLimitResponse(response, "Ha superado el límite de reservas permitidas por hora. Por favor intente más tarde.");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void sendRateLimitResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("Retry-After", "60");

        Map<String, Object> body = new HashMap<>();
        body.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
        body.put("error", "Too Many Requests");
        body.put("message", message);
        body.put("timestamp", Instant.now().toString());

        objectMapper.writeValue(response.getOutputStream(), body);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
