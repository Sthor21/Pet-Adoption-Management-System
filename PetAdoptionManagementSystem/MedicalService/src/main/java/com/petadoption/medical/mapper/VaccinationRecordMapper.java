package com.petadoption.medical.mapper;

import com.petadoption.contracts.dtos.request.VaccinationRecordRequest;
import com.petadoption.contracts.dtos.response.VaccinationRecordResponse;
import com.petadoption.medical.entity.VaccinationRecord;
import com.petadoption.medical.repository.VetRepository;
import org.springframework.stereotype.Component;

@Component
public class VaccinationRecordMapper {
    private final VetRepository vetRepository;
    public VaccinationRecordMapper(VetRepository vetRepository) {
        this.vetRepository = vetRepository;
    }
    public VaccinationRecord toEntity(VaccinationRecordRequest request) {
        if (request == null) {
            return null;
        }

        VaccinationRecord record = new VaccinationRecord();
        record.setPetId(request.getPetId());
        record.setVaccinationDate(request.getVaccinationDate());
        if(vetRepository.findByVetId(request.getAdministeredBy()).isEmpty()){
            throw new IllegalArgumentException("Vet with ID " + request.getAdministeredBy() + " not found.");
        }
        record.setAdministeredBy(vetRepository.findByVetId(request.getAdministeredBy()).get());
        record.setVaccineDetails(request.getVaccineDetails());

        return record;
    }

    public VaccinationRecordResponse toResponse(VaccinationRecord record) {
        if (record == null) {
            return null;
        }

        VaccinationRecordResponse response = new VaccinationRecordResponse();
        response.setId(record.getVaccinationRecordId());
        response.setPetId(record.getPetId());
        response.setVaccinationDate(record.getVaccinationDate());
        response.setNextDueDate(record.getNextDueDate());
        response.setAdministeredBy(record.getAdministeredBy().getName());
        response.setVaccineDetails(record.getVaccineDetails());
        return response;
    }
}

