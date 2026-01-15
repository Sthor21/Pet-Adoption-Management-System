package com.petadoption.medical.service.impl;

import com.petadoption.medical.client.PetServiceClient;
import com.petadoption.medical.dto.request.MedicalRecordRequest;
import com.petadoption.medical.dto.response.MedicalRecordResponse;
import com.petadoption.medical.entity.MedicalRecord;
import com.petadoption.medical.enums.HealthStatus;
import com.petadoption.medical.mapper.MedicalRecordMapper;
import com.petadoption.medical.repository.MedicalRecordRepository;
import com.petadoption.medical.repository.VetRepository;
import com.petadoption.medical.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicalRecordServiceImpl implements MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final VetRepository VetRepository;
    private final MedicalRecordMapper medicalRecordMapper;
    private final PetServiceClient petServiceClient;
    public MedicalRecordServiceImpl(
            MedicalRecordRepository medicalRecordRepository,
            VetRepository VetRepository,
            MedicalRecordMapper medicalRecordMapper, PetServiceClient petServiceClient) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.VetRepository = VetRepository;
        this.medicalRecordMapper = medicalRecordMapper;
        this.petServiceClient = petServiceClient;
    }

    @Override
    public MedicalRecordResponse createMedicalRecord(MedicalRecordRequest request) {
        // Verify vet exists
        if (!VetRepository.existsById(request.getVetId())) {
            throw new IllegalArgumentException("Vet not found");
        }

        MedicalRecord record = medicalRecordMapper.toEntity(request);

        // Determine health status based on recovery date
        HealthStatus status = determineHealthStatus(record);
        record.setHealthStatus(status);

        record = medicalRecordRepository.save(record);
        petServiceClient.updateHealthStatus(record.getPetId(), status);

        return enrichResponse(record);
    }

    @Override
    public MedicalRecordResponse getMedicalRecordById(Long recordId) {
        MedicalRecord record = medicalRecordRepository.findByRecordId(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Medical record not found"));
        return enrichResponse(record);
    }

    @Override
    public List<MedicalRecordResponse> getMedicalRecordsByPetId(Long petId) {
        return medicalRecordRepository.findByPetId(petId).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MedicalRecordResponse> getMedicalRecordsByPetIdAndDateRange(
            Long petId, LocalDate startDate, LocalDate endDate) {
        return medicalRecordRepository.findByPetIdAndVisitDateBetween(petId, startDate, endDate)
                .stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public MedicalRecordResponse updateMedicalRecord(Long recordId, MedicalRecordRequest request) {
        MedicalRecord record = medicalRecordRepository.findByRecordId(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Medical record not found"));

        record.setVisitDate(request.getVisitDate());
        record.setChiefComplaint(request.getChiefComplaint());
        record.setExpectedRecoveryDate(request.getExpectedRecoveryDate());
        record.setNotes(request.getNotes());

        // Recalculate health status
        HealthStatus status = determineHealthStatus(record);
        record.setHealthStatus(status);

        record = medicalRecordRepository.save(record);
        petServiceClient.updateHealthStatus(record.getPetId(), status);

        return enrichResponse(record);
    }

    @Override
    public void deleteMedicalRecord(Long recordId) {
        if (!medicalRecordRepository.existsById(recordId)) {
            throw new IllegalArgumentException("Medical record not found");
        }
        medicalRecordRepository.deleteById(recordId);
    }

    @Override
    public MedicalRecordResponse markAsRecovered(Long recordId) {
        MedicalRecord record = medicalRecordRepository.findByRecordId(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Medical record not found"));

        record.setHealthStatus(HealthStatus.RECOVERED);
        record = medicalRecordRepository.save(record);
         petServiceClient.updateHealthStatus(record.getPetId(), HealthStatus.RECOVERED);

        return enrichResponse(record);
    }


    // Business logic: Determine health status based on recovery date
    private HealthStatus determineHealthStatus(MedicalRecord record) {
        LocalDate now = LocalDate.now();
        LocalDate expectedRecovery = record.getExpectedRecoveryDate();

        // No recovery date = already healthy
        if (expectedRecovery == null) {
            return HealthStatus.HEALTHY;
        }

        // Recovery date is more than 9 months away = chronic condition
        if (expectedRecovery.isAfter(now.plusMonths(9))) {
            return HealthStatus.CHRONIC;
        }

        // Recovery date has passed = recovered
        if (now.isAfter(expectedRecovery)) {
            return HealthStatus.RECOVERED;
        }

        // Currently under treatment
        return HealthStatus.UNDER_TREATMENT;
    }

    private MedicalRecordResponse enrichResponse(MedicalRecord record) {
        MedicalRecordResponse response = medicalRecordMapper.toResponse(record);

        // Add vet name
        VetRepository.findById(record.getTreatedBy().getVetId())
                .ifPresent(vet -> response.setVetName(vet.getName()));

        return response;
    }
}
