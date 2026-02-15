package com.petadoption.adopter.Controller;

import com.petadoption.adopter.Services.AdopterService;
import com.petadoption.contracts.dtos.request.AdopterRegistrationRequest;
import com.petadoption.contracts.dtos.request.AdopterUpdateRequest;
import com.petadoption.contracts.dtos.request.PreferenceUpdateRequest;
import com.petadoption.contracts.dtos.response.AdopterResponse;
import com.petadoption.contracts.enums.AdopterStatus;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/adopter-service")
public class AdopterController {

    private final AdopterService adopterService;

    public AdopterController(AdopterService adopterService) {
        this.adopterService = adopterService;
    }

    // --- CREATE ---

    @PostMapping("/register")
    public ResponseEntity<AdopterResponse> registerAdopter(@RequestBody AdopterRegistrationRequest request) {
        AdopterResponse response = adopterService.registerAdopter(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // --- READ (Single Entity) ---

    @GetMapping("/{id}")
    public ResponseEntity<AdopterResponse> getAdopterById(@PathVariable Long id) {
        return ResponseEntity.ok(adopterService.getAdopterById(id));
    }

    @GetMapping("/email")
    public ResponseEntity<AdopterResponse> getAdopterByEmail(@RequestParam String email) {
        return ResponseEntity.ok(adopterService.getAdopterByEmail(email));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<AdopterResponse> getAdopterByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(adopterService.getAdopterByUserId(userId));
    }

    @GetMapping("/{id}/is-active")
    public ResponseEntity<Boolean> isAdopterActive(@PathVariable Long id) {
        return ResponseEntity.ok(adopterService.isAdopterActive(id));
    }

    // --- READ (Collections / Search) ---

    @GetMapping
    public ResponseEntity<Page<AdopterResponse>> getAllAdopters(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(adopterService.getAllAdopters(page, size));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Page<AdopterResponse>> getAdoptersByStatus(
            @PathVariable AdopterStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(adopterService.getAdoptersByStatus(status, page, size));
    }

    @GetMapping("/volunteer/{volunteerId}")
    public ResponseEntity<Page<AdopterResponse>> getAdoptersByVolunteer(
            @PathVariable Long volunteerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(adopterService.getAdoptersByVolunteer(volunteerId, page, size));
    }

    @GetMapping("/date-range")
    public ResponseEntity<Page<AdopterResponse>> getAdoptersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(adopterService.getAdoptersByDateRange(startDate, endDate, page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<List<AdopterResponse>> searchAdoptersByName(@RequestParam String name) {
        return ResponseEntity.ok(adopterService.searchAdoptersByName(name));
    }

    @GetMapping("/preference/{petType}")
    public ResponseEntity<Page<AdopterResponse>> getAdoptersByPreference(
            @PathVariable String petType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(adopterService.getAdoptersByPreference(petType, page, size));
    }

    // --- UPDATE ---

    @PutMapping("/{id}")
    public ResponseEntity<AdopterResponse> updateAdopter(
            @PathVariable Long id,
            @RequestBody AdopterUpdateRequest request
    ) {
        return ResponseEntity.ok(adopterService.updateAdopter(id, request));
    }

    @PatchMapping("/{id}/preferences")
    public ResponseEntity<AdopterResponse> updatePreferences(
            @PathVariable Long id,
            @RequestBody PreferenceUpdateRequest request
    ) {
        return ResponseEntity.ok(adopterService.updatePreferences(id, request));
    }

    // --- STATUS CHANGES ---

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<AdopterResponse> deactivateAdopter(@PathVariable Long id) {
        return ResponseEntity.ok(adopterService.deactivateAdopter(id));
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<AdopterResponse> activateAdopter(@PathVariable Long id) {
        return ResponseEntity.ok(adopterService.activateAdopter(id));
    }

    @PutMapping("/{id}/blacklist")
    public ResponseEntity<AdopterResponse> blacklistAdopter(
            @PathVariable Long id,
            @RequestParam String reason
    ) {
        return ResponseEntity.ok(adopterService.blacklistAdopter(id, reason));
    }
}
