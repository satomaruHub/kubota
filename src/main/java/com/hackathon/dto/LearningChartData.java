package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 学習記録グラフ用のデータ。日付ラベルと日別の学習分数。
 */
@Getter
@AllArgsConstructor
public class LearningChartData {

    /** 各日のラベル（例: "3/1", "3/2"） */
    private final List<String> labels;

    /** 各日の学習時間（分） */
    private final List<Long> data;
}
