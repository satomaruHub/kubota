package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 現在所属ギルドのハブ表示用。未所属の場合は null で渡す想定。
 */
@Getter
@AllArgsConstructor
public class MyGuildDto {

    private final Long guildId;
    private final String guildName;
    private final String guildMasterLoginId;
    private final List<GuildMemberContribution> members;
    private final List<GuildPostDto> posts;
}
