package com.petadoption.medical.mapper;

import com.petadoption.contracts.dtos.request.MedicalRecordRequest;
import com.petadoption.contracts.dtos.response.MedicalRecordResponse;
import com.petadoption.medical.entity.MedicalRecord;
import com.petadoption.medical.repository.VetRepository;
import org.springframework.stereotype.Component;

@Component
public class MedicalRecordMapper {

    private final VetRepository vetRepository;
    public MedicalRecordMapper(VetRepository vetRepository) {
        this.vetRepository = vetRepository;
    }
    public MedicalRecord toEntity(MedicalRecordRequest request) {
        if (request == null) {
            return null;
        }

        MedicalRecord record = new MedicalRecord();
        record.setPetId(request.getPetId());
        if(vetRepository.findByVetId(request.getVetId()).isEmpty()){
            throw new IllegalArgumentException("Vet with ID " + request.getVetId() + " not found.");
        }
        record.setTreatedBy(vetRepository.findByVetId(request.getVetId()).get());
        record.setVisitDate(request.getVisitDate());
        record.setChiefComplaint(request.getChiefComplaint());
        record.setExpectedRecoveryDate(request.getExpectedRecoveryDate());
        record.setNotes(request.getNotes());

        return record;
    }

    public MedicalRecordResponse toResponse(MedicalRecord record) {
        if (record == null) {
            return null;
        }

        MedicalRecordResponse response = new MedicalRecordResponse();
        response.setRecordId(record.getRecordId());
        response.setPetId(record.getPetId());
        response.setVetId(record.getTreatedBy().getVetId());
        response.setVisitDate(record.getVisitDate());
        response.setChiefComplaint(record.getChiefComplaint());
        response.setExpectedRecoveryDate(record.getExpectedRecoveryDate());
        response.setHealthStatus(record.getHealthStatus());
        response.setNotes(record.getNotes());

        return response;
    }
}
