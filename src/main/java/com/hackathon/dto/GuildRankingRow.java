package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ギルドランキングの1行を表すDTO。
 */
@Getter
@AllArgsConstructor
public class GuildRankingRow {

    /** ギルドID */
    private final Long guildId;

    /** ギルド名 */
    private final String guildName;

    /** ギルドメンバー合計学習時間（分） */
    private final long totalMinutes;

    /** 順位（1始まり） */
    private final int rank;
}
