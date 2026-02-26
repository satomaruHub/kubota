package com.hackathon.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.hackathon.domain.LearningRecord;
import com.hackathon.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

@DataJpaTest
class LearningRecordRepositoryTest {

    @Autowired
    LearningRecordRepository learningRecordRepository;
    @Autowired
    UserRepository userRepository;

    @Test
    void saveAndFindByUserIdOrderByRecordedAtDesc() {
        User u = userRepository.save(new User("u", "hash"));
        learningRecordRepository.save(new LearningRecord(u, 30, "memo1"));
        learningRecordRepository.save(new LearningRecord(u, 60, "memo2"));
        var page = learningRecordRepository.findByUserIdOrderByRecordedAtDesc(u.getId(), PageRequest.of(0, 10));
        assertThat(page).hasSize(2);
    }

    @Test
    void sumMinutesByUserId_returnsTotal() {
        User u = userRepository.save(new User("u", "hash"));
        learningRecordRepository.save(new LearningRecord(u, 30, null));
        learningRecordRepository.save(new LearningRecord(u, 45, null));
        long sum = learningRecordRepository.sumMinutesByUserId(u.getId());
        assertThat(sum).isEqualTo(75);
    }

    @Test
    void sumMinutesByUserId_whenNoRecords_returnsZero() {
        User u = userRepository.save(new User("u", "hash"));
        assertThat(learningRecordRepository.sumMinutesByUserId(u.getId())).isEqualTo(0);
    }
}
