package com.petadoption.medical.service;
import com.petadoption.medical.dto.request.MedicalRecordRequest;
import com.petadoption.medical.dto.response.MedicalRecordResponse;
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
