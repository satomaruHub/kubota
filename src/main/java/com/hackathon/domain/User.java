package com.hackathon.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ユーザーエンティティ。ログインIDとパスワードハッシュを保持する。
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    /** 主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ログインID（一意） */
    @Column(name = "login_id", nullable = false, unique = true, length = 100)
    private String loginId;

    /** パスワードのハッシュ値 */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /** アイコン画像のファイル名（例: 123.png）。未設定時は null */
    @Column(name = "icon_file_name", length = 255)
    private String iconFileName;

    /**
     * ログインIDとパスワードハッシュを指定してユーザーを生成する。
     *
     * @param loginId ログインID
     * @param passwordHash パスワードのハッシュ値
     */
    public User(String loginId, String passwordHash) {
        this.loginId = loginId;
        this.passwordHash = passwordHash;
    }
}
