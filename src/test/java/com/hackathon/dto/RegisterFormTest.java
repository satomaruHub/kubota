package com.hackathon.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RegisterFormTest {

    @Test
    void setLoginId_trimsWhitespace() {
        RegisterForm form = new RegisterForm();
        form.setLoginId("  user1  ");
        assertThat(form.getLoginId()).isEqualTo("user1");
    }

    @Test
    void setLoginId_handlesNull() {
        RegisterForm form = new RegisterForm();
        form.setLoginId(null);
        assertThat(form.getLoginId()).isNull();
    }
}
