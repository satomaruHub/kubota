package com.hackathon.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.hackathon.domain.User;
import com.hackathon.dto.SessionUser;
import com.hackathon.handler.LoginSuccessHandler;
import com.hackathon.repository.UserRepository;
import com.hackathon.service.GuildService;
import com.hackathon.service.LearningService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.MessageSource;

@WebMvcTest(HomeController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
class HomeControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    UserRepository userRepository;
    @MockBean
    PasswordEncoder passwordEncoder;
    @MockBean
    MessageSource messageSource;
    @MockBean
    LearningService learningService;
    @MockBean
    GuildService guildService;

    private static final SessionUser SESSION_USER = new SessionUser(1L, "testuser");

    @Nested
    class Root {
        @Test
        void root_redirectsToIndex() throws Exception {
            mockMvc.perform(get("/"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/index"));
        }
    }

    @Nested
    class Index {
        @Test
        void index_returnsIndexView() throws Exception {
            mockMvc.perform(get("/index"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("index"));
        }
    }

    @Nested
    class Home {
        @Test
        void home_withoutSession_redirectsToIndex() throws Exception {
            mockMvc.perform(get("/home"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/index"));
        }

        @Test
        void home_withSession_returnsHomeView() throws Exception {
            when(learningService.getTotalMinutesByUserId(1L)).thenReturn(100L);
            when(learningService.getLevelInfo(100L)).thenReturn(new int[]{2, 0, 100});
            when(learningService.getThisMonthExpByUserId(1L)).thenReturn(50L);
            when(learningService.getLastMonthExpByUserId(1L)).thenReturn(30L);
            when(learningService.getRecentRecords(1L, 10)).thenReturn(List.of());
            when(guildService.searchGuilds(null, 1L)).thenReturn(List.of());
            when(guildService.getGuildRanking()).thenReturn(List.of());
            when(guildService.getGuildRankingMonthly()).thenReturn(List.of());
            when(guildService.getMyGuildWorldRank(1L)).thenReturn(0);
            when(guildService.getMyGuild(1L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/home")
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER))
                    .andExpect(status().isOk())
                    .andExpect(view().name("home"))
                    .andExpect(model().attributeExists("sessionUser"))
                    .andExpect(model().attributeExists("dashboardStats"))
                    .andExpect(model().attribute("totalLearningMinutes", 100L))
                    .andExpect(model().attribute("activeTab", "learning"));
        }

        @Test
        void home_withTabParam_setsActiveTab() throws Exception {
            when(learningService.getTotalMinutesByUserId(1L)).thenReturn(0L);
            when(learningService.getLevelInfo(0L)).thenReturn(new int[]{1, 0, 100});
            when(learningService.getThisMonthExpByUserId(1L)).thenReturn(0L);
            when(learningService.getLastMonthExpByUserId(1L)).thenReturn(0L);
            when(learningService.getRecentRecords(1L, 10)).thenReturn(List.of());
            when(guildService.searchGuilds(null, 1L)).thenReturn(List.of());
            when(guildService.getGuildRanking()).thenReturn(List.of());
            when(guildService.getGuildRankingMonthly()).thenReturn(List.of());
            when(guildService.getMyGuildWorldRank(1L)).thenReturn(0);
            when(guildService.getMyGuild(1L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/home").param("tab", "guild")
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("activeTab", "guild"));
        }

        @Test
        void home_withRankingTypeMonthly_usesMonthlyRanking() throws Exception {
            when(learningService.getTotalMinutesByUserId(1L)).thenReturn(0L);
            when(learningService.getLevelInfo(0L)).thenReturn(new int[]{1, 0, 100});
            when(learningService.getThisMonthExpByUserId(1L)).thenReturn(0L);
            when(learningService.getLastMonthExpByUserId(1L)).thenReturn(0L);
            when(learningService.getRecentRecords(1L, 10)).thenReturn(List.of());
            when(guildService.searchGuilds(null, 1L)).thenReturn(List.of());
            when(guildService.getGuildRankingMonthly()).thenReturn(List.of());
            when(guildService.getMyGuildWorldRank(1L)).thenReturn(0);
            when(guildService.getMyGuild(1L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/home").param("tab", "ranking").param("rankingType", "monthly")
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("rankingType", "monthly"));
            verify(guildService).getGuildRankingMonthly();
        }

        @Test
        void home_withRankingTypeAlltime_usesAlltimeRanking() throws Exception {
            when(learningService.getTotalMinutesByUserId(1L)).thenReturn(0L);
            when(learningService.getLevelInfo(0L)).thenReturn(new int[]{1, 0, 100});
            when(learningService.getThisMonthExpByUserId(1L)).thenReturn(0L);
            when(learningService.getLastMonthExpByUserId(1L)).thenReturn(0L);
            when(learningService.getRecentRecords(1L, 10)).thenReturn(List.of());
            when(guildService.searchGuilds(null, 1L)).thenReturn(List.of());
            when(guildService.getGuildRanking()).thenReturn(List.of());
            when(guildService.getMyGuildWorldRank(1L)).thenReturn(0);
            when(guildService.getMyGuild(1L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/home").param("tab", "ranking").param("rankingType", "alltime")
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("rankingType", "alltime"));
            verify(guildService).getGuildRanking();
        }
    }

    @Nested
    class RecordLearning {
        @Test
        void recordLearning_withoutSession_redirectsToIndex() throws Exception {
            mockMvc.perform(post("/home/learning").with(csrf())
                            .param("minutes", "30").param("memo", "test"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/index"));
        }

        @Test
        void recordLearning_withValidationError_redirectsToHomeWithTab() throws Exception {
            when(userRepository.findById(1L)).thenReturn(Optional.of(new User("u", "hash")));

            mockMvc.perform(post("/home/learning").with(csrf())
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER)
                            .param("minutes", "0").param("memo", ""))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/home?tab=learning"));
            verify(learningService, never()).record(any(), any());
        }

        @Test
        void recordLearning_valid_callsServiceAndRedirects() throws Exception {
            User user = new User("u", "hash");
            user.setId(1L);
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(learningService.getTotalMinutesByUserId(1L)).thenReturn(100L, 160L);
            when(learningService.getLevelInfo(100L)).thenReturn(new int[]{2, 0, 100});
            when(learningService.getLevelInfo(160L)).thenReturn(new int[]{3, 60, 40});

            mockMvc.perform(post("/home/learning").with(csrf())
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER)
                            .param("minutes", "60").param("memo", "English"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/home?tab=learning"));
            verify(learningService).record(eq(user), any());
        }
    }

    @Nested
    class CreateGuild {
        @Test
        void createGuild_withoutSession_redirectsToIndex() throws Exception {
            mockMvc.perform(post("/home/guild/create").with(csrf())
                            .param("name", "My Guild").param("description", "desc"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/index"));
        }

        @Test
        void createGuild_withValidationError_redirectsToHome() throws Exception {
            mockMvc.perform(post("/home/guild/create").with(csrf())
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER)
                            .param("name", "").param("description", ""))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/home?tab=guild"));
            verify(guildService, never()).createGuild(any(), any());
        }

        @Test
        void createGuild_duplicateName_redirectsWithError() throws Exception {
            when(guildService.existsByName("Existing")).thenReturn(true);

            mockMvc.perform(post("/home/guild/create").with(csrf())
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER)
                            .param("name", "Existing").param("description", ""))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/home?tab=guild"));
            verify(guildService, never()).createGuild(any(), any());
        }

        @Test
        void createGuild_valid_callsServiceAndRedirects() throws Exception {
            User user = new User("owner", "hash");
            user.setId(1L);
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(guildService.existsByName("NewGuild")).thenReturn(false);

            mockMvc.perform(post("/home/guild/create").with(csrf())
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER)
                            .param("name", "NewGuild").param("description", "Desc"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/home?tab=guild"));
            verify(guildService).createGuild(eq(user), any());
        }
    }

    @Nested
    class JoinGuild {
        @Test
        void joinGuild_withoutSession_redirectsToIndex() throws Exception {
            mockMvc.perform(post("/home/guild/join/1").with(csrf()))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/index"));
        }

        @Test
        void joinGuild_valid_callsServiceAndRedirects() throws Exception {
            User user = new User("u", "hash");
            user.setId(1L);
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            mockMvc.perform(post("/home/guild/join/2").with(csrf())
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/home?tab=guild"));
            verify(guildService).joinGuild(2L, user);
        }
    }

    @Nested
    class PostToGuild {
        @Test
        void postToGuild_withoutSession_redirectsToIndex() throws Exception {
            mockMvc.perform(post("/home/guild/1/post").with(csrf())
                            .param("message", "hello"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/index"));
        }

        @Test
        void postToGuild_valid_callsServiceAndRedirects() throws Exception {
            User user = new User("u", "hash");
            user.setId(1L);
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            mockMvc.perform(post("/home/guild/5/post").with(csrf())
                            .sessionAttr(LoginSuccessHandler.SESSION_ATTRIBUTE_USER, SESSION_USER)
                            .param("message", "今日も積み上げ完了！"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/home?tab=guild"));
            verify(guildService).postToGuild(eq(5L), eq(user), any());
        }
    }

    @Nested
    class RegisterForm {
        @Test
        void registerForm_returnsRegisterViewWithForm() throws Exception {
            mockMvc.perform(get("/register"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("register"))
                    .andExpect(model().attributeExists("registerForm"));
        }

        @Test
        void registerForm_withErrorParam_addsErrorToModel() throws Exception {
            when(messageSource.getMessage(eq("error.duplicate"), eq(null), eq("エラー"), any()))
                    .thenReturn("Duplicate message");

            mockMvc.perform(get("/register").param("error", "duplicate"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("error", "Duplicate message"));
        }
    }

    @Nested
    class Register {
        @Test
        void register_withValidationError_returnsRegisterView() throws Exception {
            mockMvc.perform(post("/register").with(csrf())
                            .param("loginId", "").param("password", ""))
                    .andExpect(status().isOk())
                    .andExpect(view().name("register"));
            verify(userRepository, never()).save(any());
        }

        @Test
        void register_duplicateLoginId_redirectsWithError() throws Exception {
            when(userRepository.existsByLoginId("existing")).thenReturn(true);

            mockMvc.perform(post("/register").with(csrf())
                            .param("loginId", "existing").param("password", "pass123"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/register?error=duplicate"));
            verify(userRepository, never()).save(any());
        }

        @Test
        void register_valid_savesAndRedirectsToIndex() throws Exception {
            when(userRepository.existsByLoginId("newuser")).thenReturn(false);
            when(passwordEncoder.encode("pass123")).thenReturn("hashed");

            mockMvc.perform(post("/register").with(csrf())
                            .param("loginId", "newuser").param("password", "pass123"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/index?registered=true"));
            verify(userRepository).save(any(User.class));
        }

        @Test
        void register_whenSaveThrows_redirectsWithServerError() throws Exception {
            when(userRepository.existsByLoginId("newuser")).thenReturn(false);
            when(passwordEncoder.encode("pass123")).thenReturn("hashed");
            when(userRepository.save(any(User.class))).thenThrow(new RuntimeException("DB error"));

            mockMvc.perform(post("/register").with(csrf())
                            .param("loginId", "newuser").param("password", "pass123"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/register?error=server"));
        }
    }
}
