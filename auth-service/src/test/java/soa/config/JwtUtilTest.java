package soa.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("JwtUtil Unit Tests")
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil("test-secret-key-for-unit-tests-32c", 3600000L);
    }

    @Test
    @DisplayName("POSITIVE: generateToken returns non-null token string")
    void generateToken_returnsNonNullToken() {
        String token = jwtUtil.generateToken(1L, "testuser", "BUYER");
        assertThat(token).isNotNull().isNotBlank();
    }

    @Test
    @DisplayName("POSITIVE: Generated token has 3 parts (header.payload.signature)")
    void generateToken_hasThreeParts() {
        String token = jwtUtil.generateToken(1L, "testuser", "BUYER");
        String[] parts = token.split("\\.");
        assertThat(parts).hasSize(3);
    }

    @Test
    @DisplayName("POSITIVE: Validate valid token returns correct userId")
    void validate_withValidToken_returnsCorrectUserId() {
        String token = jwtUtil.generateToken(42L, "testuser", "CREATOR");
        JwtUtil.Claims claims = jwtUtil.validate(token);

        assertThat(claims.userId()).isEqualTo(42L);
    }

    @Test
    @DisplayName("POSITIVE: Validate valid token returns correct roles")
    void validate_withValidToken_returnsCorrectRole() {
        String token = jwtUtil.generateToken(1L, "testuser", "ADMIN");
        JwtUtil.Claims claims = jwtUtil.validate(token);

        assertThat(claims.roles()).contains("ADMIN");
    }

    @Test
    @DisplayName("POSITIVE: Validate token with BUYER role")
    void validate_withBuyerToken_returnsCorrectRole() {
        String token = jwtUtil.generateToken(5L, "buyer1", "BUYER");
        JwtUtil.Claims claims = jwtUtil.validate(token);

        assertThat(claims.userId()).isEqualTo(5L);
        assertThat(claims.roles()).contains("BUYER");
    }
    @Test
    @DisplayName("NEGATIVE: Validate tampered token throws RuntimeException")
    void validate_withTamperedToken_throwsException() {
        String token = jwtUtil.generateToken(1L, "testuser", "BUYER");
        String tamperedToken = token.substring(0, token.length() - 5) + "XXXXX";

        assertThatThrownBy(() -> jwtUtil.validate(tamperedToken))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("NEGATIVE: Validate random string throws RuntimeException")
    void validate_withRandomString_throwsException() {
        assertThatThrownBy(() -> jwtUtil.validate("not.a.valid.jwt.token"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("NEGATIVE: Validate empty string throws RuntimeException")
    void validate_withEmptyString_throwsException() {
        assertThatThrownBy(() -> jwtUtil.validate(""))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("NEGATIVE: Token signed with different secret fails validation")
    void validate_withWrongSecretToken_throwsException() {
        JwtUtil otherJwtUtil = new JwtUtil("completely-different-secret-key-xyz", 3600000L);
        String tokenFromOtherSecret = otherJwtUtil.generateToken(1L, "user", "BUYER");

        assertThatThrownBy(() -> jwtUtil.validate(tokenFromOtherSecret))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("NEGATIVE: Expired token (0ms expiry) fails validation")
    void validate_withExpiredToken_throwsException() {
        JwtUtil shortLivedJwt = new JwtUtil("test-secret-key-for-unit-tests-32c", 1L);
        String token = shortLivedJwt.generateToken(1L, "user", "BUYER");

        try { Thread.sleep(100); } catch (InterruptedException ignored) {}

        assertThatThrownBy(() -> shortLivedJwt.validate(token))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("expired");
    }
    @Test
    @DisplayName("POSITIVE: Token correctly stores all three role types")
    void generateToken_allRolesWork() {
        for (String role : List.of("BUYER", "CREATOR", "ADMIN")) {
            String token = jwtUtil.generateToken(1L, "user", role);
            JwtUtil.Claims claims = jwtUtil.validate(token);
            assertThat(claims.roles()).contains(role);
        }
    }
}
