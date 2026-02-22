package com.petadoption.frontend.controller;

import com.petadoption.frontend.service.SessionUserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final SessionUserService sessionUserService;

    @GetMapping("/")
    public String root(HttpSession session) {
        if (sessionUserService.isLoggedIn(session)) {
            String role = sessionUserService.getRole(session);
            return "redirect:" + sessionUserService.getDashboardPath(role);
        }
        return "redirect:/auth/login";
    }

    @GetMapping("/home")
    public String home(HttpSession session) {
        return root(session);
    }
}