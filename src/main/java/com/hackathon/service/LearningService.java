package com.hackathon.service;

import com.hackathon.domain.LearningRecord;
import com.hackathon.domain.User;
import com.hackathon.dto.LearningRecordForm;
import com.hackathon.repository.LearningRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 学習記録に関する業務処理を提供するサービス。
 */
@Service
@RequiredArgsConstructor
public class LearningService {

    /** 学習記録リポジトリ */
    private final LearningRecordRepository learningRecordRepository;

    /**
     * 指定ユーザーの学習時間合計（分）を取得する。
     *
     * @param userId ユーザーID
     * @return 合計学習時間（分）
     */
    public long getTotalMinutesByUserId(Long userId) {
        return learningRecordRepository.sumMinutesByUserId(userId);
    }

    /**
     * 指定ユーザーの直近の学習記録を取得する。
     *
     * @param userId ユーザーID
     * @param limit 取得件数
     * @return 記録日時降順の学習記録リスト
     */
    public List<LearningRecord> getRecentRecords(Long userId, int limit) {
        return learningRecordRepository.findByUserIdOrderByRecordedAtDesc(userId, PageRequest.of(0, limit));
    }

    /**
     * フォームの内容で学習記録を1件登録する。
     *
     * @param user 記録するユーザー
     * @param form 学習記録フォーム
     * @return 登録された学習記録
     */
    @Transactional
    public LearningRecord record(User user, LearningRecordForm form) {
        LearningRecord record = new LearningRecord(user, form.getMinutes(), form.getMemo());
        return learningRecordRepository.save(record);
    }
}
