package soa.service;

import soa.dto.*;
import soa.entity.Role;
import soa.entity.User;
import soa.exception.AuthException;
import soa.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("AuthService Integration Tests (H2)")
class AuthServiceIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Test
    @Order(1)
    @DisplayName("INTEGRATION POSITIVE: Register BUYER persists to database")
    void register_buyer_persistsToDatabase() {
        RegisterRequest req = new RegisterRequest("integBuyer", "integbuyer@test.com", "Password1!", Role.BUYER);

        RegisterResponse response = authService.register(req);

        assertThat(response.message()).isEqualTo("User registered successfully");
        assertThat(response.username()).isEqualTo("integBuyer");
        assertThat(response.role()).isEqualTo("BUYER");

        assertThat(userRepository.existsByUsername("integBuyer")).isTrue();
    }

    @Test
    @Order(2)
    @DisplayName("INTEGRATION POSITIVE: Register CREATOR persists to database")
    void register_creator_persistsToDatabase() {
        RegisterRequest req = new RegisterRequest("integCreator", "creator@test.com", "Password1!", Role.CREATOR);

        RegisterResponse response = authService.register(req);

        assertThat(response.role()).isEqualTo("CREATOR");
        assertThat(userRepository.existsByEmail("creator@test.com")).isTrue();
    }

    @Test
    @Order(3)
    @DisplayName("INTEGRATION NEGATIVE: Register as ADMIN throws AuthException")
    void register_asAdmin_throwsAuthException() {
        RegisterRequest req = new RegisterRequest("hacker", "hacker@test.com", "Password1!", Role.ADMIN);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Cannot self-register as ADMIN");
    }

    @Test
    @Order(4)
    @DisplayName("INTEGRATION NEGATIVE: Register duplicate username throws AuthException")
    void register_duplicateUsername_throwsAuthException() {
        RegisterRequest req1 = new RegisterRequest("dupUser", "user1@test.com", "Password1!", Role.BUYER);
        RegisterRequest req2 = new RegisterRequest("dupUser", "user2@test.com", "Password1!", Role.BUYER);

        authService.register(req1);

        assertThatThrownBy(() -> authService.register(req2))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Username already taken");
    }

    @Test
    @Order(5)
    @DisplayName("INTEGRATION NEGATIVE: Register duplicate email throws AuthException")
    void register_duplicateEmail_throwsAuthException() {
        RegisterRequest req1 = new RegisterRequest("user001", "same@test.com", "Password1!", Role.BUYER);
        RegisterRequest req2 = new RegisterRequest("user002", "same@test.com", "Password1!", Role.BUYER);

        authService.register(req1);

        assertThatThrownBy(() -> authService.register(req2))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    @Order(6)
    @DisplayName("INTEGRATION POSITIVE: Login with valid credentials returns JWT token")
    void login_withValidCredentials_returnsJwtToken() {
        authService.register(new RegisterRequest("loginUser", "login@test.com", "Password1!", Role.BUYER));

        AuthResponse response = authService.login(new LoginRequest("loginUser", "Password1!"));

        assertThat(response.token()).isNotNull().isNotBlank();
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.username()).isEqualTo("loginUser");
        assertThat(response.token().split("\\.")).hasSize(3);
    }

    @Test
    @Order(7)
    @DisplayName("INTEGRATION NEGATIVE: Login with wrong password throws exception")
    void login_withWrongPassword_throwsException() {
        authService.register(new RegisterRequest("loginUser2", "login2@test.com", "Password1!", Role.BUYER));

        assertThatThrownBy(() -> authService.login(new LoginRequest("loginUser2", "WrongPass!")))
                .isInstanceOf(Exception.class);
    }

    @Test
    @Order(8)
    @DisplayName("INTEGRATION POSITIVE: getAllUsers returns all registered users including admin")
    void getAllUsers_returnsAllUsers() {
        authService.register(new RegisterRequest("u1", "u1@test.com", "Password1!", Role.BUYER));
        authService.register(new RegisterRequest("u2", "u2@test.com", "Password1!", Role.CREATOR));

        List<UserResponse> users = authService.getAllUsers();

        assertThat(users.size()).isGreaterThanOrEqualTo(2);
        assertThat(users).anyMatch(u -> u.username().equals("u1"));
        assertThat(users).anyMatch(u -> u.username().equals("u2"));
    }

    @Test
    @Order(9)
    @DisplayName("INTEGRATION POSITIVE: Password is stored encrypted in DB (BCrypt)")
    void register_passwordStoredEncrypted() {
        authService.register(new RegisterRequest("secureUser", "secure@test.com", "MyPassword1!", Role.BUYER));

        User dbUser = userRepository.findByUsername("secureUser").orElseThrow();

        assertThat(dbUser.getPassword()).doesNotContain("MyPassword1!");
        assertThat(dbUser.getPassword()).startsWith("$2a$");
    }
}
