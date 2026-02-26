package com.hackathon.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hackathon.domain.LearningRecord;
import com.hackathon.domain.User;
import com.hackathon.dto.LearningRecordForm;
import com.hackathon.repository.LearningRecordRepository;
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
}
