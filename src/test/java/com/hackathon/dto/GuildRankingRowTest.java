package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * {@link GuildRankingRow} の単体テスト。
 */
class GuildRankingRowTest {

    @Test
    void constructor_andGetters() {
        GuildRankingRow row = new GuildRankingRow(10L, "Guild A", 500L, 1);
        assertThat(row.getGuildId()).isEqualTo(10L);
        assertThat(row.getGuildName()).isEqualTo("Guild A");
        assertThat(row.getTotalMinutes()).isEqualTo(500L);
        assertThat(row.getRank()).isEqualTo(1);
    }
}
