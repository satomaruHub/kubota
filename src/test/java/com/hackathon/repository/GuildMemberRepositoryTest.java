package com.hackathon.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.hackathon.domain.Guild;
import com.hackathon.domain.GuildMember;
import com.hackathon.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class GuildMemberRepositoryTest {

    @Autowired
    GuildMemberRepository guildMemberRepository;
    @Autowired
    GuildRepository guildRepository;
    @Autowired
    UserRepository userRepository;

    @Test
    void findByGuildId_returnsMembers() {
        User u = userRepository.save(new User("u", "hash"));
        Guild g = guildRepository.save(new Guild("G", null, u));
        guildMemberRepository.save(new GuildMember(g, u));
        assertThat(guildMemberRepository.findByGuildId(g.getId())).hasSize(1);
    }

    @Test
    void findByUserId_returnsMembers() {
        User u = userRepository.save(new User("u", "hash"));
        Guild g = guildRepository.save(new Guild("G", null, u));
        guildMemberRepository.save(new GuildMember(g, u));
        assertThat(guildMemberRepository.findByUserId(u.getId())).hasSize(1);
    }

    @Test
    void existsByGuildIdAndUserId_whenExists_returnsTrue() {
        User u = userRepository.save(new User("u", "hash"));
        Guild g = guildRepository.save(new Guild("G", null, u));
        guildMemberRepository.save(new GuildMember(g, u));
        assertThat(guildMemberRepository.existsByGuildIdAndUserId(g.getId(), u.getId())).isTrue();
    }

    @Test
    void existsByGuildIdAndUserId_whenNotExists_returnsFalse() {
        User u = userRepository.save(new User("u", "hash"));
        Guild g = guildRepository.save(new Guild("G", null, u));
        assertThat(guildMemberRepository.existsByGuildIdAndUserId(g.getId(), u.getId())).isFalse();
    }
}
