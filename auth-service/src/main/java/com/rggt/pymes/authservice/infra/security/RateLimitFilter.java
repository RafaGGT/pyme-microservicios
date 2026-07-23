package com.rggt.pymes.authservice.infra.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    @Value("${rate-limit.capacidad:5}")
    private int capacidad;

    // Caffeine reemplaza al ConcurrentHashMap manual: cada bucket se borra solo
    // si no se usa en 10 minutos, así la memoria no crece sin límite.
    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(10))
            .maximumSize(10_000) // tope duro, por si igual llegan muchas IPs distintas
            .build();

    // Crea un bucket con el límite configurado
    private Bucket crearBucket() {
        Bandwidth limite = Bandwidth.builder()
                .capacity(capacidad)
                .refillIntervally(capacidad, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limite).build();
    }
    private Bucket obtenerBucket(String ip) {
        return buckets.get(ip, k -> crearBucket());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();

        // Solo aplica rate limiting a login y registro
        if (!path.equals("/api/auth")
                && !path.equals("/api/usuarios/registro")
                && !path.equals("/login/google")
                && !path.equals("/login/google/autorizado")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Usamos la IP real de la conexión (no un header, que el cliente puede falsificar).
        // Cuando agreguemos un API Gateway/reverse proxy delante de este servicio,
        // ahí sí retomamos X-Forwarded-For, pero confiando solo en el proxy propio.
        String ip = request.getRemoteAddr();

        Bucket bucket = obtenerBucket(ip);

        if (bucket.tryConsume(1)) {
            // Tiene tokens disponibles → deja pasar
            filterChain.doFilter(request, response);
        } else {
            // Sin tokens → demasiadas peticiones
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Demasiados intentos. Espera 1 minuto.\"}");
        }
    }
}