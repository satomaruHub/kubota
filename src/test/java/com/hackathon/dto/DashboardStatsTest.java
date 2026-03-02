package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * {@link DashboardStats} の単体テスト。
 */
class DashboardStatsTest {

    @Test
    void constructor_andGetters() {
        DashboardStats stats = new DashboardStats(
                5, 100, 200, 300L, 250L, 10, 3);
        assertThat(stats.getLevel()).isEqualTo(5);
        assertThat(stats.getExpInCurrentLevel()).isEqualTo(100);
        assertThat(stats.getExpToNextLevel()).isEqualTo(200);
        assertThat(stats.getThisMonthExp()).isEqualTo(300L);
        assertThat(stats.getLastMonthExp()).isEqualTo(250L);
        assertThat(stats.getDaysLeftInMonth()).isEqualTo(10);
        assertThat(stats.getGuildWorldRank()).isEqualTo(3);
    }
}
