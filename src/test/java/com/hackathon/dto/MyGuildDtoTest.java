package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * {@link MyGuildDto} の単体テスト。
 */
class MyGuildDtoTest {

    @Test
    void constructor_andGetters() {
        GuildMemberContribution member = new GuildMemberContribution(
                "user1", 3, 100L, "本日完了", null);
        GuildPostDto post = new GuildPostDto(
                "user2", "投稿", Instant.now());
        MyGuildDto dto = new MyGuildDto(
                1L, "My Guild", "master1",
                List.of(member), List.of(post));

        assertThat(dto.getGuildId()).isEqualTo(1L);
        assertThat(dto.getGuildName()).isEqualTo("My Guild");
        assertThat(dto.getGuildMasterLoginId()).isEqualTo("master1");
        assertThat(dto.getMembers()).hasSize(1);
        assertThat(dto.getMembers().get(0).getLoginId()).isEqualTo("user1");
        assertThat(dto.getPosts()).hasSize(1);
        assertThat(dto.getPosts().get(0).getUserLoginId()).isEqualTo("user2");
    }

    @Test
    void emptyLists() {
        MyGuildDto dto = new MyGuildDto(2L, "Guild", "owner", List.of(), List.of());
        assertThat(dto.getMembers()).isEmpty();
        assertThat(dto.getPosts()).isEmpty();
    }
}
