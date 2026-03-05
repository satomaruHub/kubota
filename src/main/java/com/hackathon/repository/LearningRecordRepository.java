package com.hackathon.repository;

import com.hackathon.domain.LearningRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

/**
 * 学習記録エンティティのリポジトリ。
 */
public interface LearningRecordRepository extends JpaRepository<LearningRecord, Long> {

    /**
     * ユーザーIDで学習記録を検索し、記録日時の降順でページング取得する。
     *
     * @param userId ユーザーID
     * @param pageable ページ情報
     * @return 該当学習記録のリスト
     */
    List<LearningRecord> findByUserIdOrderByRecordedAtDesc(Long userId, org.springframework.data.domain.Pageable pageable);

    /**
     * 指定ユーザーの学習時間の合計（分）を返す。
     *
     * @param userId ユーザーID
     * @return 合計学習時間（分）
     */
    @Query("SELECT COALESCE(SUM(r.minutes), 0) FROM LearningRecord r WHERE r.user.id = :userId")
    long sumMinutesByUserId(@Param("userId") Long userId);

    /**
     * 指定ユーザーの指定期間内の学習時間合計（分）を返す。
     *
     * @param userId ユーザーID
     * @param from 開始日時（以上）
     * @param to 終了日時（未満）
     * @return 合計学習時間（分）
     */
    @Query("SELECT COALESCE(SUM(r.minutes), 0) FROM LearningRecord r WHERE r.user.id = :userId AND r.recordedAt >= :from AND r.recordedAt < :to")
    long sumMinutesByUserIdBetween(@Param("userId") Long userId, @Param("from") Instant from, @Param("to") Instant to);

    /**
     * 指定ユーザーの指定期間内の学習記録を記録日時昇順で取得する。
     *
     * @param userId ユーザーID
     * @param from 開始日時（以上）
     * @param to 終了日時（未満）
     * @return 該当学習記録のリスト
     */
    List<LearningRecord> findByUserIdAndRecordedAtBetweenOrderByRecordedAtAsc(Long userId, Instant from, Instant to);
}
