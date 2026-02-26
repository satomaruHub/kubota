package com.hackathon.repository;

import com.hackathon.domain.GuildMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GuildMemberRepository extends JpaRepository<GuildMember, Long> {

    List<GuildMember> findByUserId(Long userId);

    List<GuildMember> findByGuildId(Long guildId);

    Optional<GuildMember> findByGuildIdAndUserId(Long guildId, Long userId);

    boolean existsByGuildIdAndUserId(Long guildId, Long userId);
}
