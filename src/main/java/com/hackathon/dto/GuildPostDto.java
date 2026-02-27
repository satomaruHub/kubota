package com.hackathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

/**
 * ギルド掲示板の1件表示用DTO。
 */
@Getter
@AllArgsConstructor
public class GuildPostDto {

    /** 投稿者のログインID */
    private final String userLoginId;
    /** 投稿本文 */
    private final String message;
    /** 投稿日時 */
    private final Instant createdAt;
}
