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

@Service
@RequiredArgsConstructor
public class LearningService {

    private final LearningRecordRepository learningRecordRepository;

    public long getTotalMinutesByUserId(Long userId) {
        return learningRecordRepository.sumMinutesByUserId(userId);
    }

    public List<LearningRecord> getRecentRecords(Long userId, int limit) {
        return learningRecordRepository.findByUserIdOrderByRecordedAtDesc(userId, PageRequest.of(0, limit));
    }

    @Transactional
    public LearningRecord record(User user, LearningRecordForm form) {
        LearningRecord record = new LearningRecord(user, form.getMinutes(), form.getMemo());
        return learningRecordRepository.save(record);
    }
}
