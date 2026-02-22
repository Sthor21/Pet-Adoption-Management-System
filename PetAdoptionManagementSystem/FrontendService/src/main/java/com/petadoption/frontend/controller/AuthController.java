package com.petadoption.frontend.controller;

import com.petadoption.frontend.dto.AuthDtoClasses.*;
import com.petadoption.frontend.service.AuthService;
import com.petadoption.frontend.service.SessionUserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SessionUserService sessionUserService;

    // ── GET /auth/login ─────────────────────────────────────────────────────
    @GetMapping("/login")
    public String loginPage(HttpSession session,
                            @RequestParam(required = false) String logout,
                            @RequestParam(required = false) String sessionExpired,
                            @RequestParam(required = false) String error,
                            Model model) {

        // If already logged in, redirect to dashboard
        if (sessionUserService.isLoggedIn(session)) {
            String role = sessionUserService.getRole(session);
            return "redirect:" + sessionUserService.getDashboardPath(role);
        }

        if (logout != null)         model.addAttribute("successMessage", "You have been signed out successfully.");
        if (sessionExpired != null) model.addAttribute("warningMessage", "Your session has expired. Please sign in again.");
        if (error != null)          model.addAttribute("errorMessage", "Invalid username or password. Please try again.");

        model.addAttribute("loginRequest", new LoginRequest());
        return "login";
    }

    // ── POST /auth/login ─────────────────────────────────────────────────────
    @PostMapping("/login")
    public String processLogin(@Valid @ModelAttribute("loginRequest") LoginRequest loginRequest,
                               BindingResult bindingResult,
                               HttpSession session,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "login";
        }
        System.out.println("hiiiii");

        try {
            JwtResponse jwtResponse = authService.login(loginRequest.getUsername(), loginRequest.getPassword());

            // Build UserInfo and save to session
            UserInfo userInfo = new UserInfo(
                    jwtResponse.getUserId(),
                    jwtResponse.getUsername(),
                    null,
                    jwtResponse.getRole(),
                    jwtResponse.getToken()
            );
            sessionUserService.saveToSession(session, userInfo);

            log.info("User '{}' logged in with role '{}'", jwtResponse.getUsername(), jwtResponse.getRole());

            // Redirect to role-based dashboard
            return "redirect:" + sessionUserService.getDashboardPath(jwtResponse.getRole());

        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("loginRequest", loginRequest);
            return "login";
        }
    }

    // ── GET /register ───────────────────────────────────────────────────
    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {

        if (sessionUserService.isLoggedIn(session)) {
            String role = sessionUserService.getRole(session);
            return "redirect:" + sessionUserService.getDashboardPath(role);
        }

        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    // ── POST /register ──────────────────────────────────────────────────
    @PostMapping("/register")
    public String processRegister(@Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
                                  BindingResult bindingResult,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            JwtResponse jwtResponse = authService.register(registerRequest);

            // Auto-login after registration
            UserInfo userInfo = new UserInfo(
                    jwtResponse.getUserId(),
                    jwtResponse.getUsername(),
                    registerRequest.getEmail(),
                    jwtResponse.getRole(),
                    jwtResponse.getToken()
            );
            sessionUserService.saveToSession(session, userInfo);

            log.info("New user '{}' registered with role '{}'", jwtResponse.getUsername(), jwtResponse.getRole());

            redirectAttributes.addFlashAttribute("successMessage",
                    "Welcome, " + jwtResponse.getUsername() + "! Your account has been created.");

            return "redirect:" + sessionUserService.getDashboardPath(jwtResponse.getRole());

        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("registerRequest", registerRequest);
            return "register";
        }
    }

    // ── GET /auth/logout ─────────────────────────────────────────────────────
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/auth/login?logout";
    }
}