package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 学習記録グラフの月タブ用。表示ラベル（例: 3月）とリクエスト用の年月値（例: 2025-03）。
 */
@Getter
@AllArgsConstructor
public class ChartMonthTab {

    /** タブに表示するラベル（例: "3月"） */
    private final String label;

    /** その月を指定する値（YearMonth の文字列 "yyyy-MM"） */
    private final String value;
}
