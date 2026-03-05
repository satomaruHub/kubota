package com.hackathon.repository;

import com.hackathon.domain.GuildPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * ギルド掲示板投稿のリポジトリ。
 */
public interface GuildPostRepository extends JpaRepository<GuildPost, Long> {

    /**
     * ギルドIDで投稿を取得し、新しい順に返す。
     *
     * @param guildId ギルドID
     * @param pageable ページ情報
     * @return 投稿リスト
     */
    List<GuildPost> findByGuildIdOrderByCreatedAtDesc(Long guildId, org.springframework.data.domain.Pageable pageable);

    /**
     * 指定ギルドに紐づく投稿をすべて削除する。
     *
     * @param guildId ギルドID
     */
    @Modifying
    @Query("DELETE FROM GuildPost p WHERE p.guild.id = :guildId")
    void deleteByGuildId(@Param("guildId") Long guildId);
}
