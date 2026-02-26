package com.hackathon.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.hackathon.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    UserRepository userRepository;

    @Test
    void findByLoginId_returnsUserWhenExists() {
        User user = userRepository.save(new User("user1", "hash"));
        assertThat(userRepository.findByLoginId("user1")).isPresent();
        assertThat(userRepository.findByLoginId("user1").get().getId()).isEqualTo(user.getId());
    }

    @Test
    void findByLoginId_returnsEmptyWhenNotExists() {
        assertThat(userRepository.findByLoginId("nonexistent")).isEmpty();
    }

    @Test
    void existsByLoginId_returnsTrueWhenExists() {
        userRepository.save(new User("existing", "hash"));
        assertThat(userRepository.existsByLoginId("existing")).isTrue();
    }

    @Test
    void existsByLoginId_returnsFalseWhenNotExists() {
        assertThat(userRepository.existsByLoginId("nonexistent")).isFalse();
    }
}
