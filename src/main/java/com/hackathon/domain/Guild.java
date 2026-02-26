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
 * ギルド（学習グループ）エンティティ。名前・説明・オーナーを保持する。
 */
@Entity
@Table(name = "guilds")
@Getter
@Setter
@NoArgsConstructor
public class Guild {

    /** 主キー */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ギルド名（一意） */
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    /** 説明文 */
    @Column(name = "description", length = 500)
    private String description;

    /** ギルドのオーナー（作成者） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    /** 作成日時 */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    /**
     * 名前・説明・オーナーを指定してギルドを生成する。
     *
     * @param name ギルド名
     * @param description 説明文（null可）
     * @param owner オーナー
     */
    public Guild(String name, String description, User owner) {
        this.name = name;
        this.description = description;
        this.owner = owner;
    }
}
