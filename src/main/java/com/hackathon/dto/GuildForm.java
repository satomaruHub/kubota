package com.hackathon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * ギルド作成フォームの入力値（Bean Validation 用）。
 */
@Data
public class GuildForm {

    /** ギルド名 */
    @NotBlank(message = "ギルド名を入力してください")
    @Size(max = 100)
    private String name;

    /** 説明文 */
    @Size(max = 500)
    private String description;
}
