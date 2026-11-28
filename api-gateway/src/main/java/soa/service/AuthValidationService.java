package soa.service;

import soa.config.JwtUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebExchange;


@Service
public class AuthValidationService {

    private final JwtUtil jwtUtil;

    public AuthValidationService(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    
    public String extractToken(ServerWebExchange exchange) {
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    
    public JwtUtil.Claims validateToken(String token) {
        return jwtUtil.validate(token);
    }

    
    public boolean isPublicPath(String path) {
        return path.equals("/api/auth/register") ||
               path.equals("/api/auth/login") ||
               path.startsWith("/fallback") ||
               path.startsWith("/actuator");
    }
}
