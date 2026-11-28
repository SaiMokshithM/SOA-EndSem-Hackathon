package soa.config;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Gateway-side JWT validator (Nimbus JOSE — no Jackson dependency).
 * The gateway only VALIDATES tokens; it never issues them.
 * Secret must match the one used by auth-service (same env var JWT_SECRET).
 */
@Component
public class JwtUtil {

    private final byte[] secretBytes;

    public JwtUtil(@Value("${jwt.secret:dev-only-secret-change-in-prod-32c}") String secret) {
        byte[] raw = secret.getBytes(StandardCharsets.UTF_8);
        // HS256 requires a 256-bit (32-byte) key minimum
        this.secretBytes = raw.length >= 32 ? raw : Arrays.copyOf(raw, 32);
    }

    /**
     * Validates signature and expiry. Throws RuntimeException on any failure.
     *
     * @param token raw Bearer token (without "Bearer " prefix)
     * @return extracted Claims
     */
    public Claims validate(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);

            if (!jwt.verify(new MACVerifier(secretBytes))) {
                throw new RuntimeException("Invalid JWT signature");
            }

            JWTClaimsSet cs = jwt.getJWTClaimsSet();
            if (cs.getExpirationTime() == null || cs.getExpirationTime().before(new Date())) {
                throw new RuntimeException("JWT token has expired");
            }

            Object rawUserId = cs.getClaim("userId");
            Long userId = rawUserId instanceof Number n
                    ? n.longValue()
                    : Long.parseLong(rawUserId.toString());

            String roles = cs.getStringClaim("roles");
            List<String> roleList = (roles == null || roles.isBlank())
                    ? List.of()
                    : List.of(roles.split(","));

            return new Claims(userId, roleList);

        } catch (ParseException | JOSEException e) {
            throw new RuntimeException("Malformed JWT: " + e.getMessage(), e);
        }
    }

    /** Immutable value type for extracted JWT claims. */
    public record Claims(Long userId, List<String> roles) {}
}
