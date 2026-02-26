package com.hackathon.repository;

import com.hackathon.domain.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * ユーザーエンティティのリポジトリ。
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * ログインIDでユーザーを検索する。
     *
     * @param loginId ログインID
     * @return 該当ユーザー（存在しない場合は空）
     */
    Optional<User> findByLoginId(String loginId);

    /**
     * 指定したログインIDのユーザーが存在するかどうかを返す。
     *
     * @param loginId ログインID
     * @return 存在する場合 true
     */
    boolean existsByLoginId(String loginId);
}
