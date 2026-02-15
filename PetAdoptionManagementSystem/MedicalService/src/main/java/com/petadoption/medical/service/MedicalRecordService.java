package com.petadoption.medical.service;
import com.petadoption.contracts.dtos.request.MedicalRecordRequest;
import com.petadoption.contracts.dtos.response.MedicalRecordResponse;
import java.time.LocalDate;
import java.util.List;

public interface MedicalRecordService {

    MedicalRecordResponse createMedicalRecord(MedicalRecordRequest request);

    MedicalRecordResponse getMedicalRecordById(Long recordId);

    List<MedicalRecordResponse> getMedicalRecordsByPetId(Long petId);

    List<MedicalRecordResponse> getMedicalRecordsByPetIdAndDateRange(
            Long petId,
            LocalDate startDate,
            LocalDate endDate
    );

    MedicalRecordResponse updateMedicalRecord(Long recordId, MedicalRecordRequest request);

    void deleteMedicalRecord(Long recordId);

    MedicalRecordResponse markAsRecovered(Long recordId);
}
