package com.petadoption.medical.service.impl;
import com.petadoption.medical.client.PetServiceClient;
import com.petadoption.medical.dto.request.VaccinationRecordRequest;
import com.petadoption.medical.dto.response.VaccinationRecordResponse;
import com.petadoption.medical.entity.VaccinationRecord;
import com.petadoption.medical.enums.VaccinationStatus;
import com.petadoption.medical.mapper.VaccinationRecordMapper;
import com.petadoption.medical.repository.VaccinationRecordRepository;
import com.petadoption.medical.repository.VetRepository;
import com.petadoption.medical.service.VaccinationRecordService;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VaccinationRecordServiceImpl implements VaccinationRecordService {

    private final VaccinationRecordRepository vaccinationRepository;
    private final VetRepository VetRepository;
    private final VaccinationRecordMapper vaccinationMapper;
    private final PetServiceClient petServiceClient;
    public VaccinationRecordServiceImpl(VaccinationRecordRepository vaccinationRepository,
                                        VetRepository VetRepository, VaccinationRecordMapper vaccinationMapper, PetServiceClient petServiceClient) {
        this.vaccinationRepository = vaccinationRepository;
        this.VetRepository = VetRepository;
        this.vaccinationMapper = vaccinationMapper;
        this.petServiceClient = petServiceClient;
    }


    @Override
    public VaccinationRecordResponse createVaccinationRecord(VaccinationRecordRequest request) {
        // Verify vet exists
        if (!VetRepository.existsById(request.getAdministeredBy())) {
            throw new IllegalArgumentException("Vet not found");
        }

        VaccinationRecord record = vaccinationMapper.toEntity(request);
        record.setNextDueDate(request.getVaccinationDate().plusYears(1));
        record = vaccinationRepository.save(record);
        return enrichResponse(record);
    }

    @Override
    public VaccinationRecordResponse getVaccinationRecordById(Long id) {
        VaccinationRecord record = vaccinationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vaccination record not found"));
        return enrichResponse(record);
    }

    @Override
    public List<VaccinationRecordResponse> getVaccinationsByPetId(Long petId) {
        return vaccinationRepository.findByPetId(petId).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }


    @Override
    public VaccinationStatus calculateVaccinationStatus(Long petId) {
        Optional<VaccinationRecord> latestRecord =
                vaccinationRepository.findTopByPetIdOrderByVaccinationDateDesc(petId);

        if (latestRecord.isEmpty()) {
            return VaccinationStatus.NEVER_VACCINATED;
        }

        LocalDate now = LocalDate.now();
        LocalDate nextDue = latestRecord.get().getNextDueDate();

        if (nextDue.isBefore(now)) {
            return VaccinationStatus.OVERDUE;
        } else if (nextDue.isBefore(now.plusDays(30))) {
            return VaccinationStatus.DUE_SOON;
        } else {
            return VaccinationStatus.UP_TO_DATE;
        }
    }


    @Override
    public List<VaccinationRecordResponse> getOverdueVaccinations() {
        return vaccinationRepository.findOverdueVaccinations(LocalDate.now()).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteVaccinationRecord(Long id) {
        if (!vaccinationRepository.existsById(id)) {
            throw new IllegalArgumentException("Vaccination record not found");
        }
        vaccinationRepository.deleteById(id);
    }

    @Override
    public void sendVaccinationReminders() {
        // Get vaccinations due in next 30 days
        List<VaccinationRecord> dueRecords = vaccinationRepository
                .findVaccinationsDueBetween(LocalDate.now(), LocalDate.now().plusDays(30));

        for (VaccinationRecord record : dueRecords) {
            // TODO: Send notification/email
            System.out.println("Reminder: Pet " + record.getPetId() +
                    " vaccination due on " + record.getNextDueDate());
        }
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
