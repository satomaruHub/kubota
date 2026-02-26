package com.hackathon.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.hackathon.domain.Guild;
import com.hackathon.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class GuildRepositoryTest {

    @Autowired
    GuildRepository guildRepository;
    @Autowired
    UserRepository userRepository;

    @Test
    void findByName_returnsGuildWhenExists() {
        User owner = userRepository.save(new User("owner", "hash"));
        Guild guild = guildRepository.save(new Guild("MyGuild", "Desc", owner));
        assertThat(guildRepository.findByName("MyGuild")).isPresent();
        assertThat(guildRepository.findByName("MyGuild").get().getId()).isEqualTo(guild.getId());
    }

    @Test
    void existsByName_returnsTrueWhenExists() {
        User owner = userRepository.save(new User("o", "hash"));
        guildRepository.save(new Guild("GuildA", null, owner));
        assertThat(guildRepository.existsByName("GuildA")).isTrue();
    }

    @Test
    void existsByName_returnsFalseWhenNotExists() {
        assertThat(guildRepository.existsByName("NoGuild")).isFalse();
    }

    @Test
    void findByNameContainingIgnoreCase_returnsMatchingGuilds() {
        User owner = userRepository.save(new User("o", "hash"));
        guildRepository.save(new Guild("Alpha", null, owner));
        guildRepository.save(new Guild("Beta", null, owner));
        var list = guildRepository.findByNameContainingIgnoreCaseOrderByName("alp");
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getName()).isEqualTo("Alpha");
    }
}
