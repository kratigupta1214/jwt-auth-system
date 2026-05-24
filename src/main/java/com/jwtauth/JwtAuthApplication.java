package com.jwtauth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Entry point for the JWT Auth System REST API.
 * Enables JPA auditing for automatic createdAt/updatedAt timestamps.
 */
@SpringBootApplication
@EnableJpaAuditing
public class JwtAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(JwtAuthApplication.class, args);
    }
}
