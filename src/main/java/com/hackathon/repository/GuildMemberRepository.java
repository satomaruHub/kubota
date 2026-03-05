package com.hackathon.repository;

import com.hackathon.domain.GuildMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * ギルドメンバーエンティティのリポジトリ。
 */
public interface GuildMemberRepository extends JpaRepository<GuildMember, Long> {

    /**
     * ユーザーIDに紐づくギルドメンバー一覧を取得する。
     *
     * @param userId ユーザーID
     * @return 該当メンバー一覧
     */
    List<GuildMember> findByUserId(Long userId);

    /**
     * ギルドIDに紐づくギルドメンバー一覧を取得する。
     *
     * @param guildId ギルドID
     * @return 該当メンバー一覧
     */
    List<GuildMember> findByGuildId(Long guildId);

    /**
     * ギルドIDとユーザーIDでギルドメンバーを検索する。
     *
     * @param guildId ギルドID
     * @param userId ユーザーID
     * @return 該当メンバー（存在しない場合は空）
     */
    Optional<GuildMember> findByGuildIdAndUserId(Long guildId, Long userId);

    /**
     * 指定したギルドに指定したユーザーが参加しているかどうかを返す。
     *
     * @param guildId ギルドID
     * @param userId ユーザーID
     * @return 参加している場合 true
     */
    boolean existsByGuildIdAndUserId(Long guildId, Long userId);

    /**
     * 指定ギルドに紐づくメンバーをすべて削除する。
     *
     * @param guildId ギルドID
     */
    @Modifying
    @Query("DELETE FROM GuildMember m WHERE m.guild.id = :guildId")
    void deleteByGuildId(@Param("guildId") Long guildId);
}
