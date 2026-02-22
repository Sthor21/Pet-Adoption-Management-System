package com.petadoption.frontend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.petadoption.frontend.service.PetService;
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
@RequestMapping("/pets")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;
    private final SessionUserService sessionUserService;

    // ── List all pets ───────────────────────────────────────────────
    @GetMapping
    public String listPets(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String status,
                           HttpSession session, Model model) {
        try {
            JsonNode petsPage;
            if (status != null && !status.isEmpty()) {
                petsPage = petService.getPetsByAdoptionStatus(status, page, size, session);
            } else {
                petsPage = petService.getAllPets(page, size, session);
            }
            model.addAttribute("petsPage", petsPage);
            model.addAttribute("currentPage", page);
            model.addAttribute("currentStatus", status);
            model.addAttribute("username", sessionUserService.getUsername(session));
            model.addAttribute("role", sessionUserService.getRole(session));
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Could not load pets: " + e.getMessage());
        }
        return "pets/list";
    }

    // ── View single pet ─────────────────────────────────────────────
    @GetMapping("/{petId}")
    public String viewPet(@PathVariable Long petId, HttpSession session, Model model) {
        try {
            JsonNode pet = petService.getPetById(petId, session);
            model.addAttribute("pet", pet);
            model.addAttribute("username", sessionUserService.getUsername(session));
            model.addAttribute("role", sessionUserService.getRole(session));
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Pet not found: " + e.getMessage());
        }
        return "pets/view";
    }

    // ── Register pet form ───────────────────────────────────────────
    @GetMapping("/register")
    public String registerPetForm(HttpSession session, Model model) {
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        return "pets/register";
    }

    // ── Register pet submit ─────────────────────────────────────────
    @PostMapping("/register")
    public String registerPet(@RequestParam Map<String, String> params,
                              HttpSession session, Model model,
                              RedirectAttributes redirectAttributes) {
        try {
            Map<String, Object> petRequest = new HashMap<>();
            petRequest.put("petName", params.get("petName"));
            petRequest.put("petType", params.get("petType"));
            petRequest.put("petBreed", params.get("petBreed"));
            petRequest.put("ageInMonths", Integer.parseInt(params.getOrDefault("ageInMonths", "0")));
            petRequest.put("healthStatus", params.get("healthStatus"));
            petRequest.put("vaccinationStatus", params.get("vaccinationStatus"));
            petRequest.put("adoptionStatus", params.getOrDefault("adoptionStatus", "AVAILABLE"));
            petRequest.put("photoUrl", params.getOrDefault("photoUrl", ""));

            JsonNode created = petService.createPet(petRequest, session);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Pet '" + created.path("petName").asText() + "' registered with ID: " + created.path("petId").asText());
            return "redirect:/pets";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Failed to register pet: " + e.getMessage());
            model.addAttribute("params", params);
            model.addAttribute("username", sessionUserService.getUsername(session));
            model.addAttribute("role", sessionUserService.getRole(session));
            return "pets/register";
        }
    }

    // ── Edit pet form ───────────────────────────────────────────────
    @GetMapping("/{petId}/edit")
    public String editPetForm(@PathVariable Long petId, HttpSession session, Model model) {
        try {
            JsonNode pet = petService.getPetById(petId, session);
            model.addAttribute("pet", pet);
            model.addAttribute("username", sessionUserService.getUsername(session));
            model.addAttribute("role", sessionUserService.getRole(session));
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Pet not found.");
        }
        return "pets/edit";
    }

    // ── Edit pet submit ─────────────────────────────────────────────
    @PostMapping("/{petId}/edit")
    public String updatePet(@PathVariable Long petId,
                            @RequestParam Map<String, String> params,
                            HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Map<String, Object> petRequest = new HashMap<>();
            petRequest.put("petName", params.get("petName"));
            petRequest.put("petType", params.get("petType"));
            petRequest.put("petBreed", params.get("petBreed"));
            petRequest.put("ageInMonths", Integer.parseInt(params.getOrDefault("ageInMonths", "0")));
            petRequest.put("healthStatus", params.get("healthStatus"));
            petRequest.put("vaccinationStatus", params.get("vaccinationStatus"));
            petRequest.put("adoptionStatus", params.get("adoptionStatus"));
            petRequest.put("photoUrl", params.getOrDefault("photoUrl", ""));

            petService.updatePet(petId, petRequest, session);
            redirectAttributes.addFlashAttribute("successMessage", "Pet updated successfully.");
            return "redirect:/pets/" + petId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update pet: " + e.getMessage());
            return "redirect:/pets/" + petId + "/edit";
        }
    }
}