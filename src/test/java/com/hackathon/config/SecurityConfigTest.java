package com.hackathon.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * セキュリティ設定（PasswordEncoder・SecurityFilterChain）のテスト。
 */
@SpringBootTest
class SecurityConfigTest {

    /** パスワードエンコーダ */
    @Autowired
    PasswordEncoder passwordEncoder;

    /** セキュリティフィルタチェーン */
    @Autowired
    SecurityFilterChain securityFilterChain;

    /**
     * パスワードエンコーダがBCrypt形式でエンコードし、matches で一致判定できること。
     */
    @Test
    void passwordEncoder_encodesAndMatches() {
        String raw = "password123";
        String encoded = passwordEncoder.encode(raw);
        assertThat(encoded).startsWith("$2a$");
        assertThat(passwordEncoder.matches(raw, encoded)).isTrue();
    }

    /**
     * SecurityFilterChain がコンテキストにロードされ、フィルタが存在すること。
     */
    @Test
    void securityFilterChain_beanIsLoaded() {
        assertThat(securityFilterChain).isNotNull();
        assertThat(securityFilterChain.getFilters()).isNotEmpty();
    }
}
