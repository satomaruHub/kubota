package com.hackathon.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootTest
class SecurityConfigTest {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    SecurityFilterChain securityFilterChain;

    @Test
    void passwordEncoder_encodesAndMatches() {
        String raw = "password123";
        String encoded = passwordEncoder.encode(raw);
        assertThat(encoded).startsWith("$2a$");
        assertThat(passwordEncoder.matches(raw, encoded)).isTrue();
    }

    @Test
    void securityFilterChain_beanIsLoaded() {
        assertThat(securityFilterChain).isNotNull();
        assertThat(securityFilterChain.getFilters()).isNotEmpty();
    }
}
