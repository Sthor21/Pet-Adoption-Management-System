package com.petadoption.medical.service;
import com.petadoption.medical.dto.request.VaccinationRecordRequest;
import com.petadoption.medical.dto.response.VaccinationRecordResponse;
import com.petadoption.medical.enums.VaccinationStatus;
import java.util.List;

public interface VaccinationRecordService {

    VaccinationRecordResponse createVaccinationRecord(VaccinationRecordRequest request);

    VaccinationRecordResponse getVaccinationRecordById(Long id);

    List<VaccinationRecordResponse> getVaccinationsByPetId(Long petId);

    VaccinationStatus calculateVaccinationStatus(Long petId);

    List<VaccinationRecordResponse> getOverdueVaccinations();

    void deleteVaccinationRecord(Long id);

    // Called by scheduler
    void sendVaccinationReminders();
}