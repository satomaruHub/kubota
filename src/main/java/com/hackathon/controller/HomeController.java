package com.hackathon.controller;

import com.hackathon.domain.LearningRecord;
import com.hackathon.domain.User;
import com.hackathon.handler.LoginSuccessHandler;
import com.hackathon.dto.GuildForm;
import com.hackathon.dto.LearningRecordForm;
import com.hackathon.dto.RegisterForm;
import com.hackathon.dto.SessionUser;
import com.hackathon.repository.UserRepository;
import com.hackathon.service.GuildService;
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
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;

@Controller
@Slf4j
@RequiredArgsConstructor
public class HomeController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;
    private final LearningService learningService;
    private final GuildService guildService;

    @GetMapping("/")
    public String root() {
        return "redirect:/index";
    }

    @GetMapping("/index")
    public String index() {
        return "index";
    }

    @GetMapping("/home")
    public String home(
            @SessionAttribute(name = LoginSuccessHandler.SESSION_ATTRIBUTE_USER, required = false) SessionUser sessionUser,
            @RequestParam(name = "tab", required = false, defaultValue = "learning") String tab,
            @RequestParam(name = "guildQuery", required = false) String guildQuery,
            Model model) {
        if (sessionUser == null) {
            return "redirect:/index";
        }
        model.addAttribute("sessionUser", sessionUser);
        long totalMinutes = learningService.getTotalMinutesByUserId(sessionUser.getId());
        model.addAttribute("totalLearningMinutes", totalMinutes);
        model.addAttribute("activeTab", tab);

        List<LearningRecord> recentRecords = learningService.getRecentRecords(sessionUser.getId(), 10);
        model.addAttribute("recentRecords", recentRecords);
        if (!model.containsAttribute("learningRecordForm")) {
            model.addAttribute("learningRecordForm", new LearningRecordForm());
        }

        if (!model.containsAttribute("guildForm")) {
            model.addAttribute("guildForm", new GuildForm());
        }
        model.addAttribute("guildSearchResults", guildService.searchGuilds(guildQuery, sessionUser.getId()));
        model.addAttribute("guildQuery", guildQuery != null ? guildQuery : "");

        model.addAttribute("guildRanking", guildService.getGuildRanking());

        return "home";
    }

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
        learningService.record(user, form);
        redirectAttributes.addAttribute("tab", "learning");
        return "redirect:/home";
    }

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

    @PostMapping("/home/guild/join/{guildId}")
    public String joinGuild(
            @SessionAttribute(name = LoginSuccessHandler.SESSION_ATTRIBUTE_USER, required = false) SessionUser sessionUser,
            @PathVariable Long guildId,
            RedirectAttributes redirectAttributes) {
        if (sessionUser == null) {
            return "redirect:/index";
        }
        User user = userRepository.findById(sessionUser.getId()).orElseThrow();
        guildService.joinGuild(guildId, user);
        redirectAttributes.addAttribute("tab", "guild");
        return "redirect:/home";
    }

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

    @PostMapping("/register")
    public String register(
            @ModelAttribute("registerForm") @Valid RegisterForm form,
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
            userRepository.save(new User(form.getLoginId(), passwordHash));
        } catch (Exception e) {
            log.warn("Registration failed for loginId={}", form.getLoginId(), e);
            redirectAttributes.addAttribute("error", "server");
            return "redirect:/register";
        }
        redirectAttributes.addAttribute("registered", true);
        return "redirect:/index";
    }
}
