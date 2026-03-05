package com.hackathon.service;

import com.hackathon.domain.Guild;
import com.hackathon.domain.GuildMember;
import com.hackathon.domain.GuildPost;
import com.hackathon.domain.User;
import com.hackathon.dto.GuildForm;
import com.hackathon.dto.GuildMemberContribution;
import com.hackathon.dto.GuildPostDto;
import com.hackathon.dto.GuildRankingRow;
import com.hackathon.dto.GuildSearchResult;
import com.hackathon.dto.MyGuildDto;
import com.hackathon.repository.GuildMemberRepository;
import com.hackathon.repository.GuildPostRepository;
import com.hackathon.repository.GuildRepository;
import com.hackathon.repository.LearningRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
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

    /** ギルド掲示板リポジトリ */
    private final GuildPostRepository guildPostRepository;

    /** 学習記録リポジトリ */
    private final LearningRecordRepository learningRecordRepository;

    /** 学習サービス（今月EXP・本日完了判定） */
    private final LearningService learningService;

    /** ギルドの最大メンバー数 */
    public static final int MAX_GUILD_MEMBERS = 5;

    /**
     * ギルドランキング（歴代・メンバー合計学習時間の降順）を取得する。
     *
     * @return ランキング行のリスト
     */
    public List<GuildRankingRow> getGuildRanking() {
        return buildRanking(g -> guildMemberRepository.findByGuildId(g.getId()).stream()
                .mapToLong(m -> learningRecordRepository.sumMinutesByUserId(m.getUser().getId()))
                .sum());
    }

    /**
     * 今月のギルドランキング（今月のメンバー合計EXPの降順）を取得する。
     *
     * @return ランキング行のリスト
     */
    public List<GuildRankingRow> getGuildRankingMonthly() {
        YearMonth now = YearMonth.now();
        ZonedDateTime start = now.atDay(1).atStartOfDay(ZoneId.systemDefault());
        ZonedDateTime end = now.plusMonths(1).atDay(1).atStartOfDay(ZoneId.systemDefault());
        return buildRanking(g -> guildMemberRepository.findByGuildId(g.getId()).stream()
                .mapToLong(m -> learningRecordRepository.sumMinutesByUserIdBetween(m.getUser().getId(), start.toInstant(), end.toInstant()))
                .sum());
    }

    /**
     * 各ギルドの合計値を算出する関数に基づき、ランキング行を構築して順位を付与する。
     *
     * @param totalSupplier ギルドごとの合計値（分）を返す関数
     * @return 順位付きのランキング行リスト
     */
    private List<GuildRankingRow> buildRanking(java.util.function.ToLongFunction<Guild> totalSupplier) {
        List<Guild> guilds = guildRepository.findAll();
        List<GuildRankingRow> rows = new ArrayList<>();
        for (Guild g : guilds) {
            long total = totalSupplier.applyAsLong(g);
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
     * 指定ユーザーが所属するギルドの世界ランキング順位（歴代）を返す。1始まり。未所属は0。
     *
     * @param userId ユーザーID
     * @return 順位（0＝未所属）
     */
    public int getMyGuildWorldRank(Long userId) {
        Optional<Long> guildId = guildMemberRepository.findByUserId(userId).stream()
                .map(m -> m.getGuild().getId())
                .findFirst();
        if (guildId.isEmpty()) {
            return 0;
        }
        List<GuildRankingRow> ranking = getGuildRanking();
        return ranking.stream()
                .filter(r -> r.getGuildId().equals(guildId.get()))
                .mapToInt(GuildRankingRow::getRank)
                .findFirst()
                .orElse(0);
    }

    /**
     * 指定ユーザーが所属するギルドのハブ情報（メンバー貢献度・掲示板）を返す。未所属は empty。
     *
     * @param userId ユーザーID
     * @return マイギルドDTO（未所属は empty）
     */
    public Optional<MyGuildDto> getMyGuild(Long userId) {
        List<GuildMember> memberships = guildMemberRepository.findByUserId(userId);
        if (memberships.isEmpty()) {
            return Optional.empty();
        }
        Guild guild = memberships.get(0).getGuild();
        List<GuildMemberContribution> members = getGuildMembersWithContribution(guild.getId());
        List<GuildPostDto> posts = getGuildPosts(guild.getId(), 30);
        String masterLoginId = guild.getOwner().getLoginId();
        return Optional.of(new MyGuildDto(guild.getId(), guild.getName(), masterLoginId, members, posts));
    }

    /**
     * ギルドメンバーを今月の貢献度（EXP）順に並べ、各メンバーのステータス（本日完了/学習中）を付与する。
     *
     * @param guildId ギルドID
     * @return メンバー貢献DTOのリスト
     */
    public List<GuildMemberContribution> getGuildMembersWithContribution(Long guildId) {
        List<GuildMember> members = guildMemberRepository.findByGuildId(guildId);
        List<GuildMemberContribution> result = new ArrayList<>();
        for (GuildMember m : members) {
            long uid = m.getUser().getId();
            long totalMinutes = learningService.getTotalMinutesByUserId(uid);
            int level = learningService.getLevelInfo(totalMinutes)[0];
            long monthlyExp = learningService.getThisMonthExpByUserId(uid);
            String status = learningService.hasRecordedToday(uid) ? "本日完了" : "学習中";
            result.add(new GuildMemberContribution(m.getUser().getLoginId(), level, monthlyExp, status, m.getUser().getIconFileName()));
        }
        result.sort(Comparator.comparingLong(GuildMemberContribution::getMonthlyExp).reversed());
        return result;
    }

    /**
     * ギルド掲示板の投稿を新しい順に取得する。
     *
     * @param guildId ギルドID
     * @param limit 件数
     * @return 投稿DTOのリスト
     */
    public List<GuildPostDto> getGuildPosts(Long guildId, int limit) {
        return guildPostRepository.findByGuildIdOrderByCreatedAtDesc(guildId, PageRequest.of(0, limit)).stream()
                .map(p -> new GuildPostDto(p.getUser().getLoginId(), p.getMessage(), p.getCreatedAt()))
                .collect(Collectors.toList());
    }

    /**
     * ギルド掲示板に投稿する。
     *
     * @param guildId ギルドID
     * @param user 投稿者
     * @param message 本文
     */
    @Transactional
    public void postToGuild(Long guildId, User user, String message) {
        Guild guild = guildRepository.findById(guildId).orElseThrow();
        if (!guildMemberRepository.existsByGuildIdAndUserId(guildId, user.getId())) {
            return;
        }
        String trimmed = message != null ? message.trim() : "";
        if (trimmed.isEmpty() || trimmed.length() > 500) {
            return;
        }
        guildPostRepository.save(new GuildPost(guild, user, trimmed));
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
     * ギルドエンティティを検索結果DTOに変換する。現在ユーザーの参加有無を付与する。
     *
     * @param g ギルド
     * @param currentUserId 現在のユーザーID（参加済み判定用、null可）
     * @return 検索結果DTO
     */
    private GuildSearchResult toSearchResult(Guild g, Long currentUserId) {
        boolean joined = currentUserId != null && guildMemberRepository.existsByGuildIdAndUserId(g.getId(), currentUserId);
        int memberCount = guildMemberRepository.findByGuildId(g.getId()).size();
        boolean full = memberCount >= MAX_GUILD_MEMBERS;
        return new GuildSearchResult(g.getId(), g.getName(), g.getDescription(), g.getOwner().getLoginId(), joined, full);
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
     * 定員（{@value #MAX_GUILD_MEMBERS}人）に達している場合は {@link GuildFullException} をスローする。
     *
     * @param guildId ギルドID
     * @param user 参加するユーザー
     * @throws GuildFullException ギルドが定員に達している場合
     */
    @Transactional
    public void joinGuild(Long guildId, User user) {
        Guild guild = guildRepository.findById(guildId).orElseThrow();
        if (guildMemberRepository.existsByGuildIdAndUserId(guildId, user.getId())) {
            return;
        }
        long memberCount = guildMemberRepository.findByGuildId(guildId).size();
        if (memberCount >= MAX_GUILD_MEMBERS) {
            throw new GuildFullException(MAX_GUILD_MEMBERS);
        }
        guildMemberRepository.save(new GuildMember(guild, user));
    }

    /**
     * 指定ユーザーを指定ギルドから脱退させる。オーナーが脱退する場合は、
     * 他メンバーがいれば最古参加者を新オーナーにし、いなければギルドを削除する。
     *
     * @param guildId 脱退するギルドID
     * @param user 脱退するユーザー
     */
    @Transactional
    public void leaveGuild(Long guildId, User user) {
        Optional<GuildMember> membershipOpt = guildMemberRepository.findByGuildIdAndUserId(guildId, user.getId());
        if (membershipOpt.isEmpty()) {
            return;
        }
        Guild guild = guildRepository.findById(guildId).orElseThrow();
        boolean isOwner = guild.getOwner().getId().equals(user.getId());

        if (isOwner) {
            List<GuildMember> allMembers = guildMemberRepository.findByGuildId(guildId);
            if (allMembers.size() == 1) {
                guildPostRepository.deleteByGuildId(guildId);
                guildMemberRepository.deleteByGuildId(guildId);
                guildRepository.delete(guild);
                return;
            }
            GuildMember newOwner = allMembers.stream()
                    .filter(m -> !m.getUser().getId().equals(user.getId()))
                    .min(Comparator.comparing(GuildMember::getJoinedAt))
                    .orElseThrow();
            guild.setOwner(newOwner.getUser());
            guildRepository.save(guild);
        }
        guildMemberRepository.delete(membershipOpt.get());
    }
}
