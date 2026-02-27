package com.hackathon.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.hackathon.domain.Guild;
import com.hackathon.domain.GuildMember;
import com.hackathon.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

/**
 * {@link GuildMemberRepository} の Data JPA テスト。
 */
@DataJpaTest
class GuildMemberRepositoryTest {

    /** ギルドメンバーリポジトリ */
    @Autowired
    GuildMemberRepository guildMemberRepository;
    /** ギルドリポジトリ */
    @Autowired
    GuildRepository guildRepository;
    /** ユーザーリポジトリ */
    @Autowired
    UserRepository userRepository;

    /**
     * findByGuildId がギルドに属するメンバーを返すこと。
     */
    @Test
    void findByGuildId_returnsMembers() {
        User u = userRepository.save(new User("u", "hash"));
        Guild g = guildRepository.save(new Guild("G", null, u));
        guildMemberRepository.save(new GuildMember(g, u));
        assertThat(guildMemberRepository.findByGuildId(g.getId())).hasSize(1);
    }

    /**
     * findByUserId がユーザーが所属するギルドのメンバー情報を返すこと。
     */
    @Test
    void findByUserId_returnsMembers() {
        User u = userRepository.save(new User("u", "hash"));
        Guild g = guildRepository.save(new Guild("G", null, u));
        guildMemberRepository.save(new GuildMember(g, u));
        assertThat(guildMemberRepository.findByUserId(u.getId())).hasSize(1);
    }

    /**
     * ギルド・ユーザーの組み合わせが存在する場合、existsByGuildIdAndUserId が true を返すこと。
     */
    @Test
    void existsByGuildIdAndUserId_whenExists_returnsTrue() {
        User u = userRepository.save(new User("u", "hash"));
        Guild g = guildRepository.save(new Guild("G", null, u));
        guildMemberRepository.save(new GuildMember(g, u));
        assertThat(guildMemberRepository.existsByGuildIdAndUserId(g.getId(), u.getId())).isTrue();
    }

    /**
     * ギルド・ユーザーの組み合わせが存在しない場合、existsByGuildIdAndUserId が false を返すこと。
     */
    @Test
    void existsByGuildIdAndUserId_whenNotExists_returnsFalse() {
        User u = userRepository.save(new User("u", "hash"));
        Guild g = guildRepository.save(new Guild("G", null, u));
        assertThat(guildMemberRepository.existsByGuildIdAndUserId(g.getId(), u.getId())).isFalse();
    }
}
