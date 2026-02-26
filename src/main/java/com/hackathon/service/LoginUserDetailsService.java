package com.hackathon.service;

import com.hackathon.domain.User;
import com.hackathon.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security のユーザー認証用。ログインIDから UserDetails を取得する。
 */
@Service
@RequiredArgsConstructor
public class LoginUserDetailsService implements UserDetailsService {

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /**
     * ユーザー名（ログインID）でユーザーを検索し、UserDetails を返す。
     *
     * @param username ログインID
     * @return 該当する UserDetails
     * @throws UsernameNotFoundException ユーザーが存在しない場合
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByLoginId(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getLoginId())
                .password(user.getPasswordHash())
                .roles("USER")
                .build();
    }
}
