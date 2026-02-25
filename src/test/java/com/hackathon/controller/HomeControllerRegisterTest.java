package com.hackathon.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hackathon.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class HomeControllerRegisterTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Test
    void register_savesUserToDatabase() throws Exception {
        String loginId = "testuser";
        String password = "testpass";

        mockMvc.perform(post("/register")
                        .param("loginId", loginId)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/index?registered=true"));

        var user = userRepository.findByLoginId(loginId);
        assertThat(user).isPresent();
        assertThat(user.get().getLoginId()).isEqualTo(loginId);
        assertThat(user.get().getPasswordHash()).isNotBlank();
        assertThat(user.get().getPasswordHash()).startsWith("$2a$");
    }
}
