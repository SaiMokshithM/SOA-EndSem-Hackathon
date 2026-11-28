package soa.filter;

import soa.service.AuthValidationService;
import soa.config.JwtUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;


public class JwtGlobalFilter implements GlobalFilter, Ordered {

    private final AuthValidationService authValidationService;

    public JwtGlobalFilter(AuthValidationService authValidationService) {
        this.authValidationService = authValidationService;
    }

    @Override
    public int getOrder() { return -100; }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        // Allow public paths (register, login, fallback, actuator)
        if (authValidationService.isPublicPath(path)) {
            return chain.filter(exchange);
        }

        // Extract Bearer token via service
        String token = authValidationService.extractToken(exchange);
        if (token == null) {
            return reject(exchange, HttpStatus.UNAUTHORIZED,
                    "Missing or malformed Authorization header");
        }

        // Validate JWT via service
        JwtUtil.Claims claims;
        try {
            claims = authValidationService.validateToken(token);
        } catch (Exception e) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, e.getMessage());
        }

        // Forward identity headers downstream
        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header("X-User-Id",    claims.userId().toString())
                .header("X-User-Roles", String.join(",", claims.roles()))
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status, String message) {
        var response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

        String body = String.format(
                "{\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\",\"timestamp\":\"%s\"}",
                status.value(),
                status.getReasonPhrase(),
                sanitize(message),
                exchange.getRequest().getPath().value(),
                LocalDateTime.now()
        );

        DataBuffer buffer = response.bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    private String sanitize(String s) {
        return s == null ? "Authentication failed" : s.replace("\"", "'");
    }
}
