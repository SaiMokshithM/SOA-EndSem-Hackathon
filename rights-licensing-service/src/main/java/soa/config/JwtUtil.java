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

/** Validate-only JWT helper — duplicated per service (no shared library). */
@Component
public class JwtUtil {

    private final byte[] secretBytes;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        byte[] raw = secret.getBytes(StandardCharsets.UTF_8);
        this.secretBytes = raw.length >= 32 ? raw : Arrays.copyOf(raw, 32);
    }

    public Claims validate(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!jwt.verify(new MACVerifier(secretBytes)))
                throw new RuntimeException("Invalid JWT signature");
            JWTClaimsSet cs = jwt.getJWTClaimsSet();
            if (cs.getExpirationTime() == null || cs.getExpirationTime().before(new Date()))
                throw new RuntimeException("JWT token has expired");
            Object rawId = cs.getClaim("userId");
            Long userId = rawId instanceof Number n ? n.longValue() : Long.parseLong(rawId.toString());
            String roles = cs.getStringClaim("roles");
            List<String> roleList = (roles == null || roles.isBlank())
                    ? List.of() : List.of(roles.split(","));
            return new Claims(userId, roleList);
        } catch (ParseException | JOSEException e) {
            throw new RuntimeException("Invalid JWT: " + e.getMessage(), e);
        }
    }

    public record Claims(Long userId, List<String> roles) {}
}
