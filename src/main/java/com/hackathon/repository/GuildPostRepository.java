package com.hackathon.repository;

import com.hackathon.domain.GuildPost;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
