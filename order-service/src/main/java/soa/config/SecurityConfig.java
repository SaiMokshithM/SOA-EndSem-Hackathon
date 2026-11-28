package soa.config;

import soa.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * order-service has NO /internal/** endpoints, so no InternalKeyFilter is needed.
 * It CALLS internal endpoints on rights-licensing-service via Feign.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final ObjectMapper            objectMapper;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter, ObjectMapper objectMapper) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.objectMapper  = objectMapper;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/h2-console/**", "/actuator/**").permitAll()
                .anyRequest().authenticated()
            )
            .headers(h -> h.frameOptions(fo -> fo.sameOrigin()))
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(this::unauthorized)
                .accessDeniedHandler(this::forbidden)
            )
            .build();
    }

    private void unauthorized(HttpServletRequest req, HttpServletResponse res,
                              org.springframework.security.core.AuthenticationException e)
            throws IOException {
        write(res, HttpStatus.UNAUTHORIZED, "Unauthorized", e.getMessage(), req.getRequestURI());
    }

    private void forbidden(HttpServletRequest req, HttpServletResponse res,
                           org.springframework.security.access.AccessDeniedException e)
            throws IOException {
        write(res, HttpStatus.FORBIDDEN, "Forbidden", e.getMessage(), req.getRequestURI());
    }

    private void write(HttpServletResponse res, HttpStatus s, String err, String msg, String path)
            throws IOException {
        res.setStatus(s.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(res.getWriter(),
            new ErrorResponse(s.value(), err, msg, path, LocalDateTime.now()));
    }
}
