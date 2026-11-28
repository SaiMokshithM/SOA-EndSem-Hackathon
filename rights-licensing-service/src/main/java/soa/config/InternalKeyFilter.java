package soa.config;

import soa.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

/** Guards /internal/** with X-Internal-Key header. Runs before Spring Security. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class InternalKeyFilter extends OncePerRequestFilter {

    private final String       internalApiKey;
    private final ObjectMapper objectMapper;

    public InternalKeyFilter(@Value("${internal.api-key}") String internalApiKey,
                             ObjectMapper objectMapper) {
        this.internalApiKey = internalApiKey;
        this.objectMapper   = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest  request,
                                    HttpServletResponse response,
                                    FilterChain         chain)
            throws ServletException, IOException {
        if (request.getRequestURI().startsWith("/internal/")) {
            String key = request.getHeader("X-Internal-Key");
            if (!internalApiKey.equals(key)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                objectMapper.writeValue(response.getWriter(),
                    new ErrorResponse(403, "Forbidden",
                        "Invalid or missing X-Internal-Key header",
                        request.getRequestURI(), LocalDateTime.now()));
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
