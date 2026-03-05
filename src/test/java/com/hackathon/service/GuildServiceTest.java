package com.hackathon.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hackathon.domain.Guild;
import com.hackathon.domain.GuildMember;
import com.hackathon.domain.GuildPost;
import com.hackathon.domain.User;
import com.hackathon.dto.GuildForm;
import com.hackathon.dto.GuildRankingRow;
import com.hackathon.dto.GuildSearchResult;
import com.hackathon.dto.GuildMemberContribution;
import com.hackathon.dto.GuildPostDto;
import com.hackathon.dto.MyGuildDto;
import com.hackathon.repository.GuildMemberRepository;
import com.hackathon.repository.GuildPostRepository;
import com.hackathon.repository.GuildRepository;
import com.hackathon.repository.LearningRecordRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

/**
 * {@link GuildService} の単体テスト。
 */
@ExtendWith(MockitoExtension.class)
class GuildServiceTest {

    /** ギルドリポジトリのモック */
    @Mock
    GuildRepository guildRepository;
    /** ギルドメンバーリポジトリのモック */
    @Mock
    GuildMemberRepository guildMemberRepository;
    /** ギルド投稿リポジトリのモック */
    @Mock
    GuildPostRepository guildPostRepository;
    /** 学習記録リポジトリのモック */
    @Mock
    LearningRecordRepository learningRecordRepository;
    /** 学習サービスのモック */
    @Mock
    LearningService learningService;

    /** テスト対象のギルドサービス */
    @InjectMocks
    GuildService guildService;

    /**
     * getGuildRanking が総学習時間でソートされたランキングを返すこと。
     */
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

    /**
     * existsByName がリポジトリに委譲すること。
     */
    @Test
    void existsByName_delegatesToRepository() {
        when(guildRepository.existsByName("MyGuild")).thenReturn(true);

        boolean result = guildService.existsByName("MyGuild");

        assertThat(result).isTrue();
        verify(guildRepository).existsByName("MyGuild");
    }

    /**
     * searchGuilds で query が null のとき全件を検索結果として返すこと。
     */
    @Test
    void searchGuilds_whenQueryNull_returnsAllAsSearchResults() {
        User owner = new User("o", "hash");
        owner.setId(1L);
        Guild g = new Guild("GuildA", "desc", owner);
        g.setId(1L);
        when(guildRepository.findAll()).thenReturn(List.of(g));
        when(guildMemberRepository.existsByGuildIdAndUserId(1L, 99L)).thenReturn(false);
        when(guildMemberRepository.findByGuildId(1L)).thenReturn(List.of());

        List<GuildSearchResult> result = guildService.searchGuilds(null, 99L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("GuildA");
        assertThat(result.get(0).isJoined()).isFalse();
    }

    /**
     * searchGuilds で query が空白のとき findAll で全件返すこと。
     */
    @Test
    void searchGuilds_whenQueryBlank_returnsAll() {
        when(guildRepository.findAll()).thenReturn(List.of());
        List<GuildSearchResult> result = guildService.searchGuilds("   ", 1L);
        assertThat(result).isEmpty();
        verify(guildRepository).findAll();
    }

    /**
     * searchGuilds で query 指定時は findByNameContainingIgnoreCaseOrderByName に委譲すること。
     */
    @Test
    void searchGuilds_whenQueryGiven_delegatesToFindByNameContaining() {
        when(guildRepository.findByNameContainingIgnoreCaseOrderByName("abc")).thenReturn(List.of());

        guildService.searchGuilds("abc", 1L);

        verify(guildRepository).findByNameContainingIgnoreCaseOrderByName("abc");
    }

    /**
     * createGuild がギルドとオーナーのメンバーを保存すること。
     */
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

    /**
     * joinGuild で未加入の場合はメンバーを保存すること。
     */
    @Test
    void joinGuild_whenNotAlreadyMember_savesMember() {
        User user = new User("u", "hash");
        user.setId(2L);
        Guild guild = new Guild("G", null, user);
        guild.setId(10L);
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.existsByGuildIdAndUserId(10L, 2L)).thenReturn(false);
        when(guildMemberRepository.findByGuildId(10L)).thenReturn(List.of());

        guildService.joinGuild(10L, user);

        verify(guildMemberRepository).save(any(GuildMember.class));
    }

    /**
     * joinGuild で既にメンバーの場合は保存しないこと。
     */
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
        verify(guildMemberRepository, never()).save(any());
    }

    /**
     * joinGuild で定員に達している場合は GuildFullException をスローし、保存しないこと。
     */
    @Test
    void joinGuild_whenGuildFull_throwsGuildFullException() {
        User user = new User("u", "hash");
        user.setId(2L);
        User owner = new User("owner", "hash");
        owner.setId(1L);
        Guild guild = new Guild("G", null, owner);
        guild.setId(10L);
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.existsByGuildIdAndUserId(10L, 2L)).thenReturn(false);
        when(guildMemberRepository.findByGuildId(10L)).thenReturn(List.of(
                new GuildMember(guild, owner),
                new GuildMember(guild, new User("a", "h")),
                new GuildMember(guild, new User("b", "h")),
                new GuildMember(guild, new User("c", "h")),
                new GuildMember(guild, new User("d", "h"))));

        assertThatThrownBy(() -> guildService.joinGuild(10L, user))
                .isInstanceOf(GuildFullException.class)
                .satisfies(e -> assertThat(((GuildFullException) e).getCapacity()).isEqualTo(GuildService.MAX_GUILD_MEMBERS));
        verify(guildMemberRepository, never()).save(any());
    }

    /**
     * getGuildRankingMonthly が月間経験値でソートされたランキングを返すこと。
     */
    @Test
    void getGuildRankingMonthly_returnsSortedByMonthlyExp() {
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
        when(learningRecordRepository.sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(80L);

        List<GuildRankingRow> result = guildService.getGuildRankingMonthly();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getGuildName()).isEqualTo("G1");
        assertThat(result.get(0).getTotalMinutes()).isEqualTo(80L);
        assertThat(result.get(0).getRank()).isEqualTo(1);
    }

    /**
     * getMyGuildWorldRank で未加入の場合は 0 を返すこと。
     */
    @Test
    void getMyGuildWorldRank_whenNotMember_returnsZero() {
        when(guildMemberRepository.findByUserId(1L)).thenReturn(List.of());
        int result = guildService.getMyGuildWorldRank(1L);
        assertThat(result).isEqualTo(0);
    }

    /**
     * getMyGuildWorldRank でメンバーの場合は自ギルドの順位を返すこと。
     */
    @Test
    void getMyGuildWorldRank_whenMember_returnsRank() {
        User member = new User("member", "hash");
        member.setId(1L);
        User owner = new User("o", "hash");
        owner.setId(10L);
        Guild guild = new Guild("MyGuild", null, owner);
        guild.setId(5L);
        GuildMember membership = new GuildMember(guild, member);
        when(guildMemberRepository.findByUserId(1L)).thenReturn(List.of(membership));
        when(guildRepository.findAll()).thenReturn(List.of(guild));
        when(guildMemberRepository.findByGuildId(5L)).thenReturn(List.of(membership));
        when(learningRecordRepository.sumMinutesByUserId(1L)).thenReturn(100L);

        int result = guildService.getMyGuildWorldRank(1L);

        assertThat(result).isEqualTo(1);
    }

    /**
     * getMyGuild で未加入の場合は empty を返すこと。
     */
    @Test
    void getMyGuild_whenNotMember_returnsEmpty() {
        when(guildMemberRepository.findByUserId(1L)).thenReturn(List.of());
        Optional<MyGuildDto> result = guildService.getMyGuild(1L);
        assertThat(result).isEmpty();
    }

    /**
     * getMyGuild でメンバーの場合はメンバー・投稿を含む DTO を返すこと。
     */
    @Test
    void getMyGuild_whenMember_returnsDtoWithMembersAndPosts() {
        User owner = new User("master", "hash");
        owner.setId(10L);
        User member = new User("someone", "hash");
        member.setId(1L);
        Guild guild = new Guild("MyGuild", null, owner);
        guild.setId(5L);
        GuildMember membership = new GuildMember(guild, member);
        when(guildMemberRepository.findByUserId(1L)).thenReturn(List.of(membership));
        when(guildMemberRepository.findByGuildId(5L)).thenReturn(List.of(membership));
        when(learningService.getTotalMinutesByUserId(1L)).thenReturn(150L);
        when(learningService.getLevelInfo(150L)).thenReturn(new int[]{2, 50, 50});
        when(learningService.getThisMonthExpByUserId(1L)).thenReturn(50L);
        when(learningService.hasRecordedToday(1L)).thenReturn(true);
        when(guildPostRepository.findByGuildIdOrderByCreatedAtDesc(eq(5L), any(PageRequest.class)))
                .thenReturn(List.of());

        Optional<MyGuildDto> result = guildService.getMyGuild(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getGuildName()).isEqualTo("MyGuild");
        assertThat(result.get().getGuildMasterLoginId()).isEqualTo("master");
        assertThat(result.get().getMembers()).hasSize(1);
        assertThat(result.get().getMembers().get(0).getLoginId()).isEqualTo("someone");
        assertThat(result.get().getMembers().get(0).getLevel()).isEqualTo(2);
        assertThat(result.get().getMembers().get(0).getMonthlyExp()).isEqualTo(50L);
        assertThat(result.get().getMembers().get(0).getStatus()).isEqualTo("本日完了");
    }

    /**
     * getGuildMembersWithContribution が月間経験値でソートされたリストを返すこと。
     */
    @Test
    void getGuildMembersWithContribution_returnsSortedByMonthlyExp() {
        User u1 = new User("u1", "hash");
        u1.setId(1L);
        User u2 = new User("u2", "hash");
        u2.setId(2L);
        Guild guild = new Guild("G", null, u1);
        guild.setId(10L);
        when(guildMemberRepository.findByGuildId(10L)).thenReturn(
                List.of(new GuildMember(guild, u1), new GuildMember(guild, u2)));
        when(learningService.getTotalMinutesByUserId(1L)).thenReturn(100L);
        when(learningService.getTotalMinutesByUserId(2L)).thenReturn(250L);
        when(learningService.getLevelInfo(100L)).thenReturn(new int[]{2, 0, 100});
        when(learningService.getLevelInfo(250L)).thenReturn(new int[]{3, 50, 50});
        when(learningService.getThisMonthExpByUserId(1L)).thenReturn(20L);
        when(learningService.getThisMonthExpByUserId(2L)).thenReturn(50L);
        when(learningService.hasRecordedToday(1L)).thenReturn(false);
        when(learningService.hasRecordedToday(2L)).thenReturn(true);

        List<GuildMemberContribution> result = guildService.getGuildMembersWithContribution(10L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getLoginId()).isEqualTo("u2");
        assertThat(result.get(0).getLevel()).isEqualTo(3);
        assertThat(result.get(0).getMonthlyExp()).isEqualTo(50L);
        assertThat(result.get(0).getStatus()).isEqualTo("本日完了");
        assertThat(result.get(1).getLoginId()).isEqualTo("u1");
        assertThat(result.get(1).getLevel()).isEqualTo(2);
        assertThat(result.get(1).getStatus()).isEqualTo("学習中");
    }

    /**
     * getGuildPosts がリポジトリから取得した投稿リストを返すこと。
     */
    @Test
    void getGuildPosts_returnsPostsFromRepository() {
        User user = new User("u", "hash");
        user.setId(1L);
        Guild guild = new Guild("G", null, user);
        guild.setId(10L);
        GuildPost post = new GuildPost(guild, user, "hello");
        post.setCreatedAt(Instant.now());
        when(guildPostRepository.findByGuildIdOrderByCreatedAtDesc(eq(10L), any(PageRequest.class)))
                .thenReturn(List.of(post));

        List<GuildPostDto> result = guildService.getGuildPosts(10L, 20);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserLoginId()).isEqualTo("u");
        assertThat(result.get(0).getMessage()).isEqualTo("hello");
    }

    /**
     * postToGuild でメンバーの場合は投稿を保存すること。
     */
    @Test
    void postToGuild_whenMember_savesPost() {
        User user = new User("u", "hash");
        user.setId(1L);
        Guild guild = new Guild("G", null, user);
        guild.setId(10L);
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.existsByGuildIdAndUserId(10L, 1L)).thenReturn(true);
        when(guildPostRepository.save(any(GuildPost.class))).thenAnswer(inv -> inv.getArgument(0));

        guildService.postToGuild(10L, user, " 今日も頑張る  ");

        verify(guildPostRepository).save(any(GuildPost.class));
    }

    /**
     * postToGuild でメンバーでない場合は保存しないこと。
     */
    @Test
    void postToGuild_whenNotMember_doesNotSave() {
        User user = new User("u", "hash");
        user.setId(1L);
        Guild guild = new Guild("G", null, user);
        guild.setId(10L);
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.existsByGuildIdAndUserId(10L, 1L)).thenReturn(false);

        guildService.postToGuild(10L, user, "hello");

        verify(guildPostRepository, never()).save(any());
    }

    /**
     * postToGuild でメッセージが空の場合は保存しないこと。
     */
    @Test
    void postToGuild_whenMessageEmpty_doesNotSave() {
        User user = new User("u", "hash");
        user.setId(1L);
        Guild guild = new Guild("G", null, user);
        guild.setId(10L);
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.existsByGuildIdAndUserId(10L, 1L)).thenReturn(true);

        guildService.postToGuild(10L, user, "   ");

        verify(guildPostRepository, never()).save(any());
    }

    /**
     * postToGuild でメッセージが500文字超の場合は保存しないこと。
     */
    @Test
    void postToGuild_whenMessageOver500_doesNotSave() {
        User user = new User("u", "hash");
        user.setId(1L);
        Guild guild = new Guild("G", null, user);
        guild.setId(10L);
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.existsByGuildIdAndUserId(10L, 1L)).thenReturn(true);
        String longMessage = "a".repeat(501);

        guildService.postToGuild(10L, user, longMessage);

        verify(guildPostRepository, never()).save(any());
    }

    /**
     * postToGuild でメッセージが null の場合は保存しないこと。
     */
    @Test
    void postToGuild_whenMessageNull_doesNotSave() {
        User user = new User("u", "hash");
        user.setId(1L);
        Guild guild = new Guild("G", null, user);
        guild.setId(10L);
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.existsByGuildIdAndUserId(10L, 1L)).thenReturn(true);

        guildService.postToGuild(10L, user, null);

        verify(guildPostRepository, never()).save(any());
    }

    /**
     * leaveGuild でメンバーでない場合は何もしないこと。
     */
    @Test
    void leaveGuild_whenNotMember_doesNothing() {
        User user = new User("u", "hash");
        user.setId(1L);
        when(guildMemberRepository.findByGuildIdAndUserId(10L, 1L)).thenReturn(Optional.empty());

        guildService.leaveGuild(10L, user);

        verify(guildMemberRepository, never()).delete(any());
        verify(guildRepository, never()).delete(any());
    }

    /**
     * leaveGuild でオーナー以外のメンバーが脱退する場合はメンバーシップのみ削除すること。
     */
    @Test
    void leaveGuild_whenNotOwner_deletesMembershipOnly() {
        User owner = new User("owner", "hash");
        owner.setId(10L);
        User member = new User("member", "hash");
        member.setId(1L);
        Guild guild = new Guild("G", null, owner);
        guild.setId(10L);
        GuildMember membership = new GuildMember(guild, member);
        when(guildMemberRepository.findByGuildIdAndUserId(10L, 1L)).thenReturn(Optional.of(membership));
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));

        guildService.leaveGuild(10L, member);

        verify(guildMemberRepository).delete(membership);
        verify(guildRepository, never()).delete(any());
        verify(guildPostRepository, never()).deleteByGuildId(any());
    }

    /**
     * leaveGuild でオーナーが一人のメンバーの場合、投稿・メンバー・ギルドを削除すること。
     */
    @Test
    void leaveGuild_whenOwnerAndOnlyMember_deletesGuildAndPostsAndMembers() {
        User owner = new User("owner", "hash");
        owner.setId(1L);
        Guild guild = new Guild("G", null, owner);
        guild.setId(10L);
        GuildMember membership = new GuildMember(guild, owner);
        when(guildMemberRepository.findByGuildIdAndUserId(10L, 1L)).thenReturn(Optional.of(membership));
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.findByGuildId(10L)).thenReturn(List.of(membership));

        guildService.leaveGuild(10L, owner);

        verify(guildPostRepository).deleteByGuildId(10L);
        verify(guildMemberRepository).deleteByGuildId(10L);
        verify(guildRepository).delete(guild);
    }

    /**
     * leaveGuild でオーナーに他メンバーがいる場合、最古参加者を新オーナーにしてからメンバーシップを削除すること。
     */
    @Test
    void leaveGuild_whenOwnerWithOtherMembers_transfersOwnershipAndDeletesMembership() {
        User owner = new User("owner", "hash");
        owner.setId(1L);
        User other = new User("other", "hash");
        other.setId(2L);
        Guild guild = new Guild("G", null, owner);
        guild.setId(10L);
        GuildMember ownerMembership = new GuildMember(guild, owner);
        ownerMembership.setJoinedAt(Instant.EPOCH);
        GuildMember otherMembership = new GuildMember(guild, other);
        otherMembership.setJoinedAt(Instant.EPOCH.plusSeconds(3600));
        when(guildMemberRepository.findByGuildIdAndUserId(10L, 1L)).thenReturn(Optional.of(ownerMembership));
        when(guildRepository.findById(10L)).thenReturn(Optional.of(guild));
        when(guildMemberRepository.findByGuildId(10L)).thenReturn(List.of(ownerMembership, otherMembership));
        when(guildRepository.save(any(Guild.class))).thenAnswer(inv -> inv.getArgument(0));

        guildService.leaveGuild(10L, owner);

        verify(guildRepository).save(any(Guild.class));
        assertThat(guild.getOwner().getId()).isEqualTo(2L);
        verify(guildMemberRepository).delete(ownerMembership);
        verify(guildPostRepository, never()).deleteByGuildId(any());
        verify(guildRepository, never()).delete(any());
    }
}
