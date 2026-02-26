package com.hackathon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 新規登録フォームの入力値（Bean Validation 用）
 */
@Getter
@Setter
public class RegisterForm {

    /** ログインID */
    @NotBlank(message = "{registerForm.loginId.NotBlank}")
    @Size(max = 100, message = "{registerForm.loginId.Size}")
    private String loginId;

    /** パスワード */
    @NotBlank(message = "{registerForm.password.NotBlank}")
    private String password;

    /**
     * ログインIDの前後空白を除去してセット（DB・重複チェックで一貫して利用）
     *
     * @param loginId ログインID
     */
    public void setLoginId(String loginId) {
        this.loginId = loginId == null ? null : loginId.trim();
    }
}
