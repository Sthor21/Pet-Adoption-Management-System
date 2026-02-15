package com.petadoption.medical.controller;

import com.petadoption.contracts.dtos.request.VaccinationRecordRequest;
import com.petadoption.contracts.dtos.response.VaccinationRecordResponse;
import com.petadoption.contracts.enums.VaccinationStatus;
import com.petadoption.medical.service.VaccinationRecordService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vaccination-records")
public class VaccinationRecordController {

    private final VaccinationRecordService vaccinationRecordService;

    @Autowired
    public VaccinationRecordController(VaccinationRecordService vaccinationRecordService) {
        this.vaccinationRecordService = vaccinationRecordService;
    }

    /**
     * Create a new vaccination record
     * POST /api/vaccination-records
     */
    @PostMapping
    public ResponseEntity<VaccinationRecordResponse> createVaccinationRecord(
            @Valid @RequestBody VaccinationRecordRequest request) {
        VaccinationRecordResponse response = vaccinationRecordService.createVaccinationRecord(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get a vaccination record by ID
     * GET /api/vaccination-records/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<VaccinationRecordResponse> getVaccinationRecordById(
            @PathVariable Long id) {
        VaccinationRecordResponse response = vaccinationRecordService.getVaccinationRecordById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all vaccination records for a pet
     * GET /api/vaccination-records/pet/{petId}
     */
    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<VaccinationRecordResponse>> getVaccinationsByPetId(
            @PathVariable Long petId) {
        List<VaccinationRecordResponse> records = vaccinationRecordService.getVaccinationsByPetId(petId);
        return ResponseEntity.ok(records);
    }

    /**
     * Get current vaccination status for a pet
     * GET /api/vaccination-records/pet/{petId}/status
     */
    @GetMapping("/pet/{petId}/status")
    public ResponseEntity<VaccinationStatus> getVaccinationStatus(@PathVariable Long petId) {
        VaccinationStatus status = vaccinationRecordService.calculateVaccinationStatus(petId);
        return ResponseEntity.ok(status);
    }

    /**
     * Get all overdue vaccination records (system-wide, useful for admin/dashboard)
     * GET /api/vaccination-records/overdue
     */
    @GetMapping("/overdue")
    public ResponseEntity<List<VaccinationRecordResponse>> getOverdueVaccinations() {
        List<VaccinationRecordResponse> records = vaccinationRecordService.getOverdueVaccinations();
        return ResponseEntity.ok(records);
    }

    /**
     * Delete a vaccination record
     * DELETE /api/vaccination-records/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVaccinationRecord(@PathVariable Long id) {
        vaccinationRecordService.deleteVaccinationRecord(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}