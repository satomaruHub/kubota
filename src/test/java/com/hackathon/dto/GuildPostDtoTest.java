package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

/**
 * {@link GuildPostDto} の単体テスト。
 */
class GuildPostDtoTest {

    @Test
    void constructor_andGetters() {
        Instant now = Instant.parse("2024-01-15T10:00:00Z");
        GuildPostDto dto = new GuildPostDto("user1", "Hello", now);
        assertThat(dto.getUserLoginId()).isEqualTo("user1");
        assertThat(dto.getMessage()).isEqualTo("Hello");
        assertThat(dto.getCreatedAt()).isEqualTo(now);
    }
}
