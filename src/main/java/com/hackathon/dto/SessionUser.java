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

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String loginId;
}
