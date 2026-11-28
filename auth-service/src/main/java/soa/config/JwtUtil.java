package soa.config;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.*;
import com.nimbusds.jwt.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {

    private final byte[] secretBytes;
    private final long   tokenExpiryMs;

    public JwtUtil(
            @Value("${jwt.secret:dev-only-secret-change-in-prod-32c}") String secret,
            @Value("${jwt.expiry-ms:86400000}") long tokenExpiryMs) {
        byte[] raw = secret.getBytes(StandardCharsets.UTF_8);
        this.secretBytes    = raw.length >= 32 ? raw : Arrays.copyOf(raw, 32);
        this.tokenExpiryMs  = tokenExpiryMs;
    }

    public String generateToken(Long userId, String username, String role) {
        try {
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(username)
                    .claim("userId", userId)
                    .claim("roles", role)
                    .issueTime(new Date())
                    .expirationTime(new Date(System.currentTimeMillis() + tokenExpiryMs))
                    .build();
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner(secretBytes));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException("JWT generation failed", e);
        }
    }

    public long getTokenExpiryMs() { return tokenExpiryMs; }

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
            Object raw = cs.getClaim("userId");
            Long userId = raw instanceof Number n ? n.longValue() : Long.parseLong(raw.toString());
            String roles = cs.getStringClaim("roles");
            List<String> roleList = (roles == null || roles.isBlank())
                    ? List.of()
                    : List.of(roles.split(","));
            return new Claims(userId, roleList);
        } catch (ParseException | JOSEException e) {
            throw new RuntimeException("Invalid JWT: " + e.getMessage(), e);
        }
    }

    public record Claims(Long userId, List<String> roles) {}
}
