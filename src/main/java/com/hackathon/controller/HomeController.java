package com.hackathon.controller;

import com.hackathon.domain.User;
import com.hackathon.handler.LoginSuccessHandler;
import com.hackathon.dto.RegisterForm;
import com.hackathon.dto.SessionUser;
import com.hackathon.repository.UserRepository;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@Slf4j
@RequiredArgsConstructor
public class HomeController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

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
            Model model) {
        if (sessionUser != null) {
            model.addAttribute("sessionUser", sessionUser);
        }
        return "home";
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
