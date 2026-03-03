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

/**
 * ログイン成功時にセッションへユーザー情報を格納し、/home へリダイレクトする。
 */
@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    /** セッションに格納するユーザー情報の属性名 */
    public static final String SESSION_ATTRIBUTE_USER = "sessionUser";

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /**
     * 認証成功時にセッションに SessionUser を設定し、/home へリダイレクトする。
     *
     * @param request リクエスト
     * @param response レスポンス
     * @param authentication 認証情報
     * @throws IOException リダイレクト時の入出力例外
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        String loginId = authentication.getName();
        userRepository.findByLoginId(loginId).ifPresent(user -> {
            HttpSession session = request.getSession(true);
            session.setAttribute(SESSION_ATTRIBUTE_USER, new SessionUser(user.getId(), user.getLoginId(), user.getIconFileName()));
        });
        response.sendRedirect(request.getContextPath() + "/home");
    }
}
