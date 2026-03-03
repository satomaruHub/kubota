package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * {@link SessionUser} の単体テスト。
 */
class SessionUserTest {

    @Test
    void constructor_andGetters() {
        SessionUser user = new SessionUser(1L, "user1", null);
        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getLoginId()).isEqualTo("user1");
        assertThat(user.getIconFileName()).isNull();
    }
}
