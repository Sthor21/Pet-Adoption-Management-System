package com.petadoption.medical.service;
import com.petadoption.contracts.dtos.request.VaccinationRecordRequest;
import com.petadoption.contracts.dtos.response.VaccinationRecordResponse;
import com.petadoption.contracts.enums.VaccinationStatus;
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