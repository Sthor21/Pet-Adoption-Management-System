package com.petadoption.frontend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.petadoption.frontend.service.AdopterService;
import com.petadoption.frontend.service.SessionUserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/adopters")
@RequiredArgsConstructor
public class AdopterController {

    private final AdopterService adopterService;
    private final SessionUserService sessionUserService;

    // ── Admin/Staff: List all adopters ──────────────────────────────
    @GetMapping
    public String listAdopters(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               HttpSession session, Model model) {
        try {
            JsonNode adoptersPage = adopterService.getAllAdopters(page, size, session);
            model.addAttribute("adoptersPage", adoptersPage);
            model.addAttribute("currentPage", page);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Could not load adopters: " + e.getMessage());
        }
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        return "adopters/list";
    }

    // ── Adopter: My profile ─────────────────────────────────────────
    @GetMapping("/my-profile")
    public String myProfile(HttpSession session, Model model) {
        try {
            Long userId = sessionUserService.getUserId(session);
            JsonNode adopter = adopterService.getAdopterByUserId(userId, session);
            model.addAttribute("adopter", adopter);
        } catch (Exception e) {
            // No adopter profile yet
            model.addAttribute("noProfile", true);
        }
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        return "adopters/profile";
    }

    // ── Adopter: Register form ──────────────────────────────────────
    @GetMapping("/register")
    public String registerForm(HttpSession session, Model model) {
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        return "adopters/register";
    }

    // ── Adopter: Register submit ────────────────────────────────────
    @PostMapping("/register")
    public String registerAdopter(@RequestParam Map<String, String> params,
                                  HttpSession session, Model model,
                                  RedirectAttributes redirectAttributes) {
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("userId", sessionUserService.getUserId(session));
            request.put("name", params.get("firstName") + " " + params.get("lastName"));
            request.put("email", params.get("email"));
            request.put("phone", params.get("phone"));
            request.put("address", params.get("address") + ", " + params.get("city") + ", " + params.get("state") + " - " + params.get("pincode"));
            request.put("preferredPetType", params.getOrDefault("preferredPetType", ""));
            request.put("status", "ACTIVE");

            adopterService.registerAdopter(request, session);
            redirectAttributes.addFlashAttribute("successMessage", "Adopter profile created successfully!");
            return "redirect:/adopters/my-profile";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Registration failed: " + e.getMessage());
            model.addAttribute("params", params);
            model.addAttribute("username", sessionUserService.getUsername(session));
            model.addAttribute("role", sessionUserService.getRole(session));
            return "adopters/register";
        }
    }

    // ── View adopter by ID (admin/staff) ────────────────────────────
    @GetMapping("/{adopterId}")
    public String viewAdopter(@PathVariable Long adopterId, HttpSession session, Model model) {
        try {
            JsonNode adopter = adopterService.getAdopterById(adopterId, session);
            model.addAttribute("adopter", adopter);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Adopter not found: " + e.getMessage());
        }
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        return "adopters/view";
    }
}