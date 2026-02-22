package com.petadoption.frontend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.petadoption.frontend.service.MedicalService;
import com.petadoption.frontend.service.PetService;
import com.petadoption.frontend.service.SessionUserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/medical")
@RequiredArgsConstructor
public class MedicalController {

    private final MedicalService medicalService;
    private final PetService petService;
    private final SessionUserService sessionUserService;

    // ── Vaccination management page ─────────────────────────────────
    @GetMapping("/vaccinations")
    public String vaccinationPage(@RequestParam(required = false) Long petId,
                                  HttpSession session, Model model) {
        if (petId != null) {
            try {
                JsonNode pet = petService.getPetById(petId, session);
                JsonNode records = medicalService.getVaccinationsByPet(petId, session);
                JsonNode status = medicalService.getVaccinationStatus(petId, session);
                model.addAttribute("pet", pet);
                model.addAttribute("records", records);
                model.addAttribute("vaccinationStatus", status);
            } catch (Exception e) {
                model.addAttribute("errorMessage", "Could not load vaccination records: " + e.getMessage());
            }
        }
        model.addAttribute("petId", petId);
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        return "medical/vaccinations";
    }

    // ── Add vaccination record ──────────────────────────────────────
    @PostMapping("/vaccinations")
    public String addVaccination(@RequestParam Map<String, String> params,
                                 HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Long petId = Long.parseLong(params.get("petId"));
            Map<String, Object> request = new HashMap<>();
            request.put("petId", petId);
            request.put("vaccineName", params.get("vaccineName"));
            request.put("administrationDate", params.get("administrationDate"));
            request.put("nextDueDate", params.get("nextDueDate"));
            request.put("doseNumber", Integer.parseInt(params.getOrDefault("doseNumber", "1")));
            request.put("administeredBy", params.get("administeredBy"));
            request.put("batchNumber", params.getOrDefault("batchNumber", ""));

            medicalService.createVaccinationRecord(request, session);
            redirectAttributes.addFlashAttribute("successMessage", "Vaccination record saved successfully.");
            return "redirect:/medical/vaccinations?petId=" + petId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to save record: " + e.getMessage());
            return "redirect:/medical/vaccinations?petId=" + params.get("petId");
        }
    }

    // ── Health certificate page ─────────────────────────────────────
    @GetMapping("/certificate")
    public String certificatePage(@RequestParam(required = false) Long petId,
                                  HttpSession session, Model model) {
        if (petId != null) {
            try {
                JsonNode pet = petService.getPetById(petId, session);
                JsonNode vets = medicalService.getAllVets(session);
                model.addAttribute("pet", pet);
                model.addAttribute("vets", vets);
            } catch (Exception e) {
                model.addAttribute("errorMessage", "Could not load data: " + e.getMessage());
            }
        }
        model.addAttribute("petId", petId);
        model.addAttribute("username", sessionUserService.getUsername(session));
        model.addAttribute("role", sessionUserService.getRole(session));
        return "medical/certificate";
    }

    // ── Download health certificate PDF ────────────────────────────
    @GetMapping("/certificate/download")
    public ResponseEntity<byte[]> downloadCertificate(@RequestParam Long petId,
                                                      @RequestParam Long vetId,
                                                      HttpSession session) {
        try {
            byte[] pdf = medicalService.generateCertificate(petId, vetId, session);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename("HealthCertificate_Pet_" + petId + ".pdf").build());
            return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}