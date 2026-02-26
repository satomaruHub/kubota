package com.hackathon.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "learning_records")
@Getter
@Setter
@NoArgsConstructor
public class LearningRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** 学習時間（分） */
    @Column(name = "minutes", nullable = false)
    private int minutes;

    @Column(name = "memo", length = 500)
    private String memo;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt = Instant.now();

    public LearningRecord(User user, int minutes, String memo) {
        this.user = user;
        this.minutes = minutes;
        this.memo = memo;
    }
}
