package com.hackathon.service;

import com.hackathon.domain.LearningRecord;
import com.hackathon.domain.User;
import com.hackathon.dto.LearningChartData;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
     * 指定ユーザーの連続学習日数（ストリーク）を返す。
     * 今日を含む連続した「学習記録がある日」の日数をカウントする。今日記録がなければ 0。
     *
     * @param userId ユーザーID
     * @return 連続学習日数（今日記録がなければ 0）
     */
    public int getCurrentStreak(Long userId) {
        ZoneId zone = ZoneId.systemDefault();
        List<LocalDate> recordedDates = learningRecordRepository
                .findByUserIdOrderByRecordedAtDesc(userId, PageRequest.of(0, 365)).stream()
                .map(r -> r.getRecordedAt().atZone(zone).toLocalDate())
                .distinct()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
        if (recordedDates.isEmpty()) {
            return 0;
        }
        LocalDate today = LocalDate.now(zone);
        if (!recordedDates.get(0).equals(today)) {
            return 0;
        }
        int streak = 1;
        LocalDate prev = today;
        for (int i = 1; i < recordedDates.size(); i++) {
            LocalDate d = recordedDates.get(i);
            if (prev.minusDays(1).equals(d)) {
                streak++;
                prev = d;
            } else {
                break;
            }
        }
        return streak;
    }

    /**
     * 指定した月の日別学習時間をグラフ用に取得する。ラベルは「3/1」「3/2」のような日付形式。
     *
     * @param userId ユーザーID
     * @param yearMonth 対象年月
     * @return その月の日別ラベルと分数のグラフデータ
     */
    public LearningChartData getDailyLearningChartForMonth(Long userId, YearMonth yearMonth) {
        ZoneId zone = ZoneId.systemDefault();
        Instant from = yearMonth.atDay(1).atStartOfDay(zone).toInstant();
        Instant to = yearMonth.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant();
        List<LearningRecord> records = learningRecordRepository
                .findByUserIdAndRecordedAtBetweenOrderByRecordedAtAsc(userId, from, to);
        Map<LocalDate, Long> minutesByDate = records.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getRecordedAt().atZone(zone).toLocalDate(),
                        Collectors.summingLong(LearningRecord::getMinutes)));

        DateTimeFormatter labelFormat = DateTimeFormatter.ofPattern("M/d");
        int daysInMonth = yearMonth.lengthOfMonth();
        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate d = yearMonth.atDay(day);
            labels.add(d.format(labelFormat));
            data.add(minutesByDate.getOrDefault(d, 0L));
        }
        return new LearningChartData(labels, data);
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
