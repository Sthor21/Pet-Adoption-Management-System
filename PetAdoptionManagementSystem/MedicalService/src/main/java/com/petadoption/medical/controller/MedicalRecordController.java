package com.petadoption.medical.controller;

import com.petadoption.contracts.dtos.request.MedicalRecordRequest;
import com.petadoption.contracts.dtos.response.MedicalRecordResponse;
import com.petadoption.medical.service.MedicalRecordService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/medical-service/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    @Autowired
    public MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    /**
     * Create a new medical record
     * POST /medical-service/medical-records
     */
    @PostMapping
    public ResponseEntity<MedicalRecordResponse> createMedicalRecord(
            @Valid @RequestBody MedicalRecordRequest request) {
        MedicalRecordResponse response = medicalRecordService.createMedicalRecord(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get a medical record by its ID
     * GET /medical-service/medical-records/{recordId}
     */
    @GetMapping("/{recordId}")
    public ResponseEntity<MedicalRecordResponse> getMedicalRecordById(
            @PathVariable Long recordId) {
        MedicalRecordResponse response = medicalRecordService.getMedicalRecordById(recordId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all medical records for a pet
     * GET /medical-service/medical-records/pet/{petId}
     */
    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<MedicalRecordResponse>> getMedicalRecordsByPetId(
            @PathVariable Long petId) {
        List<MedicalRecordResponse> records = medicalRecordService.getMedicalRecordsByPetId(petId);
        return ResponseEntity.ok(records);
    }

    /**
     * Get medical records for a pet within a date range
     * GET /medical-service/medical-records/pet/{petId}/range?startDate=yyyy-MM-dd&endDate=yyyy-MM-dd
     */
    @GetMapping("/pet/{petId}/range")
    public ResponseEntity<List<MedicalRecordResponse>> getMedicalRecordsByPetIdAndDateRange(
            @PathVariable Long petId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<MedicalRecordResponse> records = medicalRecordService
                .getMedicalRecordsByPetIdAndDateRange(petId, startDate, endDate);
        return ResponseEntity.ok(records);
    }

    /**
     * Update an existing medical record
     * PUT /medical-service/medical-records/{recordId}
     */
    @PutMapping("/{recordId}")
    public ResponseEntity<MedicalRecordResponse> updateMedicalRecord(
            @PathVariable Long recordId,
            @Valid @RequestBody MedicalRecordRequest request) {
        MedicalRecordResponse response = medicalRecordService.updateMedicalRecord(recordId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a medical record
     * DELETE /medical-service/medical-records/{recordId}
     */
    @DeleteMapping("/{recordId}")
    public ResponseEntity<Void> deleteMedicalRecord(@PathVariable Long recordId) {
        medicalRecordService.deleteMedicalRecord(recordId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Mark a medical record as RECOVERED (special action)
     * PATCH /medical-service/medical-records/{recordId}/recover
     */
    @PatchMapping("/{recordId}/recover")
    public ResponseEntity<MedicalRecordResponse> markAsRecovered(@PathVariable Long recordId) {
        MedicalRecordResponse response = medicalRecordService.markAsRecovered(recordId);
        return ResponseEntity.ok(response);
    }
}