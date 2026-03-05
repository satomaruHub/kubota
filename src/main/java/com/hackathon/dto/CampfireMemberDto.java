package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 焚火周りに表示するメンバー用（本日学習完了したユーザー）。ログインIDとアイコンのみ。
 */
@Getter
@AllArgsConstructor
public class CampfireMemberDto {

    /** ログインID */
    private final String loginId;

    /** アイコン画像のファイル名（未設定時は null） */
    private final String iconFileName;
}
