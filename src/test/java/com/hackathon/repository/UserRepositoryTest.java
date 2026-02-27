package com.hackathon.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.hackathon.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

/**
 * {@link UserRepository} の Data JPA テスト。
 */
@DataJpaTest
class UserRepositoryTest {

    /** ユーザーリポジトリ */
    @Autowired
    UserRepository userRepository;

    /**
     * 存在するログインIDで findByLoginId がユーザーを返すこと。
     */
    @Test
    void findByLoginId_returnsUserWhenExists() {
        User user = userRepository.save(new User("user1", "hash"));
        assertThat(userRepository.findByLoginId("user1")).isPresent();
        assertThat(userRepository.findByLoginId("user1").get().getId()).isEqualTo(user.getId());
    }

    /**
     * 存在しないログインIDで findByLoginId が empty を返すこと。
     */
    @Test
    void findByLoginId_returnsEmptyWhenNotExists() {
        assertThat(userRepository.findByLoginId("nonexistent")).isEmpty();
    }

    /**
     * 存在するログインIDで existsByLoginId が true を返すこと。
     */
    @Test
    void existsByLoginId_returnsTrueWhenExists() {
        userRepository.save(new User("existing", "hash"));
        assertThat(userRepository.existsByLoginId("existing")).isTrue();
    }

    /**
     * 存在しないログインIDで existsByLoginId が false を返すこと。
     */
    @Test
    void existsByLoginId_returnsFalseWhenNotExists() {
        assertThat(userRepository.existsByLoginId("nonexistent")).isFalse();
    }
}
