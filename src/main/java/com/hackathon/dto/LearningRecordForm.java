package com.hackathon.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LearningRecordForm {

    @NotNull(message = "学習時間を入力してください")
    @Min(value = 1, message = "1分以上で入力してください")
    private Integer minutes;

    private String memo;
}
