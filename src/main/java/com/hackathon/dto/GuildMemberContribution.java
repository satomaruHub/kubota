package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ギルドハブ用：メンバー1件（今月EXP・ステータス）。
 */
@Getter
@AllArgsConstructor
public class GuildMemberContribution {

    private final String loginId;
    private final long monthlyExp;
    /** 例: "本日完了" / "学習中" */
    private final String status;
}
