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

    /** ギルドID */
    private final Long guildId;
    /** ギルド名 */
    private final String guildName;
    /** ギルドマスター（オーナー）のログインID */
    private final String guildMasterLoginId;
    /** メンバー一覧（今月貢献度順） */
    private final List<GuildMemberContribution> members;
    /** 掲示板投稿一覧（新しい順） */
    private final List<GuildPostDto> posts;
}
