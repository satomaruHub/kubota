package com.hackathon.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学習記録登録フォームの入力値（Bean Validation 用）。
 */
@Data
public class LearningRecordForm {

    /** 学習時間（分） */
    @NotNull(message = "学習時間を入力してください")
    @Min(value = 1, message = "1分以上で入力してください")
    private Integer minutes;

    /** メモ */
    private String memo;
}
