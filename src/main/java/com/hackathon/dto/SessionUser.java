package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;

/**
 * セッションに保存するログインユーザー情報（Entity をそのまま置かないため）
 */
@Getter
@AllArgsConstructor
public class SessionUser implements Serializable {

    /** シリアルバージョンUID */
    private static final long serialVersionUID = 1L;

    /** ユーザーID */
    private final Long id;

    /** ログインID */
    private final String loginId;

    /** アイコン画像のファイル名（未設定時は null） */
    private final String iconFileName;
}
