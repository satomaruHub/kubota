package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * {@link RegisterForm} の単体テスト。
 */
class RegisterFormTest {

    /**
     * setLoginId が前後の空白をトリムすること。
     */
    @Test
    void setLoginId_trimsWhitespace() {
        RegisterForm form = new RegisterForm();
        form.setLoginId("  user1  ");
        assertThat(form.getLoginId()).isEqualTo("user1");
    }

    /**
     * setLoginId に null を渡した場合、getLoginId が null を返すこと。
     */
    @Test
    void setLoginId_handlesNull() {
        RegisterForm form = new RegisterForm();
        form.setLoginId(null);
        assertThat(form.getLoginId()).isNull();
    }

    /**
     * password の getter / setter が正しく動作すること。
     */
    @Test
    void password_getterAndSetter() {
        RegisterForm form = new RegisterForm();
        form.setPassword("secret123");
        assertThat(form.getPassword()).isEqualTo("secret123");
        form.setPassword(null);
        assertThat(form.getPassword()).isNull();
    }
}
