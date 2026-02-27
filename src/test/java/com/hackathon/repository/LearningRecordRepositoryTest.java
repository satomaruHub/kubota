package com.hackathon.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.hackathon.domain.LearningRecord;
import com.hackathon.domain.User;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

/**
 * {@link LearningRecordRepository} の Data JPA テスト。
 */
@DataJpaTest
class LearningRecordRepositoryTest {

    /** 学習記録リポジトリ */
    @Autowired
    LearningRecordRepository learningRecordRepository;
    /** ユーザーリポジトリ */
    @Autowired
    UserRepository userRepository;

    /**
     * 保存した学習記録をユーザーID・記録日時降順で取得できること。
     */
    @Test
    void saveAndFindByUserIdOrderByRecordedAtDesc() {
        User u = userRepository.save(new User("u", "hash"));
        learningRecordRepository.save(new LearningRecord(u, 30, "memo1"));
        learningRecordRepository.save(new LearningRecord(u, 60, "memo2"));
        var page = learningRecordRepository.findByUserIdOrderByRecordedAtDesc(u.getId(), PageRequest.of(0, 10));
        assertThat(page).hasSize(2);
    }

    /**
     * sumMinutesByUserId がユーザーごとの合計分数を返すこと。
     */
    @Test
    void sumMinutesByUserId_returnsTotal() {
        User u = userRepository.save(new User("u", "hash"));
        learningRecordRepository.save(new LearningRecord(u, 30, null));
        learningRecordRepository.save(new LearningRecord(u, 45, null));
        long sum = learningRecordRepository.sumMinutesByUserId(u.getId());
        assertThat(sum).isEqualTo(75);
    }

    /**
     * 記録がない場合、sumMinutesByUserId が 0 を返すこと。
     */
    @Test
    void sumMinutesByUserId_whenNoRecords_returnsZero() {
        User u = userRepository.save(new User("u", "hash"));
        assertThat(learningRecordRepository.sumMinutesByUserId(u.getId())).isEqualTo(0);
    }

    /**
     * sumMinutesByUserIdBetween が指定期間内の合計分数を返すこと。
     */
    @Test
    void sumMinutesByUserIdBetween_returnsSumInRange() {
        User u = userRepository.save(new User("u", "hash"));
        Instant febStart = Instant.parse("2025-02-01T00:00:00Z");
        Instant marStart = Instant.parse("2025-03-01T00:00:00Z");
        LearningRecord r1 = new LearningRecord(u, 20, null);
        r1.setRecordedAt(Instant.parse("2025-02-10T12:00:00Z"));
        LearningRecord r2 = new LearningRecord(u, 35, null);
        r2.setRecordedAt(Instant.parse("2025-02-15T12:00:00Z"));
        LearningRecord r3 = new LearningRecord(u, 100, null);
        r3.setRecordedAt(Instant.parse("2025-03-05T12:00:00Z"));
        learningRecordRepository.save(r1);
        learningRecordRepository.save(r2);
        learningRecordRepository.save(r3);

        long sum = learningRecordRepository.sumMinutesByUserIdBetween(u.getId(), febStart, marStart);

        assertThat(sum).isEqualTo(55);
    }

    /**
     * 指定期間に記録がない場合、sumMinutesByUserIdBetween が 0 を返すこと。
     */
    @Test
    void sumMinutesByUserIdBetween_whenNoRecordsInRange_returnsZero() {
        User u = userRepository.save(new User("u", "hash"));
        Instant febStart = Instant.parse("2025-02-01T00:00:00Z");
        Instant febEnd = Instant.parse("2025-02-28T23:59:59Z");

        long sum = learningRecordRepository.sumMinutesByUserIdBetween(u.getId(), febStart, febEnd);

        assertThat(sum).isEqualTo(0);
    }
}
