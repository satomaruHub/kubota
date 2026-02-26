package com.hackathon.repository;

import com.hackathon.domain.LearningRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LearningRecordRepository extends JpaRepository<LearningRecord, Long> {

    List<LearningRecord> findByUserIdOrderByRecordedAtDesc(Long userId, org.springframework.data.domain.Pageable pageable);

    @Query("SELECT COALESCE(SUM(r.minutes), 0) FROM LearningRecord r WHERE r.user.id = :userId")
    long sumMinutesByUserId(@Param("userId") Long userId);
}
