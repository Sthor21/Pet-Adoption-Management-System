package com.petadoption.frontend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.petadoption.frontend.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final PetService petService;
    private final AdoptionService adoptionService;
    private final AdopterService adopterService;
    private final SessionUserService sessionUserService;

    private void addCommonAttrs(Model model, HttpSession session) {
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        model.addAttribute("userId", sessionUserService.getUserId(session));
    }

    // ── ADMIN dashboard ─────────────────────────────────────────────
    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        addCommonAttrs(model, session);
        try {
            JsonNode petsPage   = petService.getAllPets(0, 5, session);
            JsonNode pendingReqs = adoptionService.getAllPending(session);
            JsonNode adoptersPage = adopterService.getAllAdopters(0, 5, session);
            model.addAttribute("petsPage", petsPage);
            model.addAttribute("pendingRequests", pendingReqs);
            model.addAttribute("adoptersPage", adoptersPage);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Some data could not be loaded: " + e.getMessage());
        }
        return "admin/dashboard";
    }

    // ── STAFF dashboard ─────────────────────────────────────────────
    @GetMapping("/staff/dashboard")
    public String staffDashboard(HttpSession session, Model model) {
        addCommonAttrs(model, session);
        try {
            JsonNode petsPage    = petService.getAllPets(0, 5, session);
            JsonNode pendingReqs = adoptionService.getAllPending(session);
            model.addAttribute("petsPage", petsPage);
            model.addAttribute("pendingRequests", pendingReqs);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Some data could not be loaded: " + e.getMessage());
        }
        return "staff/dashboard";
    }

    // ── ADOPTER dashboard ───────────────────────────────────────────
    @GetMapping("/adopter/dashboard")
    public String adopterDashboard(HttpSession session, Model model) {
        addCommonAttrs(model, session);
        try {
            Long userId = sessionUserService.getUserId(session);
            JsonNode adopter = adopterService.getAdopterByUserId(userId, session);
            if (adopter != null && !adopter.isMissingNode()) {
                Long adopterId = adopter.path("adopterId").asLong();
                JsonNode myRequests = adoptionService.getByAdopter(adopterId, session);
                model.addAttribute("adopter", adopter);
                model.addAttribute("myRequests", myRequests);
            } else {
                model.addAttribute("noProfile", true);
            }
            JsonNode availablePets = petService.getPetsByAdoptionStatus("AVAILABLE", 0, 6, session);
            model.addAttribute("availablePets", availablePets);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Could not load your data: " + e.getMessage());
        }
        return "adopter/dashboard";
    }

    // ── VOLUNTEER dashboard ─────────────────────────────────────────
    @GetMapping("/volunteer/dashboard")
    public String volunteerDashboard(HttpSession session, Model model) {
        addCommonAttrs(model, session);
        try {
            JsonNode petsPage = petService.getAllPets(0, 6, session);
            model.addAttribute("petsPage", petsPage);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Some data could not be loaded: " + e.getMessage());
        }
        return "volunteer/dashboard";
    }

    // ── VET dashboard ───────────────────────────────────────────────
    @GetMapping("/vet/dashboard")
    public String vetDashboard(HttpSession session, Model model) {
        addCommonAttrs(model, session);
        try {
            JsonNode petsPage = petService.getAllPets(0, 6, session);
            model.addAttribute("petsPage", petsPage);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Some data could not be loaded: " + e.getMessage());
        }
        return "vet/dashboard";
    }
}