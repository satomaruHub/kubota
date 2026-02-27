package com.hackathon.service;

import com.hackathon.domain.User;
import com.hackathon.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * {@link LoginUserDetailsService} の単体テスト。
 */
@ExtendWith(MockitoExtension.class)
class LoginUserDetailsServiceTest {

    /** ユーザーリポジトリのモック */
    @Mock
    UserRepository userRepository;

    /** テスト対象のログインユーザー詳細サービス */
    @InjectMocks
    LoginUserDetailsService loginUserDetailsService;

    /**
     * ユーザーが存在する場合、loadUserByUsername が UserDetails を返すこと。
     */
    @Test
    void loadUserByUsername_whenUserExists_returnsUserDetails() {
        User user = new User("testuser", "$2a$10$hash");
        user.setId(1L);
        when(userRepository.findByLoginId("testuser")).thenReturn(Optional.of(user));
        UserDetails result = loginUserDetailsService.loadUserByUsername("testuser");
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getPassword()).isEqualTo("$2a$10$hash");
        assertThat(result.getAuthorities()).hasSize(1);
        assertThat(result.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_USER");
    }

    /**
     * ユーザーが存在しない場合、loadUserByUsername が UsernameNotFoundException をスローすること。
     */
    @Test
    void loadUserByUsername_whenUserNotFound_throwsUsernameNotFoundException() {
        when(userRepository.findByLoginId("nonexistent")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> loginUserDetailsService.loadUserByUsername("nonexistent"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("nonexistent");
    }
}
