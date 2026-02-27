package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ダッシュボード用：レベル・今月スタッツ・ギルド速報。
 */
@Getter
@AllArgsConstructor
public class DashboardStats {

    /** 現在のレベル */
    private final int level;
    /** 現在レベル内のEXP（次のレベルまでに必要な残りではない） */
    private final int expInCurrentLevel;
    /** 次のレベルまでに必要なEXP */
    private final int expToNextLevel;
    /** 今月の獲得EXP（分） */
    private final long thisMonthExp;
    /** 先月の獲得EXP（分） */
    private final long lastMonthExp;
    /** 今月の残り日数 */
    private final int daysLeftInMonth;
    /** 所属ギルドの世界ランキング順位（0＝未所属） */
    private final int guildWorldRank;
}
