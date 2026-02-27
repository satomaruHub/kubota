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

    private final String userLoginId;
    private final String message;
    private final Instant createdAt;
}
