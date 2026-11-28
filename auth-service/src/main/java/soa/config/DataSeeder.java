package soa.config;

import soa.entity.Role;
import soa.entity.User;
import soa.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Seeds ONLY the ADMIN user on startup.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;
    private final String adminEmail;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${admin.username:admin}") String adminUsername,
                      @Value("${admin.password:Admin@1234}") String adminPassword,
                      @Value("${admin.email:admin@dam.local}") String adminEmail) {
        this.userRepository  = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername   = adminUsername;
        this.adminPassword   = adminPassword;
        this.adminEmail      = adminEmail;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername(adminUsername)) {
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
        }
    }
}
