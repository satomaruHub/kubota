package com.hackathon.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * ギルド掲示板の投稿エンティティ。
 */
@Entity
@Table(name = "guild_posts")
@Getter
@Setter
@NoArgsConstructor
public class GuildPost {

    /** 主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 投稿先ギルド */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guild_id", nullable = false)
    private Guild guild;

    /** 投稿者 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** 投稿本文（最大500文字） */
    @Column(name = "message", nullable = false, length = 500)
    private String message;

    /** 投稿日時 */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    /**
     * ギルド・投稿者・本文を指定して掲示板投稿を生成する。
     *
     * @param guild 投稿先ギルド
     * @param user 投稿者
     * @param message 投稿本文
     */
    public GuildPost(Guild guild, User user, String message) {
        this.guild = guild;
        this.user = user;
        this.message = message;
    }
}
