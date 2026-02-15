package com.petadoption.adopter.mapper;

import com.petadoption.contracts.dtos.request.AdopterRegistrationRequest;
import com.petadoption.contracts.dtos.response.AdopterResponse;
import com.petadoption.adopter.entity.Adopter;
import org.springframework.stereotype.Component;

@Component
public class AdopterMapper {
    public Adopter toEntity(AdopterRegistrationRequest request) {
        if (request == null) {
            return null;
        }

        Adopter adopter = new Adopter();
        adopter.setName(request.getName());
        adopter.setEmail(request.getEmail());
        adopter.setPhone(request.getPhone());
        adopter.setAddress(request.getAddress());
        adopter.setPreferredPetType(request.getPreferredPetType());
        adopter.setRegisteredByVolunteerId(request.getRegisteredByVolunteerId());
        adopter.setNotes(request.getNotes());

        return adopter;
    }

    public AdopterResponse toResponse(Adopter adopter) {
        if (adopter == null) {
            return null;
        }

        AdopterResponse response = new AdopterResponse();
        response.setAdopterId(adopter.getAdopterId());
        response.setUserId(adopter.getUserId());
        response.setName(adopter.getName());
        response.setEmail(adopter.getEmail());
        response.setPhone(adopter.getPhone());
        response.setAddress(adopter.getAddress());
        response.setPreferredPetType(adopter.getPreferredPetType());
        response.setRegisteredByVolunteerId(adopter.getRegisteredByVolunteerId());
        response.setRegistrationDate(adopter.getRegistrationDate());
        response.setStatus(adopter.getStatus());
        response.setNotes(adopter.getNotes());

        return response;
    }
}
