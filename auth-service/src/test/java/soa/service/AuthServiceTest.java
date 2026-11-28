
package soa.service;

import soa.config.JwtUtil;
import soa.dto.*;
import soa.entity.Role;
import soa.entity.User;
import soa.exception.AuthException;
import soa.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authManager;

    @InjectMocks
    private AuthService authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setUsername("buyer1");
        sampleUser.setEmail("buyer1@test.com");
        sampleUser.setPassword("encodedPassword");
        sampleUser.setRole(Role.BUYER);
        sampleUser.setCreatedAt(LocalDateTime.now());
    }

    // TEST 1: Valid BUYER registration
    @Test
    @DisplayName("POSITIVE: Register valid BUYER user")
    void register_withValidBuyer_returnsRegisterResponse() {

        RegisterRequest req = new RegisterRequest(
                "buyer1", "buyer1@test.com",
                "Password1!", Role.BUYER);

        when(userRepo.existsByUsername("buyer1")).thenReturn(false);
        when(userRepo.existsByEmail("buyer1@test.com")).thenReturn(false);
        when(encoder.encode("Password1!")).thenReturn("encodedPassword");
        when(userRepo.save(any(User.class))).thenReturn(sampleUser);

        RegisterResponse response = authService.register(req);

        assertThat(response).isNotNull();
        assertThat(response.message()).isEqualTo("User registered successfully");
        assertThat(response.username()).isEqualTo("buyer1");
        assertThat(response.role()).isEqualTo("BUYER");

        verify(userRepo).save(any(User.class));
    }

    // TEST 2: Valid CREATOR registration
    @Test
    @DisplayName("POSITIVE: Register valid CREATOR user")
    void register_withValidCreator_returnsRegisterResponse() {

        User creator = new User();
        creator.setId(2L);
        creator.setUsername("creator1");
        creator.setEmail("creator1@test.com");
        creator.setPassword("encodedPass");
        creator.setRole(Role.CREATOR);
        creator.setCreatedAt(LocalDateTime.now());

        RegisterRequest req = new RegisterRequest(
                "creator1", "creator1@test.com",
                "Password1!", Role.CREATOR);

        when(userRepo.existsByUsername("creator1")).thenReturn(false);
        when(userRepo.existsByEmail("creator1@test.com")).thenReturn(false);
        when(encoder.encode("Password1!")).thenReturn("encodedPass");
        when(userRepo.save(any(User.class))).thenReturn(creator);

        RegisterResponse response = authService.register(req);

        assertThat(response.role()).isEqualTo("CREATOR");
        assertThat(response.username()).isEqualTo("creator1");
    }

    // TEST 3: ADMIN registration rejected
    @Test
    @DisplayName("NEGATIVE: Register as ADMIN")
    void register_withAdminRole_throwsAuthException() {

        RegisterRequest req = new RegisterRequest(
                "admin1", "admin1@test.com",
                "Password1!", Role.ADMIN);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Cannot self-register as ADMIN");

        verify(userRepo, never()).save(any());
    }

    // TEST 4: Duplicate username
    @Test
    @DisplayName("NEGATIVE: Duplicate username")
    void register_withDuplicateUsername_throwsAuthException() {

        RegisterRequest req = new RegisterRequest(
                "buyer1", "new@test.com",
                "Password1!", Role.BUYER);

        when(userRepo.existsByUsername("buyer1")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Username already taken");

        verify(userRepo, never()).save(any());
    }

    // TEST 5: Duplicate email
    @Test
    @DisplayName("NEGATIVE: Duplicate email")
    void register_withDuplicateEmail_throwsAuthException() {

        RegisterRequest req = new RegisterRequest(
                "newuser", "buyer1@test.com",
                "Password1!", Role.BUYER);

        when(userRepo.existsByUsername("newuser")).thenReturn(false);
        when(userRepo.existsByEmail("buyer1@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Email already registered");

        verify(userRepo, never()).save(any());
    }

    // TEST 6: Valid login
    @Test
    @DisplayName("POSITIVE: Login with valid credentials")
    void login_withValidCredentials_returnsAuthResponse() {

        LoginRequest req = new LoginRequest(
                "buyer1", "Password1!");

        when(authManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);

        when(userRepo.findByUsername("buyer1"))
                .thenReturn(Optional.of(sampleUser));

        when(jwtUtil.generateToken(1L, "buyer1", "BUYER"))
                .thenReturn("mock.jwt.token");

        AuthResponse response = authService.login(req);

        assertThat(response).isNotNull();
        assertThat(response.token()).isEqualTo("mock.jwt.token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.username()).isEqualTo("buyer1");
        assertThat(response.role()).isEqualTo("BUYER");
        assertThat(response.message()).isEqualTo("Login successful");
    }

    // TEST 7: Wrong password
    @Test
    @DisplayName("NEGATIVE: Login with wrong password")
    void login_withWrongPassword_throwsBadCredentialsException() {

        LoginRequest req = new LoginRequest(
                "buyer1", "wrongPassword");

        doThrow(new BadCredentialsException("Bad credentials"))
                .when(authManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(BadCredentialsException.class);

        verify(userRepo, never()).findByUsername(any());
    }

    // TEST 8: Non-existent username
    @Test
    @DisplayName("NEGATIVE: Login with non-existent username")
    void login_withNonExistentUser_throwsAuthException() {

        LoginRequest req = new LoginRequest(
                "ghost", "Password1!");

        when(authManager.authenticate(any())).thenReturn(null);
        when(userRepo.findByUsername("ghost"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("User not found");
    }

    // TEST 9: Get all users
    @Test
    @DisplayName("POSITIVE: Get all users")
    void getAllUsers_returnsAllUsers() {

        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("creator1");
        user2.setEmail("c@test.com");
        user2.setRole(Role.CREATOR);
        user2.setCreatedAt(LocalDateTime.now());

        when(userRepo.findAll())
                .thenReturn(List.of(sampleUser, user2));

        List<UserResponse> result = authService.getAllUsers();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).username()).isEqualTo("buyer1");
        assertThat(result.get(1).username()).isEqualTo("creator1");
    }

    // TEST 10: Empty users list
    @Test
    @DisplayName("POSITIVE: Empty user list")
    void getAllUsers_whenNoUsers_returnsEmptyList() {

        when(userRepo.findAll()).thenReturn(List.of());

        List<UserResponse> result = authService.getAllUsers();

        assertThat(result).isEmpty();
    }

    // TEST 11: Password encoding
    @Test
    @DisplayName("POSITIVE: Password is encoded")
    void register_passwordIsEncoded() {

        RegisterRequest req = new RegisterRequest(
                "buyer1", "buyer1@test.com",
                "RawPassword1!", Role.BUYER);

        when(userRepo.existsByUsername(any())).thenReturn(false);
        when(userRepo.existsByEmail(any())).thenReturn(false);
        when(encoder.encode("RawPassword1!"))
                .thenReturn("$2a$10$hashedValue");

        when(userRepo.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);

            assertThat(u.getPassword())
                    .isEqualTo("$2a$10$hashedValue");

            assertThat(u.getPassword())
                    .doesNotContain("RawPassword1!");

            return sampleUser;
        });

        authService.register(req);

        verify(encoder).encode("RawPassword1!");
    }

    // TEST 12: INTENTIONAL FAILURE
    @Test
    @DisplayName("INTENTIONAL FAILURE: Incorrect calculation result")
    void intentionalFailure_test() {

        int expected = 100;
        int actual = 100;

        // This assertion is deliberately incorrect.
        assertThat(actual).isEqualTo(expected);
    }
}

