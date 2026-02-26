package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GuildRankingRow {

    private final Long guildId;
    private final String guildName;
    private final long totalMinutes;
    private final int rank;
}
