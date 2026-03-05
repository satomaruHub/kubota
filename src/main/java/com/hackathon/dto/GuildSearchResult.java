package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ギルド検索結果の表示用DTO。
 */
@Getter
@AllArgsConstructor
public class GuildSearchResult {

    /** ギルドID */
    private final Long id;

    /** ギルド名 */
    private final String name;

    /** 説明文 */
    private final String description;

    /** オーナーのログインID */
    private final String ownerLoginId;

    /** 現在のユーザーが参加済みかどうか */
    private final boolean joined;

    /** 定員に達しており参加できないかどうか */
    private final boolean full;
}
