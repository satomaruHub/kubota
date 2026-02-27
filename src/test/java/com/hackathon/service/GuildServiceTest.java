package com.hackathon.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hackathon.domain.Guild;
import com.hackathon.domain.GuildMember;
import com.hackathon.domain.User;
import com.hackathon.dto.GuildForm;
import com.hackathon.dto.GuildRankingRow;
import com.hackathon.dto.GuildSearchResult;
import com.hackathon.repository.GuildMemberRepository;
import com.hackathon.repository.GuildPostRepository;
import com.hackathon.repository.GuildRepository;
import com.hackathon.repository.LearningRecordRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GuildServiceTest {

    @Mock
    GuildRepository guildRepository;
    @Mock
    GuildMemberRepository guildMemberRepository;
    @Mock
    GuildPostRepository guildPostRepository;
    @Mock
    LearningRecordRepository learningRecordRepository;
    @Mock
    LearningService learningService;

    @InjectMocks
    GuildService guildService;

    @Test
    void getGuildRanking_returnsSortedByTotalMinutes() {
        User owner = new User("owner", "hash");
        owner.setId(1L);
        Guild g1 = new Guild("G1", null, owner);
        g1.setId(1L);
        Guild g2 = new Guild("G2", null, owner);
        g2.setId(2L);
        when(guildRepository.findAll()).thenReturn(List.of(g1, g2));
        GuildMember m1 = new GuildMember(g1, owner);
        when(guildMemberRepository.findByGuildId(1L)).thenReturn(List.of(m1));
        when(guildMemberRepository.findByGuildId(2L)).thenReturn(List.of());
        when(learningRecordRepository.sumMinutesByUserId(1L)).thenReturn(100L);

        List<GuildRankingRow> result = guildService.getGuildRanking();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getGuildName()).isEqualTo("G1");
        assertThat(result.get(0).getTotalMinutes()).isEqualTo(100L);
        assertThat(result.get(0).getRank()).isEqualTo(1);
        assertThat(result.get(1).getRank()).isEqualTo(2);
    }

    @Test
    void existsByName_delegatesToRepository() {
        when(guildRepository.existsByName("MyGuild")).thenReturn(true);

        boolean result = guildService.existsByName("MyGuild");

        assertThat(result).isTrue();
        verify(guildRepository).existsByName("MyGuild");
    }

    @Test
    void searchGuilds_whenQueryNull_returnsAllAsSearchResults() {
        User owner = new User("o", "hash");
        owner.setId(1L);
        Guild g = new Guild("GuildA", "desc", owner);
        g.setId(1L);
        when(guildRepository.findAll()).thenReturn(List.of(g));
        when(guildMemberRepository.existsByGuildIdAndUserId(1L, 99L)).thenReturn(false);

        List<GuildSearchResult> result = guildService.searchGuilds(null, 99L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("GuildA");
        assertThat(result.get(0).isJoined()).isFalse();
    }

    @Test
    void searchGuilds_whenQueryBlank_returnsAll() {
        when(guildRepository.findAll()).thenReturn(List.of());
        List<GuildSearchResult> result = guildService.searchGuilds("   ", 1L);
        assertThat(result).isEmpty();
        verify(guildRepository).findAll();
    }

    @Test
    void searchGuilds_whenQueryGiven_delegatesToFindByNameContaining() {
        when(guildRepository.findByNameContainingIgnoreCaseOrderByName("abc")).thenReturn(List.of());

        guildService.searchGuilds("abc", 1L);

        verify(guildRepository).findByNameContainingIgnoreCaseOrderByName("abc");
    }

    @Test
    void createGuild_savesGuildAndMember() {
        User owner = new User("owner", "hash");
        owner.setId(1L);
        GuildForm form = new GuildForm();
        form.setName("NewGuild");
        form.setDescription("Desc");
        Guild savedGuild = new Guild("NewGuild", "Desc", owner);
        savedGuild.setId(1L);
        when(guildRepository.save(any(Guild.class))).thenReturn(savedGuild);
        when(guildMemberRepository.save(any(GuildMember.class))).thenReturn(null);

        Guild result = guildService.createGuild(owner, form);

        assertThat(result.getName()).isEqualTo("NewGuild");
        verify(guildRepository).save(any(Guild.class));
        verify(guildMemberRepository).save(any(GuildMember.class));
    }

    @Test
    void joinGuild_whenNotAlreadyMember_savesMember() {
        User user = new User("u", "hash");
        user.setId(2L);
        Guild guild = new Guild("G", null, user);
        guild.setId(10L);
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.existsByGuildIdAndUserId(10L, 2L)).thenReturn(false);

        guildService.joinGuild(10L, user);

        verify(guildMemberRepository).save(any(GuildMember.class));
    }

    @Test
    void joinGuild_whenAlreadyMember_doesNotSave() {
        User user = new User("u", "hash");
        user.setId(2L);
        Guild guild = new Guild("G", null, user);
        guild.setId(10L);
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.existsByGuildIdAndUserId(10L, 2L)).thenReturn(true);

        guildService.joinGuild(10L, user);

        verify(guildMemberRepository).existsByGuildIdAndUserId(10L, 2L);
        verify(guildMemberRepository, org.mockito.Mockito.never()).save(any());
    }
}
