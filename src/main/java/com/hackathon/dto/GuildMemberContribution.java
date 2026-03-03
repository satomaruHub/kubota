package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ギルドハブ用：メンバー1件（レベル・今月EXP・ステータス・アイコン）。
 */
@Getter
@AllArgsConstructor
public class GuildMemberContribution {

    /** メンバーのログインID */
    private final String loginId;
    /** 累計EXPから算出したレベル */
    private final int level;
    /** 今月の獲得EXP（分） */
    private final long monthlyExp;
    /** 例: "本日完了" / "学習中" */
    private final String status;
    /** アイコン画像のファイル名（未設定時は null） */
    private final String iconFileName;
}
