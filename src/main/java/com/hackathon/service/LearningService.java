package com.hackathon.service;

import com.hackathon.domain.LearningRecord;
import com.hackathon.domain.User;
import com.hackathon.dto.LearningRecordForm;
import com.hackathon.repository.LearningRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * 学習記録に関する業務処理を提供するサービス。
 * 1分 = 1 EXP。レベルは累計EXPから算出（100 EXP ごとにレベル1上昇）。
 */
@Service
@RequiredArgsConstructor
public class LearningService {

    /** 1レベルに必要なEXP */
    private static final int EXP_PER_LEVEL = 100;

    /** 学習記録リポジトリ */
    private final LearningRecordRepository learningRecordRepository;

    /**
     * 指定ユーザーの学習時間合計（分）を取得する。＝累計EXP。
     *
     * @param userId ユーザーID
     * @return 合計学習時間（分）
     */
    public long getTotalMinutesByUserId(Long userId) {
        return learningRecordRepository.sumMinutesByUserId(userId);
    }

    /**
     * 指定ユーザーの今月の獲得EXP（分）を取得する。
     *
     * @param userId ユーザーID
     * @return 今月の学習時間（分）＝今月のEXP
     */
    public long getThisMonthExpByUserId(Long userId) {
        YearMonth now = YearMonth.now();
        ZonedDateTime start = now.atDay(1).atStartOfDay(ZoneId.systemDefault());
        ZonedDateTime end = now.plusMonths(1).atDay(1).atStartOfDay(ZoneId.systemDefault());
        return learningRecordRepository.sumMinutesByUserIdBetween(userId, start.toInstant(), end.toInstant());
    }

    /**
     * 指定ユーザーの先月の獲得EXP（分）を取得する。
     *
     * @param userId ユーザーID
     * @return 先月の学習時間（分）
     */
    public long getLastMonthExpByUserId(Long userId) {
        YearMonth last = YearMonth.now().minusMonths(1);
        ZonedDateTime start = last.atDay(1).atStartOfDay(ZoneId.systemDefault());
        ZonedDateTime end = last.plusMonths(1).atDay(1).atStartOfDay(ZoneId.systemDefault());
        return learningRecordRepository.sumMinutesByUserIdBetween(userId, start.toInstant(), end.toInstant());
    }

    /**
     * 累計EXPからレベル情報を返す。レベル = 1 + totalExp / 100。次のレベルまでに必要なEXPは 100 - (totalExp % 100)。
     *
     * @param totalExp 累計EXP（分）
     * @return [0]=現在レベル, [1]=現在レベル内のEXP, [2]=次のレベルまでに必要なEXP
     */
    public int[] getLevelInfo(long totalExp) {
        int level = totalExp == 0 ? 1 : (int) (1 + totalExp / EXP_PER_LEVEL);
        int expInLevel = (int) (totalExp % EXP_PER_LEVEL);
        int expToNext = EXP_PER_LEVEL - expInLevel;
        return new int[]{level, expInLevel, expToNext};
    }

    /**
     * 指定ユーザーが本日すでに学習記録を登録しているか（本日完了か）を返す。
     *
     * @param userId ユーザーID
     * @return 本日1件以上記録していれば true
     */
    public boolean hasRecordedToday(Long userId) {
        LocalDate today = LocalDate.now();
        ZonedDateTime start = today.atStartOfDay(ZoneId.systemDefault());
        ZonedDateTime end = today.plusDays(1).atStartOfDay(ZoneId.systemDefault());
        long minutes = learningRecordRepository.sumMinutesByUserIdBetween(userId, start.toInstant(), end.toInstant());
        return minutes > 0;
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
