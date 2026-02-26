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

/**
 * ギルドに関する業務処理を提供するサービス。
 */
@Service
@RequiredArgsConstructor
public class GuildService {

    /** ギルドリポジトリ */
    private final GuildRepository guildRepository;

    /** ギルドメンバーリポジトリ */
    private final GuildMemberRepository guildMemberRepository;

    /** 学習記録リポジトリ */
    private final LearningRecordRepository learningRecordRepository;

    /**
     * ギルドランキング（メンバー合計学習時間の降順）を取得する。
     *
     * @return ランキング行のリスト
     */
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

    /**
     * 指定したギルド名が既に使用されているかどうかを返す。
     *
     * @param name ギルド名
     * @return 使用済みの場合 true
     */
    public boolean existsByName(String name) {
        return guildRepository.existsByName(name);
    }

    /**
     * ギルドを検索する。クエリが null または空白の場合は全件返す。
     *
     * @param query 検索文字列（null または空白の場合は全件）
     * @param currentUserId 現在ログイン中のユーザーID（参加済み判定に使用、null可）
     * @return 検索結果のリスト
     */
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

    /**
     * ギルドエンティティを検索結果DTOに変換する。
     *
     * @param g ギルド
     * @param currentUserId 現在のユーザーID（参加済み判定用、null可）
     * @return 検索結果DTO
     */
    private GuildSearchResult toSearchResult(Guild g, Long currentUserId) {
        boolean joined = currentUserId != null && guildMemberRepository.existsByGuildIdAndUserId(g.getId(), currentUserId);
        return new GuildSearchResult(g.getId(), g.getName(), g.getDescription(), g.getOwner().getLoginId(), joined);
    }

    /**
     * オーナーがギルドを作成し、オーナー自身をメンバーとして登録する。
     *
     * @param owner オーナー（ユーザー）
     * @param form ギルド作成フォーム
     * @return 作成されたギルド
     */
    @Transactional
    public Guild createGuild(User owner, GuildForm form) {
        Guild guild = new Guild(form.getName().trim(), form.getDescription() != null ? form.getDescription().trim() : null, owner);
        guild = guildRepository.save(guild);
        guildMemberRepository.save(new GuildMember(guild, owner));
        return guild;
    }

    /**
     * ユーザーを指定ギルドに参加させる。既に参加済みの場合は何もしない。
     *
     * @param guildId ギルドID
     * @param user 参加するユーザー
     */
    @Transactional
    public void joinGuild(Long guildId, User user) {
        Guild guild = guildRepository.findById(guildId).orElseThrow();
        if (guildMemberRepository.existsByGuildIdAndUserId(guildId, user.getId())) {
            return;
        }
        guildMemberRepository.save(new GuildMember(guild, user));
    }
}
