package com.hackathon.controller;

import com.hackathon.domain.LearningRecord;
import com.hackathon.domain.User;
import com.hackathon.handler.LoginSuccessHandler;
import com.hackathon.dto.CampfireMemberDto;
import com.hackathon.dto.ChartMonthTab;
import com.hackathon.dto.DashboardStats;
import com.hackathon.dto.GuildForm;
import com.hackathon.dto.LearningRecordForm;
import com.hackathon.dto.MyGuildDto;
import com.hackathon.dto.RegisterForm;
import com.hackathon.dto.SessionUser;
import com.hackathon.repository.UserRepository;
import com.hackathon.service.GuildFullException;
import com.hackathon.service.GuildService;
import com.hackathon.service.IconStorageService;
import com.hackathon.service.LearningService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * ホーム・登録・学習記録・ギルド関連の画面を扱うコントローラ。
 */
@Controller
@Slf4j
@RequiredArgsConstructor
public class HomeController {

    /** ユーザーリポジトリ */
    private final UserRepository userRepository;

    /** パスワードエンコーダ */
    private final PasswordEncoder passwordEncoder;

    /** メッセージソース（国際化・エラーメッセージ） */
    private final MessageSource messageSource;

    /** 学習記録サービス */
    private final LearningService learningService;

    /** ギルドサービス */
    private final GuildService guildService;

    /** アイコン保存サービス */
    private final IconStorageService iconStorageService;

    /**
     * ルートパスを /index にリダイレクトする。
     *
     * @return リダイレクト先ビュー名
     */
    @GetMapping("/")
    public String root() {
        return "redirect:/index";
    }

    /**
     * トップ（ログイン）画面を表示する。
     *
     * @return ビュー名
     */
    @GetMapping("/index")
    public String index() {
        return "index";
    }

    /**
     * ホーム画面を表示する。未ログインの場合は /index にリダイレクトする。
     *
     * @param sessionUser セッションのユーザー（未ログイン時は null）
     * @param tab 表示タブ（learning / guild 等）
     * @param guildQuery ギルド検索クエリ
     * @param model モデル
     * @return ビュー名またはリダイレクト
     */
    @GetMapping("/home")
    public String home(
            @SessionAttribute(name = LoginSuccessHandler.SESSION_ATTRIBUTE_USER, required = false) SessionUser sessionUser,
            @RequestParam(name = "tab", required = false, defaultValue = "learning") String tab,
            @RequestParam(name = "guildQuery", required = false) String guildQuery,
            @RequestParam(name = "chartYearMonth", required = false) String chartYearMonth,
            Model model) {
        if (sessionUser == null) {
            return "redirect:/index";
        }
        model.addAttribute("sessionUser", sessionUser);
        long totalMinutes = learningService.getTotalMinutesByUserId(sessionUser.getId());
        model.addAttribute("totalLearningMinutes", totalMinutes);
        model.addAttribute("currentStreak", learningService.getCurrentStreak(sessionUser.getId()));

        int[] levelInfo = learningService.getLevelInfo(totalMinutes);
        long thisMonthExp = learningService.getThisMonthExpByUserId(sessionUser.getId());
        long lastMonthExp = learningService.getLastMonthExpByUserId(sessionUser.getId());
        int daysLeft = YearMonth.now().lengthOfMonth() - LocalDate.now().getDayOfMonth();
        int guildWorldRank = guildService.getMyGuildWorldRank(sessionUser.getId());
        model.addAttribute("dashboardStats", new DashboardStats(
                levelInfo[0], levelInfo[1], levelInfo[2],
                thisMonthExp, lastMonthExp, daysLeft, guildWorldRank));

        model.addAttribute("activeTab", tab);

        List<LearningRecord> recentRecords = learningService.getRecentRecords(sessionUser.getId(), 10);
        model.addAttribute("recentRecords", recentRecords);
        YearMonth now = YearMonth.now();
        YearMonth selectedMonth = parseChartYearMonth(chartYearMonth, now);
        model.addAttribute("chartYearMonth", selectedMonth.toString());
        model.addAttribute("chartMonthTabs", Stream.of(now, now.minusMonths(1), now.minusMonths(2))
                .map(ym -> new ChartMonthTab(ym.getMonthValue() + "月", ym.toString()))
                .toList());
        model.addAttribute("chartData", learningService.getDailyLearningChartForMonth(sessionUser.getId(), selectedMonth));
        if (!model.containsAttribute("learningRecordForm")) {
            model.addAttribute("learningRecordForm", new LearningRecordForm());
        }

        if (!model.containsAttribute("guildForm")) {
            model.addAttribute("guildForm", new GuildForm());
        }
        model.addAttribute("guildSearchResults", guildService.searchGuilds(guildQuery, sessionUser.getId()));
        model.addAttribute("guildQuery", guildQuery != null ? guildQuery : "");
        Optional<MyGuildDto> myGuildOpt = guildService.getMyGuild(sessionUser.getId());
        model.addAttribute("myGuild", myGuildOpt.orElse(null));
        List<CampfireMemberDto> campfireMembers = myGuildOpt
                .map(g -> g.getMembers().stream()
                        .filter(m -> "本日完了".equals(m.getStatus()))
                        .map(m -> new CampfireMemberDto(m.getLoginId(), m.getIconFileName()))
                        .toList())
                .orElseGet(() -> learningService.hasRecordedToday(sessionUser.getId())
                        ? List.of(new CampfireMemberDto(sessionUser.getLoginId(), sessionUser.getIconFileName()))
                        : List.of());
        model.addAttribute("campfireMembers", campfireMembers);

        model.addAttribute("guildRanking", guildService.getGuildRankingMonthly());
        model.addAttribute("myGuildId", guildService.getMyGuild(sessionUser.getId()).map(g -> g.getGuildId()).orElse(null));

        return "home";
    }

    /**
     * 学習記録を登録する。未ログインまたはバリデーションエラー時はリダイレクトまたはフォーム再表示。
     *
     * @param sessionUser セッションのユーザー
     * @param form 学習記録フォーム
     * @param bindingResult バリデーション結果
     * @param redirectAttributes リダイレクト用属性
     * @return リダイレクト先
     */
    @PostMapping("/home/learning")
    public String recordLearning(
            @SessionAttribute(name = LoginSuccessHandler.SESSION_ATTRIBUTE_USER, required = false) SessionUser sessionUser,
            @ModelAttribute("learningRecordForm") @Valid LearningRecordForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (sessionUser == null) {
            return "redirect:/index";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.learningRecordForm", bindingResult);
            redirectAttributes.addFlashAttribute("learningRecordForm", form);
            redirectAttributes.addAttribute("tab", "learning");
            return "redirect:/home";
        }
        User user = userRepository.findById(sessionUser.getId()).orElseThrow();
        long totalBefore = learningService.getTotalMinutesByUserId(user.getId());
        int[] levelBefore = learningService.getLevelInfo(totalBefore);
        learningService.record(user, form);
        long totalAfter = learningService.getTotalMinutesByUserId(user.getId());
        int[] levelAfter = learningService.getLevelInfo(totalAfter);
        int addedExp = form.getMinutes();
        boolean levelUp = levelAfter != null && levelBefore != null && levelAfter[0] > levelBefore[0];
        redirectAttributes.addFlashAttribute("recordedExp", addedExp);
        redirectAttributes.addFlashAttribute("levelUp", levelUp);
        if (levelUp && levelAfter != null) {
            redirectAttributes.addFlashAttribute("newLevel", levelAfter[0]);
            redirectAttributes.addFlashAttribute("expToNextLevel", levelAfter[2]);
        }
        redirectAttributes.addAttribute("tab", "learning");
        return "redirect:/home";
    }

    /**
     * ギルドを作成する。未ログイン・バリデーションエラー・同名存在時はリダイレクトまたはエラー表示。
     *
     * @param sessionUser セッションのユーザー
     * @param form ギルドフォーム
     * @param bindingResult バリデーション結果
     * @param redirectAttributes リダイレクト用属性
     * @return リダイレクト先
     */
    @PostMapping("/home/guild/create")
    public String createGuild(
            @SessionAttribute(name = LoginSuccessHandler.SESSION_ATTRIBUTE_USER, required = false) SessionUser sessionUser,
            @ModelAttribute("guildForm") @Valid GuildForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (sessionUser == null) {
            return "redirect:/index";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.guildForm", bindingResult);
            redirectAttributes.addFlashAttribute("guildForm", form);
            redirectAttributes.addAttribute("tab", "guild");
            return "redirect:/home";
        }
        if (guildService.existsByName(form.getName().trim())) {
            redirectAttributes.addFlashAttribute("guildError", "このギルド名は既に使用されています");
            redirectAttributes.addFlashAttribute("guildForm", form);
            redirectAttributes.addAttribute("tab", "guild");
            return "redirect:/home";
        }
        User user = userRepository.findById(sessionUser.getId()).orElseThrow();
        guildService.createGuild(user, form);
        redirectAttributes.addAttribute("tab", "guild");
        return "redirect:/home";
    }

    /**
     * 指定ギルドに参加する。未ログインの場合は /index にリダイレクトする。
     *
     * @param sessionUser セッションのユーザー
     * @param guildId 参加するギルドID
     * @param redirectAttributes リダイレクト用属性
     * @return リダイレクト先
     */
    @PostMapping("/home/guild/join/{guildId}")
    public String joinGuild(
            @SessionAttribute(name = LoginSuccessHandler.SESSION_ATTRIBUTE_USER, required = false) SessionUser sessionUser,
            @PathVariable Long guildId,
            RedirectAttributes redirectAttributes) {
        if (sessionUser == null) {
            return "redirect:/index";
        }
        User user = userRepository.findById(sessionUser.getId()).orElseThrow();
        try {
            guildService.joinGuild(guildId, user);
        } catch (GuildFullException e) {
            redirectAttributes.addFlashAttribute("guildError",
                    "このギルドは定員（" + e.getCapacity() + "人）に達しているため参加できません。");
        }
        redirectAttributes.addAttribute("tab", "guild");
        return "redirect:/home";
    }

    /**
     * ギルド掲示板に投稿する。
     *
     * @param sessionUser セッションのユーザー
     * @param guildId ギルドID
     * @param message 投稿本文
     * @param redirectAttributes リダイレクト用属性
     * @return リダイレクト先
     */
    @PostMapping("/home/guild/{guildId}/post")
    public String postToGuild(
            @SessionAttribute(name = LoginSuccessHandler.SESSION_ATTRIBUTE_USER, required = false) SessionUser sessionUser,
            @PathVariable Long guildId,
            @RequestParam(name = "message", required = false) String message,
            RedirectAttributes redirectAttributes) {
        if (sessionUser == null) {
            return "redirect:/index";
        }
        User user = userRepository.findById(sessionUser.getId()).orElseThrow();
        guildService.postToGuild(guildId, user, message);
        redirectAttributes.addAttribute("tab", "guild");
        return "redirect:/home";
    }

    /**
     * ギルドから脱退する。未ログインの場合は /index にリダイレクトする。
     *
     * @param sessionUser セッションのユーザー
     * @param guildId 脱退するギルドID
     * @param redirectAttributes リダイレクト用属性
     * @return リダイレクト先
     */
    @PostMapping("/home/guild/leave/{guildId}")
    public String leaveGuild(
            @SessionAttribute(name = LoginSuccessHandler.SESSION_ATTRIBUTE_USER, required = false) SessionUser sessionUser,
            @PathVariable Long guildId,
            RedirectAttributes redirectAttributes) {
        if (sessionUser == null) {
            return "redirect:/index";
        }
        User user = userRepository.findById(sessionUser.getId()).orElseThrow();
        guildService.leaveGuild(guildId, user);
        redirectAttributes.addAttribute("tab", "guild");
        return "redirect:/home";
    }

    /**
     * 新規登録フォーム画面を表示する。
     *
     * @param error エラーコード（任意）
     * @param model モデル
     * @param locale ロケール
     * @return ビュー名
     */
    @GetMapping("/register")
    public String registerForm(
            @RequestParam(name = "error", required = false) String error,
            Model model,
            Locale locale) {
        model.addAttribute("registerForm", new RegisterForm());
        if (error != null) {
            model.addAttribute("error", messageSource.getMessage("error." + error, null, "エラー", locale));
        }
        return "register";
    }

    /**
     * 新規登録を処理する。バリデーションエラー・重複ログインID・その他例外時は適宜エラー表示またはリダイレクト。
     * アイコンが送信された場合は保存し、ユーザーに紐付ける。
     *
     * @param form 登録フォーム
     * @param icon アイコン画像（任意）
     * @param bindingResult バリデーション結果
     * @param redirectAttributes リダイレクト用属性
     * @return ビュー名またはリダイレクト先
     */
    @PostMapping("/register")
    public String register(
            @ModelAttribute("registerForm") @Valid RegisterForm form,
            @RequestParam(name = "icon", required = false) MultipartFile icon,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            if (userRepository.existsByLoginId(form.getLoginId())) {
                redirectAttributes.addAttribute("error", "duplicate");
                return "redirect:/register";
            }
            String passwordHash = passwordEncoder.encode(form.getPassword());
            User user = new User(form.getLoginId(), passwordHash);
            user = userRepository.save(user);
            if (icon != null && !icon.isEmpty()) {
                try {
                    String fileName = iconStorageService.saveIcon(user.getId(), icon);
                    if (fileName != null) {
                        user.setIconFileName(fileName);
                        userRepository.save(user);
                    }
                } catch (IllegalArgumentException e) {
                    log.debug("Icon validation failed at registration: {}", e.getMessage());
                    redirectAttributes.addFlashAttribute("iconError", e.getMessage());
                } catch (IOException e) {
                    log.warn("Icon save failed at registration for loginId={}", form.getLoginId(), e);
                }
            }
        } catch (Exception e) {
            log.warn("Registration failed for loginId={}", form.getLoginId(), e);
            redirectAttributes.addAttribute("error", "server");
            return "redirect:/register";
        }
        redirectAttributes.addAttribute("registered", true);
        return "redirect:/index";
    }

    /**
     * ログインユーザーのアイコンを更新する。未ログイン時は /index にリダイレクトする。
     *
     * @param sessionUser セッションのユーザー
     * @param icon アップロードするアイコン画像
     * @param session HTTP セッション（更新後の SessionUser を格納するため）
     * @param redirectAttributes リダイレクト用属性
     * @return リダイレクト先
     */
    @PostMapping("/home/icon")
    public String updateIcon(
            @SessionAttribute(name = LoginSuccessHandler.SESSION_ATTRIBUTE_USER, required = false) SessionUser sessionUser,
            @RequestParam(name = "icon", required = false) MultipartFile icon,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (sessionUser == null) {
            return "redirect:/index";
        }
        if (icon == null || icon.isEmpty()) {
            redirectAttributes.addFlashAttribute("iconError", "画像を選択してください");
            return "redirect:/home";
        }
        try {
            User user = userRepository.findById(sessionUser.getId()).orElseThrow();
            String fileName = iconStorageService.saveIcon(user.getId(), icon);
            if (fileName != null) {
                user.setIconFileName(fileName);
                userRepository.save(user);
                session.setAttribute(LoginSuccessHandler.SESSION_ATTRIBUTE_USER,
                        new SessionUser(user.getId(), user.getLoginId(), user.getIconFileName()));
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("iconError", e.getMessage());
        } catch (IOException e) {
            log.warn("Icon save failed for userId={}", sessionUser.getId(), e);
            redirectAttributes.addFlashAttribute("iconError", "アイコンの保存に失敗しました");
        }
        return "redirect:/home";
    }

    /**
     * chartYearMonth リクエストパラメータを YearMonth にパースする。無効または未指定の場合はデフォルトを返す。
     *
     * @param chartYearMonth "yyyy-MM" 形式（null または空白可）
     * @param defaultMonth パース失敗時のデフォルト
     * @return パース結果またはデフォルト
     */
    private YearMonth parseChartYearMonth(String chartYearMonth, YearMonth defaultMonth) {
        if (chartYearMonth == null || chartYearMonth.isBlank()) {
            return defaultMonth;
        }
        try {
            return YearMonth.parse(chartYearMonth);
        } catch (Exception e) {
            return defaultMonth;
        }
    }
}
