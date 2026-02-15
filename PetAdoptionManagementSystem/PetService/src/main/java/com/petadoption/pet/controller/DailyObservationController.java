package com.petadoption.pet.controller;

import com.petadoption.contracts.dtos.request.DailyObservationRequest;
import com.petadoption.contracts.dtos.response.DailyObservationResponse;
import com.petadoption.pet.service.DailyObservationService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/daily-observations")
public class DailyObservationController {
    private final DailyObservationService dailyObservationService;

    public DailyObservationController(DailyObservationService dailyObservationService) {
        this.dailyObservationService = dailyObservationService;
    }

    @PostMapping
    public ResponseEntity<DailyObservationResponse> createObservation(
            @RequestBody DailyObservationRequest request) {
        DailyObservationResponse response = dailyObservationService.create(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DailyObservationResponse> getObservationById(@PathVariable Long id) {
        DailyObservationResponse response = dailyObservationService.getById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<DailyObservationResponse>> getObservationsByPetId(
            @PathVariable Long petId) {
        List<DailyObservationResponse> responses = dailyObservationService.getByPetId(petId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/pet/{petId}/date-range")
    public ResponseEntity<List<DailyObservationResponse>> getObservationsByDateRange(
            @PathVariable Long petId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailyObservationResponse> responses =
                dailyObservationService.findByPetIdAndDateRange(petId, startDate, endDate);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DailyObservationResponse> updateObservation(
            @PathVariable Long id,
            @RequestBody DailyObservationRequest request) {
        DailyObservationResponse response = dailyObservationService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteObservation(@PathVariable Long id) {
        dailyObservationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pet/{petId}/count")
    public ResponseEntity<Long> countObservationsByPetId(@PathVariable Long petId) {
        long count = dailyObservationService.countByPetId(petId);
        return ResponseEntity.ok(count);
    }
}
