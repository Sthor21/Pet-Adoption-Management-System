package com.petadoption.medical.service.impl;

import com.petadoption.medical.client.PetServiceClient;
import com.petadoption.medical.client.ValidationClient;
import com.petadoption.contracts.dtos.request.VaccinationRecordRequest;
import com.petadoption.contracts.dtos.response.VaccinationRecordResponse;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import com.petadoption.medical.entity.VaccinationRecord;
import com.petadoption.contracts.enums.VaccinationStatus;
import com.petadoption.medical.mapper.VaccinationRecordMapper;
import com.petadoption.medical.repository.VaccinationRecordRepository;
import com.petadoption.medical.repository.VetRepository;
import com.petadoption.medical.service.VaccinationRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class VaccinationRecordServiceImpl implements VaccinationRecordService {

    private final VaccinationRecordRepository vaccinationRepository;
    private final VetRepository VetRepository;
    private final VaccinationRecordMapper vaccinationMapper;
    private final ValidationClient validationClient;

    public VaccinationRecordServiceImpl(
            VaccinationRecordRepository vaccinationRepository,
            VetRepository VetRepository,
            VaccinationRecordMapper vaccinationMapper,
            PetServiceClient petServiceClient,
            ValidationClient validationClient) {
        this.vaccinationRepository = vaccinationRepository;
        this.VetRepository = VetRepository;
        this.vaccinationMapper = vaccinationMapper;
        this.validationClient = validationClient;
    }

    @Override
    public VaccinationRecordResponse createVaccinationRecord(VaccinationRecordRequest request) {
        log.info("Creating vaccination record for pet: {}", request.getPetId());

        // Validate vaccination record data
        try {
            ValidationResponse validation = validationClient.validateMedical(request);
            if (!validation.isValid()) {
                log.error("Vaccination record validation failed: {}", validation.getErrors());
                throw new IllegalArgumentException("Invalid vaccination record: " + String.join(" - ",validation.getErrors()));
            }
        } catch (IllegalArgumentException e) {
            throw e; // Re-throw validation exceptions
        } catch (Exception e) {
            log.error("Failed to validate vaccination record: {}", e.getMessage(), e);
            throw new RuntimeException("Validation service unavailable. Please try again later.");
        }

        // Verify vet exists
        if (!VetRepository.existsById(request.getAdministeredBy())) {
            log.error("Vet not found with ID: {}", request.getAdministeredBy());
            throw new IllegalArgumentException("Vet not found with ID: " + request.getAdministeredBy());
        }

        VaccinationRecord record = vaccinationMapper.toEntity(request);
        record.setNextDueDate(request.getVaccinationDate().plusYears(1));
        record = vaccinationRepository.save(record);

        log.info("Vaccination record created successfully : {}", record.getVaccineDetails());

        return enrichResponse(record);
    }

    @Override
    public VaccinationRecordResponse getVaccinationRecordById(Long id) {
        log.info("Fetching vaccination record by ID: {}", id);

        VaccinationRecord record = vaccinationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vaccination record not found with ID: " + id));
        return enrichResponse(record);
    }

    @Override
    public List<VaccinationRecordResponse> getVaccinationsByPetId(Long petId) {
        log.info("Fetching vaccination records for pet: {}", petId);

        return vaccinationRepository.findByPetId(petId).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public VaccinationStatus calculateVaccinationStatus(Long petId) {
        log.info("Calculating vaccination status for pet: {}", petId);

        Optional<VaccinationRecord> latestRecord =
                vaccinationRepository.findTopByPetIdOrderByVaccinationDateDesc(petId);

        if (latestRecord.isEmpty()) {
            log.info("No vaccination records found for pet: {}", petId);
            return VaccinationStatus.NEVER_VACCINATED;
        }

        LocalDate now = LocalDate.now();
        LocalDate nextDue = latestRecord.get().getNextDueDate();

        VaccinationStatus status;
        if (nextDue.isBefore(now)) {
            status = VaccinationStatus.OVERDUE;
        } else if (nextDue.isBefore(now.plusDays(30))) {
            status = VaccinationStatus.DUE_SOON;
        } else {
            status = VaccinationStatus.UP_TO_DATE;
        }

        log.info("Vaccination status for pet {}: {}", petId, status);
        return status;
    }

    @Override
    public List<VaccinationRecordResponse> getOverdueVaccinations() {
        log.info("Fetching overdue vaccinations");

        return vaccinationRepository.findOverdueVaccinations(LocalDate.now()).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteVaccinationRecord(Long id) {
        log.info("Deleting vaccination record: {}", id);

        if (!vaccinationRepository.existsById(id)) {
            log.error("Vaccination record not found with ID: {}", id);
            throw new IllegalArgumentException("Vaccination record not found with ID: " + id);
        }

        vaccinationRepository.deleteById(id);
        log.info("Vaccination record deleted successfully: {}", id);
    }

    @Override
    public void sendVaccinationReminders() {
        log.info("Sending vaccination reminders");

        // Get vaccinations due in next 30 days
        List<VaccinationRecord> dueRecords = vaccinationRepository
                .findVaccinationsDueBetween(LocalDate.now(), LocalDate.now().plusDays(30));

        for (VaccinationRecord record : dueRecords) {
            // TODO: Send notification/email
            log.info("Reminder: Pet {} vaccination due on {}", record.getPetId(), record.getNextDueDate());
            System.out.println("Reminder: Pet " + record.getPetId() +
                    " vaccination due on " + record.getNextDueDate());
        }

        log.info("Sent {} vaccination reminders", dueRecords.size());
    }

    private VaccinationRecordResponse enrichResponse(VaccinationRecord record) {
        VaccinationRecordResponse response = vaccinationMapper.toResponse(record);

        // Add vet name
        VetRepository.findById(record.getAdministeredBy().getVetId())
                .ifPresent(vet -> response.setAdministeredBy(vet.getName()));

        // Calculate status
        VaccinationStatus status = calculateVaccinationStatus(record.getPetId());
        response.setStatus(status);

        return response;
    }
}