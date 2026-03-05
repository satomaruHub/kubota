package com.hackathon.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hackathon.domain.LearningRecord;
import com.hackathon.domain.User;
import com.hackathon.dto.LearningChartData;
import com.hackathon.dto.LearningRecordForm;
import com.hackathon.repository.LearningRecordRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

/**
 * {@link LearningService} の単体テスト。
 */
@ExtendWith(MockitoExtension.class)
class LearningServiceTest {

    /** 学習記録リポジトリのモック */
    @Mock
    LearningRecordRepository learningRecordRepository;

    /** テスト対象の学習サービス */
    @InjectMocks
    LearningService learningService;

    /**
     * getTotalMinutesByUserId がリポジトリの合計分数を返すこと。
     */
    @Test
    void getTotalMinutesByUserId_returnsSumFromRepository() {
        when(learningRecordRepository.sumMinutesByUserId(1L)).thenReturn(120L);
        long result = learningService.getTotalMinutesByUserId(1L);
        assertThat(result).isEqualTo(120L);
        verify(learningRecordRepository).sumMinutesByUserId(1L);
    }

    /**
     * getRecentRecords がリポジトリから取得した記録を返すこと。
     */
    @Test
    void getRecentRecords_returnsRecordsFromRepository() {
        User user = new User("u", "hash");
        user.setId(1L);
        LearningRecord record = new LearningRecord(user, 30, "memo");
        record.setId(1L);
        PageRequest page = PageRequest.of(0, 10);
        when(learningRecordRepository.findByUserIdOrderByRecordedAtDesc(1L, page))
                .thenReturn(List.of(record));
        List<LearningRecord> result = learningService.getRecentRecords(1L, 10);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMinutes()).isEqualTo(30);
        assertThat(result.get(0).getMemo()).isEqualTo("memo");
        verify(learningRecordRepository).findByUserIdOrderByRecordedAtDesc(1L, page);
    }

    /**
     * record が学習記録を保存し返すこと。
     */
    @Test
    void record_savesAndReturnsLearningRecord() {
        User user = new User("u", "hash");
        user.setId(1L);
        LearningRecordForm form = new LearningRecordForm();
        form.setMinutes(45);
        form.setMemo("English");
        LearningRecord saved = new LearningRecord(user, 45, "English");
        saved.setId(1L);
        when(learningRecordRepository.save(any(LearningRecord.class))).thenReturn(saved);
        LearningRecord result = learningService.record(user, form);
        assertThat(result).isNotNull();
        assertThat(result.getMinutes()).isEqualTo(45);
        assertThat(result.getMemo()).isEqualTo("English");
        verify(learningRecordRepository).save(any(LearningRecord.class));
    }

    /**
     * getLevelInfo で 0 のときレベル1・0/100 を返すこと。
     */
    @Test
    void getLevelInfo_whenZero_returnsLevel1() {
        int[] result = learningService.getLevelInfo(0L);
        assertThat(result).containsExactly(1, 0, 100);
    }

    /**
     * getLevelInfo で 50 経験値のときレベル1・50/50 を返すこと。
     */
    @Test
    void getLevelInfo_when50Exp_returnsLevel1With50ToNext() {
        int[] result = learningService.getLevelInfo(50L);
        assertThat(result).containsExactly(1, 50, 50);
    }

    /**
     * getLevelInfo で 100 経験値のときレベル2を返すこと。
     */
    @Test
    void getLevelInfo_when100Exp_returnsLevel2() {
        int[] result = learningService.getLevelInfo(100L);
        assertThat(result).containsExactly(2, 0, 100);
    }

    /**
     * getLevelInfo で 250 経験値のときレベル3・50/50 を返すこと。
     */
    @Test
    void getLevelInfo_when250Exp_returnsLevel3With50InLevel() {
        int[] result = learningService.getLevelInfo(250L);
        assertThat(result).containsExactly(3, 50, 50);
    }

    /**
     * getThisMonthExpByUserId が今月の合計をリポジトリから返すこと。
     */
    @Test
    void getThisMonthExpByUserId_returnsSumFromRepository() {
        when(learningRecordRepository.sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(80L);
        long result = learningService.getThisMonthExpByUserId(1L);
        assertThat(result).isEqualTo(80L);
        verify(learningRecordRepository).sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class));
    }

    /**
     * getLastMonthExpByUserId が先月の合計をリポジトリから返すこと。
     */
    @Test
    void getLastMonthExpByUserId_returnsSumFromRepository() {
        when(learningRecordRepository.sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(120L);
        long result = learningService.getLastMonthExpByUserId(1L);
        assertThat(result).isEqualTo(120L);
        verify(learningRecordRepository).sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class));
    }

    /**
     * hasRecordedToday で本日記録がある場合は true を返すこと。
     */
    @Test
    void hasRecordedToday_whenHasMinutes_returnsTrue() {
        when(learningRecordRepository.sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(30L);
        boolean result = learningService.hasRecordedToday(1L);
        assertThat(result).isTrue();
    }

    /**
     * hasRecordedToday で本日記録がない場合は false を返すこと。
     */
    @Test
    void hasRecordedToday_whenNoMinutes_returnsFalse() {
        when(learningRecordRepository.sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(0L);
        boolean result = learningService.hasRecordedToday(1L);
        assertThat(result).isFalse();
    }

    /**
     * getCurrentStreak で記録がない場合は 0 を返すこと。
     */
    @Test
    void getCurrentStreak_whenNoRecords_returnsZero() {
        when(learningRecordRepository.findByUserIdOrderByRecordedAtDesc(eq(1L), any(PageRequest.class)))
                .thenReturn(List.of());
        int result = learningService.getCurrentStreak(1L);
        assertThat(result).isZero();
    }

    /**
     * getCurrentStreak で直近の記録が今日でない場合は 0 を返すこと。
     */
    @Test
    void getCurrentStreak_whenLatestNotToday_returnsZero() {
        User user = new User("u", "hash");
        user.setId(1L);
        ZoneId zone = ZoneId.systemDefault();
        LocalDate yesterday = LocalDate.now(zone).minusDays(1);
        Instant inst = yesterday.atStartOfDay(zone).toInstant();
        LearningRecord r = new LearningRecord(user, 10, null);
        r.setRecordedAt(inst);
        when(learningRecordRepository.findByUserIdOrderByRecordedAtDesc(eq(1L), any(PageRequest.class)))
                .thenReturn(List.of(r));
        int result = learningService.getCurrentStreak(1L);
        assertThat(result).isZero();
    }

    /**
     * getCurrentStreak で今日・昨日・一昨日と連続して記録がある場合は 3 を返すこと。
     */
    @Test
    void getCurrentStreak_whenConsecutiveThreeDays_returnsThree() {
        User user = new User("u", "hash");
        user.setId(1L);
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        LearningRecord r1 = new LearningRecord(user, 10, null);
        r1.setRecordedAt(today.atStartOfDay(zone).plusHours(12).toInstant());
        LearningRecord r2 = new LearningRecord(user, 20, null);
        r2.setRecordedAt(today.minusDays(1).atStartOfDay(zone).plusHours(12).toInstant());
        LearningRecord r3 = new LearningRecord(user, 15, null);
        r3.setRecordedAt(today.minusDays(2).atStartOfDay(zone).plusHours(12).toInstant());
        when(learningRecordRepository.findByUserIdOrderByRecordedAtDesc(eq(1L), any(PageRequest.class)))
                .thenReturn(List.of(r1, r2, r3));
        int result = learningService.getCurrentStreak(1L);
        assertThat(result).isEqualTo(3);
    }

    /**
     * getDailyLearningChartForMonth が指定月の日別ラベルとデータを返すこと。
     */
    @Test
    void getDailyLearningChartForMonth_returnsDailyDataForMonth() {
        YearMonth march = YearMonth.of(2025, 3);
        when(learningRecordRepository.findByUserIdAndRecordedAtBetweenOrderByRecordedAtAsc(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of());
        LearningChartData result = learningService.getDailyLearningChartForMonth(1L, march);
        assertThat(result.getLabels()).hasSize(31);
        assertThat(result.getData()).hasSize(31);
        assertThat(result.getLabels().get(0)).isEqualTo("3/1");
        assertThat(result.getLabels().get(30)).isEqualTo("3/31");
        assertThat(result.getData()).containsOnly(0L);
    }
}
