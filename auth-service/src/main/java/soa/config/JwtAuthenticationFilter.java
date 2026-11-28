package soa.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Reads the Bearer token from the Authorization header, validates it via JwtUtil,
 * and populates the SecurityContext so @PreAuthorize and role checks work.
 *
 * If validation fails the context is cleared — Spring Security then returns 401.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);
        try {
            JwtUtil.Claims claims = jwtUtil.validate(token);

            var authorities = claims.roles().stream()
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r.trim()))
                    .toList();

            // Principal = userId (Long) so services can extract it without a DB call
            var auth = new UsernamePasswordAuthenticationToken(
                    claims.userId(), null, authorities);
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);

        } catch (Exception ignored) {
            // Any JWT error → clear context → 401 from AuthenticationEntryPoint
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(request, response);
    }
}
