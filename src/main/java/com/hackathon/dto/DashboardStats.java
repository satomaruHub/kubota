package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ダッシュボード用：レベル・今月スタッツ・ギルド速報。
 */
@Getter
@AllArgsConstructor
public class DashboardStats {

    private final int level;
    private final int expInCurrentLevel;
    private final int expToNextLevel;
    private final long thisMonthExp;
    private final long lastMonthExp;
    private final int daysLeftInMonth;
    /** 所属ギルドの世界ランキング順位（0＝未所属） */
    private final int guildWorldRank;
}
