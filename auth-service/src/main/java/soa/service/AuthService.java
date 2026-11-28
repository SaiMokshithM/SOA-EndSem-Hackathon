package soa.service;

import soa.config.JwtUtil;
import soa.dto.*;
import soa.entity.*;
import soa.exception.AuthException;
import soa.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AuthService {

    private final UserRepository        userRepo;
    private final PasswordEncoder       encoder;
    private final JwtUtil               jwtUtil;
    private final AuthenticationManager authManager;

    public AuthService(UserRepository userRepo,
                       PasswordEncoder encoder,
                       JwtUtil jwtUtil,
                       AuthenticationManager authManager) {
        this.userRepo    = userRepo;
        this.encoder     = encoder;
        this.jwtUtil     = jwtUtil;
        this.authManager = authManager;
    }
    public RegisterResponse register(RegisterRequest req) {
        if (req.role() == Role.ADMIN) {
            throw new AuthException("Cannot self-register as ADMIN");
        }
        if (userRepo.existsByUsername(req.username())) {
            throw new AuthException("Username already taken: " + req.username());
        }
        if (userRepo.existsByEmail(req.email())) {
            throw new AuthException("Email already registered: " + req.email());
        }
        User user = new User();
        user.setUsername(req.username());
        user.setEmail(req.email());
        user.setPassword(encoder.encode(req.password()));
        user.setRole(req.role());
        user.setCreatedAt(LocalDateTime.now());
        user = userRepo.save(user);

        return new RegisterResponse(
                "User registered successfully",
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name()
        );
    }
    public AuthResponse login(LoginRequest req) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));

        User user = userRepo.findByUsername(req.username())
                .orElseThrow(() -> new AuthException("User not found"));

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole().name());
        return new AuthResponse(
                "Login successful",
                token,
                "Bearer",
                user.getId(),
                user.getUsername(),
                user.getRole().name()
        );
    }

    
    @Transactional(readOnly = true)
    public UserResponse me(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new AuthException("User not found"));
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole().name());
    }

  
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepo.findAll().stream()
                .map(u -> new UserResponse(u.getId(), u.getUsername(), u.getEmail(), u.getRole().name()))
                .toList();
    }

    public UserResponse updateUser(Long id, UpdateUserRequest req, Authentication auth) {
        Long callerId = (Long) auth.getPrincipal();
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !callerId.equals(id)) {
            throw new AuthException("You can only update your own account");
        }
        User user = userRepo.findById(id)
                .orElseThrow(() -> new AuthException("User not found: " + id));
        if (req.email() != null && !req.email().isBlank()) {
            if (!user.getEmail().equals(req.email()) && userRepo.existsByEmail(req.email())) {
                throw new AuthException("Email already in use: " + req.email());
            }
            user.setEmail(req.email());
        }
        if (req.password() != null && !req.password().isBlank()) {
            user.setPassword(encoder.encode(req.password()));
        }
        user = userRepo.save(user);
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole().name());
    }

    public void deleteUser(Long id, Authentication auth) {
        Long callerId = (Long) auth.getPrincipal();
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !callerId.equals(id)) {
            throw new AuthException("You can only delete your own account");
        }
        User user = userRepo.findById(id)
                .orElseThrow(() -> new AuthException("User not found: " + id));
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            throw new AuthException("Cannot delete primary admin account");
        }
        userRepo.delete(user);
    }
}
