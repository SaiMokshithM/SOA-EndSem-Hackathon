package soa.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;

/**
 * Generates and verifies short-lived signed download tokens.
 *
 * Token format (URL-safe, no padding):
 *   Base64url(payload) "." Base64url(HMAC-SHA256(payload))
 *
 * payload = "licenseId|userId|expiryEpochMs"
 *
 * The token is passed as a query parameter (?token=...) to avoid
 * Spring MVC's dot-truncation issue with path variables.
 *
 * Uses the same secret as the JWT to keep the env var count minimal.
 */
@Component
public class DownloadTokenUtil {

    private final byte[] secretBytes;
    private final long   tokenTtlMs;

    public DownloadTokenUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${download.token.ttl-ms:900000}") long tokenTtlMs) {
        byte[] raw = secret.getBytes(StandardCharsets.UTF_8);
        this.secretBytes = raw.length >= 32 ? raw : Arrays.copyOf(raw, 32);
        this.tokenTtlMs  = tokenTtlMs;
    }

    /** Generate a signed token embedding licenseId, userId, and expiry. */
    public String generate(Long licenseId, Long userId) {
        long expiry  = System.currentTimeMillis() + tokenTtlMs;
        String payload = licenseId + "|" + userId + "|" + expiry;
        String payloadB64 = base64url(payload.getBytes(StandardCharsets.UTF_8));
        String sig        = hmac(payload);
        return payloadB64 + "." + sig;
    }

    /**
     * Verify signature and expiry.
     * Throws RuntimeException (caught by DeliveryService) on any failure.
     */
    public TokenClaims verify(String token) {
        int dot = token.lastIndexOf('.');
        if (dot < 0) throw new RuntimeException("Malformed download token");

        String payloadB64 = token.substring(0, dot);
        String receivedSig = token.substring(dot + 1);

        String payload = new String(
                Base64.getUrlDecoder().decode(payloadB64), StandardCharsets.UTF_8);

        // Constant-time signature comparison
        String expectedSig = hmac(payload);
        if (!MessageDigest.isEqual(
                expectedSig.getBytes(StandardCharsets.UTF_8),
                receivedSig.getBytes(StandardCharsets.UTF_8))) {
            throw new RuntimeException("Invalid download token signature");
        }

        String[] parts = payload.split("\\|", 3);
        if (parts.length != 3) throw new RuntimeException("Malformed token payload");

        Long licenseId = Long.parseLong(parts[0]);
        Long userId    = Long.parseLong(parts[1]);
        long expiry    = Long.parseLong(parts[2]);

        if (System.currentTimeMillis() > expiry)
            throw new RuntimeException("Download token has expired");

        return new TokenClaims(licenseId, userId);
    }

    public record TokenClaims(Long licenseId, Long userId) {}

    // ── helpers ───────────────────────────────────────────────────────────────

    private String hmac(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretBytes, "HmacSHA256"));
            return base64url(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException("Token signing failed", e);
        }
    }

    private String base64url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
