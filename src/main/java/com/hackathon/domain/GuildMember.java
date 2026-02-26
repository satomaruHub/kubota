package com.hackathon.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * ギルドメンバーエンティティ。ギルドとユーザーの紐付けを表す。
 */
@Entity
@Table(name = "guild_members", uniqueConstraints = @UniqueConstraint(columnNames = {"guild_id", "user_id"}))
@Getter
@Setter
@NoArgsConstructor
public class GuildMember {

    /** 主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 所属ギルド */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guild_id", nullable = false)
    private Guild guild;

    /** メンバー（ユーザー） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** 参加日時 */
    @jakarta.persistence.Column(name = "joined_at", nullable = false)
    private Instant joinedAt = Instant.now();

    /**
     * ギルドとユーザーを指定してギルドメンバーを生成する。
     *
     * @param guild 所属ギルド
     * @param user メンバー（ユーザー）
     */
    public GuildMember(Guild guild, User user) {
        this.guild = guild;
        this.user = user;
    }
}
