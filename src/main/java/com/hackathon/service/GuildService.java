package com.hackathon.service;

import com.hackathon.domain.Guild;
import com.hackathon.domain.GuildMember;
import com.hackathon.domain.User;
import com.hackathon.dto.GuildForm;
import com.hackathon.dto.GuildRankingRow;
import com.hackathon.dto.GuildSearchResult;
import com.hackathon.repository.GuildMemberRepository;
import com.hackathon.repository.GuildRepository;
import com.hackathon.repository.LearningRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GuildService {

    private final GuildRepository guildRepository;
    private final GuildMemberRepository guildMemberRepository;
    private final LearningRecordRepository learningRecordRepository;

    public List<GuildRankingRow> getGuildRanking() {
        List<Guild> guilds = guildRepository.findAll();
        List<GuildRankingRow> rows = new ArrayList<>();
        for (Guild g : guilds) {
            long total = guildMemberRepository.findByGuildId(g.getId()).stream()
                    .mapToLong(m -> learningRecordRepository.sumMinutesByUserId(m.getUser().getId()))
                    .sum();
            rows.add(new GuildRankingRow(g.getId(), g.getName(), total, 0));
        }
        rows.sort(Comparator.comparingLong(GuildRankingRow::getTotalMinutes).reversed());
        List<GuildRankingRow> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            GuildRankingRow r = rows.get(i);
            result.add(new GuildRankingRow(r.getGuildId(), r.getGuildName(), r.getTotalMinutes(), i + 1));
        }
        return result;
    }

    public boolean existsByName(String name) {
        return guildRepository.existsByName(name);
    }

    public List<GuildSearchResult> searchGuilds(String query, Long currentUserId) {
        if (query == null || query.isBlank()) {
            return guildRepository.findAll().stream()
                    .map(g -> toSearchResult(g, currentUserId))
                    .collect(Collectors.toList());
        }
        return guildRepository.findByNameContainingIgnoreCaseOrderByName(query).stream()
                .map(g -> toSearchResult(g, currentUserId))
                .collect(Collectors.toList());
    }

    private GuildSearchResult toSearchResult(Guild g, Long currentUserId) {
        boolean joined = currentUserId != null && guildMemberRepository.existsByGuildIdAndUserId(g.getId(), currentUserId);
        return new GuildSearchResult(g.getId(), g.getName(), g.getDescription(), g.getOwner().getLoginId(), joined);
    }

    @Transactional
    public Guild createGuild(User owner, GuildForm form) {
        Guild guild = new Guild(form.getName().trim(), form.getDescription() != null ? form.getDescription().trim() : null, owner);
        guild = guildRepository.save(guild);
        guildMemberRepository.save(new GuildMember(guild, owner));
        return guild;
    }

    @Transactional
    public void joinGuild(Long guildId, User user) {
        Guild guild = guildRepository.findById(guildId).orElseThrow();
        if (guildMemberRepository.existsByGuildIdAndUserId(guildId, user.getId())) {
            return;
        }
        guildMemberRepository.save(new GuildMember(guild, user));
    }
}
