package com.petadoption.frontend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.petadoption.frontend.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/adoption")
@RequiredArgsConstructor
public class AdoptionController {

    private final AdoptionService adoptionService;
    private final AdopterService adopterService;
    private final PetService petService;
    private final MedicalService medicalService;
    private final SessionUserService sessionUserService;

    // ── Admin/Staff: Approval queue ─────────────────────────────────
    @GetMapping("/approvals")
    public String approvalQueue(@RequestParam(required = false, defaultValue = "PENDING") String status,
                                HttpSession session, Model model) {
        try {
            JsonNode requests;
            if ("PENDING".equals(status)) {
                requests = adoptionService.getAllPending(session);
            } else {
                requests = adoptionService.getByStatus(status, session);
            }
            JsonNode vets = medicalService.getAllVets(session);
            model.addAttribute("requests", requests);
            model.addAttribute("vets", vets);
            model.addAttribute("currentStatus", status);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Could not load requests: " + e.getMessage());
        }
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        return "adoption/approvals";
    }

    // ── Admin/Staff: Approve or Reject ──────────────────────────────
    @PostMapping("/{requestId}/process")
    public String processRequest(@PathVariable Long requestId,
                                 @RequestParam Boolean approved,
                                 @RequestParam(required = false) String rejectionReason,
                                 @RequestParam(defaultValue = "1") Long vetId,
                                 HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Map<String, Object> approvalRequest = new HashMap<>();
            approvalRequest.put("approved", approved);
            approvalRequest.put("assignedBy", sessionUserService.getUserId(session));
            if (!approved && rejectionReason != null) {
                approvalRequest.put("rejectionReason", rejectionReason);
            }
            adoptionService.processRequest(requestId, vetId, approvalRequest, session);
            redirectAttributes.addFlashAttribute("successMessage",
                    approved ? "Adoption approved successfully!" : "Request rejected.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to process request: " + e.getMessage());
        }
        return "redirect:/adoption/approvals";
    }

    // ── Adopter: My adoption requests ───────────────────────────────
    @GetMapping("/my-requests")
    public String myRequests(HttpSession session, Model model) {
        try {
            Long userId = sessionUserService.getUserId(session);
            // Get adopter profile for this user
            JsonNode adopter = adopterService.getAdopterByUserId(userId, session);
            if (adopter != null) {
                Long adopterId = adopter.path("adopterId").asLong();
                JsonNode requests = adoptionService.getByAdopter(adopterId, session);
                model.addAttribute("requests", requests);
                model.addAttribute("adopter", adopter);
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Could not load your requests: " + e.getMessage());
        }
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        return "adoption/my-requests";
    }

    // ── Adopter: Submit adoption request form ───────────────────────
    @GetMapping("/request")
    public String requestForm(@RequestParam(required = false) Long petId,
                              HttpSession session, Model model) {
        try {
            if (petId != null) {
                JsonNode pet = petService.getPetById(petId, session);
                model.addAttribute("pet", pet);
            }
            Long userId = sessionUserService.getUserId(session);
            JsonNode adopter = adopterService.getAdopterByUserId(userId, session);
            model.addAttribute("adopter", adopter);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
        }
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        return "adoption/request";
    }

    // ── Adopter: Submit adoption request ────────────────────────────
    @PostMapping("/request")
    public String submitRequest(@RequestParam Long petId,
                                @RequestParam Long adopterId,
                                @RequestParam(required = false) String notes,
                                HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("petId", petId);
            request.put("adopterId", adopterId);
            request.put("notes", notes);

            adoptionService.submitRequest(request, session);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your adoption request has been submitted! We will review it soon.");
            return "redirect:/adoption/my-requests";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to submit request: " + e.getMessage());
            return "redirect:/adoption/request?petId=" + petId;
        }
    }

    // ── Adopter: Cancel request ─────────────────────────────────────
    @PostMapping("/{requestId}/cancel")
    public String cancelRequest(@PathVariable Long requestId,
                                @RequestParam Long adopterId,
                                HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            adoptionService.cancelRequest(requestId, adopterId, session);
            redirectAttributes.addFlashAttribute("successMessage", "Request cancelled.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to cancel: " + e.getMessage());
        }
        return "redirect:/adoption/my-requests";
    }
}