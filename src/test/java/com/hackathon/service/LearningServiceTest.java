package com.hackathon.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hackathon.domain.LearningRecord;
import com.hackathon.domain.User;
import com.hackathon.dto.LearningRecordForm;
import com.hackathon.repository.LearningRecordRepository;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class LearningServiceTest {

    @Mock
    LearningRecordRepository learningRecordRepository;

    @InjectMocks
    LearningService learningService;

    @Test
    void getTotalMinutesByUserId_returnsSumFromRepository() {
        when(learningRecordRepository.sumMinutesByUserId(1L)).thenReturn(120L);
        long result = learningService.getTotalMinutesByUserId(1L);
        assertThat(result).isEqualTo(120L);
        verify(learningRecordRepository).sumMinutesByUserId(1L);
    }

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

    @Test
    void getLevelInfo_whenZero_returnsLevel1() {
        int[] result = learningService.getLevelInfo(0L);
        assertThat(result).containsExactly(1, 0, 100);
    }

    @Test
    void getLevelInfo_when50Exp_returnsLevel1With50ToNext() {
        int[] result = learningService.getLevelInfo(50L);
        assertThat(result).containsExactly(1, 50, 50);
    }

    @Test
    void getLevelInfo_when100Exp_returnsLevel2() {
        int[] result = learningService.getLevelInfo(100L);
        assertThat(result).containsExactly(2, 0, 100);
    }

    @Test
    void getLevelInfo_when250Exp_returnsLevel3With50InLevel() {
        int[] result = learningService.getLevelInfo(250L);
        assertThat(result).containsExactly(3, 50, 50);
    }

    @Test
    void getThisMonthExpByUserId_returnsSumFromRepository() {
        when(learningRecordRepository.sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(80L);
        long result = learningService.getThisMonthExpByUserId(1L);
        assertThat(result).isEqualTo(80L);
        verify(learningRecordRepository).sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class));
    }

    @Test
    void getLastMonthExpByUserId_returnsSumFromRepository() {
        when(learningRecordRepository.sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(120L);
        long result = learningService.getLastMonthExpByUserId(1L);
        assertThat(result).isEqualTo(120L);
        verify(learningRecordRepository).sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class));
    }

    @Test
    void hasRecordedToday_whenHasMinutes_returnsTrue() {
        when(learningRecordRepository.sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(30L);
        boolean result = learningService.hasRecordedToday(1L);
        assertThat(result).isTrue();
    }

    @Test
    void hasRecordedToday_whenNoMinutes_returnsFalse() {
        when(learningRecordRepository.sumMinutesByUserIdBetween(eq(1L), any(Instant.class), any(Instant.class)))
                .thenReturn(0L);
        boolean result = learningService.hasRecordedToday(1L);
        assertThat(result).isFalse();
    }
}
