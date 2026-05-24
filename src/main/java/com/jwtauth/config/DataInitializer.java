package com.jwtauth.config;

import com.jwtauth.entity.Role;
import com.jwtauth.entity.User;
import com.jwtauth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds default admin and demo user accounts on startup with BCrypt-encoded passwords.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUser("System", "Admin", "admin@jwtauth.com", "Admin@123", Role.ADMIN);
        seedUser("Demo", "User", "user@jwtauth.com", "User@123", Role.USER);
    }

    private void seedUser(String firstName, String lastName, String email, String rawPassword, Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .role(role)
                .active(true)
                .build();
        userRepository.save(user);
        log.info("Seeded {} account: {}", role, email);
    }
}
