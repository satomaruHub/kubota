package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * {@link GuildSearchResult} の単体テスト。
 */
class GuildSearchResultTest {

    @Test
    void constructor_andGetters() {
        GuildSearchResult result = new GuildSearchResult(
                1L, "Guild Name", "説明", "owner1", true);
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Guild Name");
        assertThat(result.getDescription()).isEqualTo("説明");
        assertThat(result.getOwnerLoginId()).isEqualTo("owner1");
        assertThat(result.isJoined()).isTrue();
    }

    @Test
    void joined_false() {
        GuildSearchResult result = new GuildSearchResult(
                2L, "Other", "desc", "owner2", false);
        assertThat(result.isJoined()).isFalse();
    }
}
