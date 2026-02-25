package com.hackathon.handler;

import com.hackathon.dto.SessionUser;
import com.hackathon.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    public static final String SESSION_ATTRIBUTE_USER = "sessionUser";

    private final UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        String loginId = authentication.getName();
        userRepository.findByLoginId(loginId).ifPresent(user -> {
            HttpSession session = request.getSession(true);
            session.setAttribute(SESSION_ATTRIBUTE_USER, new SessionUser(user.getId(), user.getLoginId()));
        });
        response.sendRedirect(request.getContextPath() + "/home");
    }
}
