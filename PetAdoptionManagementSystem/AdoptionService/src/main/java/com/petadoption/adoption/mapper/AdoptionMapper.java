package com.petadoption.adoption.mapper;

import com.petadoption.contracts.dtos.request.AdoptionRequestDto;
import com.petadoption.contracts.dtos.response.AdoptionResponse;
import com.petadoption.adoption.entity.AdoptionRequest;
import org.springframework.stereotype.Component;

@Component
public class AdoptionMapper {

    public AdoptionRequest toEntity(AdoptionRequestDto dto) {
        if (dto == null) {
            return null;
        }

        AdoptionRequest entity = new AdoptionRequest();
        entity.setPetId(dto.getPetId());
        entity.setAdopterId(dto.getAdopterId());
        entity.setAssistedByVolunteerId(dto.getAssistedByVolunteerId());
        entity.setNotes(dto.getNotes());

        return entity;
    }

    public AdoptionResponse toResponse(AdoptionRequest entity) {
        if (entity == null) {
            return null;
        }

        AdoptionResponse response = new AdoptionResponse();
        response.setRequestId(entity.getRequestId());
        response.setPetId(entity.getPetId());
        response.setAdopterId(entity.getAdopterId());
        response.setRequestDate(entity.getRequestDate());
        response.setStatus(entity.getStatus());
        response.setApprovedBy(entity.getApprovedBy());
        response.setApprovalDate(entity.getApprovalDate());
        response.setRejectionReason(entity.getRejectionReason());
        response.setAssistedByVolunteerId(entity.getAssistedByVolunteerId());
        response.setNotes(entity.getNotes());

        return response;
    }
}
