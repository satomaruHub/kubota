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
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * 学習記録エンティティ。ユーザーの学習時間とメモを保持する。
 */
@Entity
@Table(name = "learning_records")
@Getter
@Setter
@NoArgsConstructor
public class LearningRecord {

    /** 主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 記録したユーザー */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** 学習時間（分） */
    @Column(name = "minutes", nullable = false)
    private int minutes;

    /** メモ（任意） */
    @Column(name = "memo", length = 500)
    private String memo;

    /** 記録日時 */
    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt = Instant.now();

    /**
     * ユーザー・学習時間・メモを指定して学習記録を生成する。
     *
     * @param user 記録したユーザー
     * @param minutes 学習時間（分）
     * @param memo メモ（null可）
     */
    public LearningRecord(User user, int minutes, String memo) {
        this.user = user;
        this.minutes = minutes;
        this.memo = memo;
    }

    /**
     * 記録日時を「yyyy/MM/dd HH:mm」形式で返す（表示用）。
     *
     * @return フォーマット済みの日時文字列
     */
    @Transient
    public String getRecordedAtFormatted() {
        return recordedAt == null ? "" : DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm")
                .format(recordedAt.atZone(ZoneId.systemDefault()));
    }
}
