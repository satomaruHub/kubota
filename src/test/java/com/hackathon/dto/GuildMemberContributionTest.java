package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * {@link GuildMemberContribution} の単体テスト。
 */
class GuildMemberContributionTest {

    @Test
    void constructor_andGetters() {
        GuildMemberContribution dto = new GuildMemberContribution(
                "user1", 5, 120L, "本日完了", "1.png");
        assertThat(dto.getLoginId()).isEqualTo("user1");
        assertThat(dto.getLevel()).isEqualTo(5);
        assertThat(dto.getMonthlyExp()).isEqualTo(120L);
        assertThat(dto.getStatus()).isEqualTo("本日完了");
        assertThat(dto.getIconFileName()).isEqualTo("1.png");
    }
}
