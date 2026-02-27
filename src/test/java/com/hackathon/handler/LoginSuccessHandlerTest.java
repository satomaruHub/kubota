package com.hackathon.handler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hackathon.domain.User;
import com.hackathon.dto.SessionUser;
import com.hackathon.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class LoginSuccessHandlerTest {

    @Mock
    UserRepository userRepository;
    @Mock
    HttpServletRequest request;
    @Mock
    HttpServletResponse response;
    @Mock
    HttpSession session;
    @Mock
    Authentication authentication;

    @InjectMocks
    LoginSuccessHandler loginSuccessHandler;

    @Test
    void onAuthenticationSuccess_setsSessionUserAndRedirectsToHome() throws Exception {
        when(authentication.getName()).thenReturn("testuser");
        User user = new User("testuser", "hash");
        user.setId(1L);
        when(userRepository.findByLoginId("testuser")).thenReturn(Optional.of(user));
        when(request.getSession(true)).thenReturn(session);
        when(request.getContextPath()).thenReturn("");

        loginSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        verify(session).setAttribute(eq(LoginSuccessHandler.SESSION_ATTRIBUTE_USER),
                argThat((SessionUser su) -> su.getId().equals(1L) && "testuser".equals(su.getLoginId())));
        verify(response).sendRedirect("/home");
    }

    @Test
    void onAuthenticationSuccess_whenUserNotFound_redirectsWithoutSettingSession() throws Exception {
        when(authentication.getName()).thenReturn("unknown");
        when(userRepository.findByLoginId("unknown")).thenReturn(Optional.empty());
        when(request.getSession(true)).thenReturn(session);
        when(request.getContextPath()).thenReturn("");

        loginSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        verify(session, never()).setAttribute(eq(LoginSuccessHandler.SESSION_ATTRIBUTE_USER), any());
        verify(response).sendRedirect("/home");
    }
}
