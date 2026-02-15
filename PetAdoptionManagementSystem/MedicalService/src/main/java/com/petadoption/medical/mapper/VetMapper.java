package com.petadoption.medical.mapper;

import com.petadoption.contracts.dtos.request.VetRequest;
import com.petadoption.contracts.dtos.response.VetResponse;
import com.petadoption.medical.entity.Vet;
import org.springframework.stereotype.Component;

@Component
public class VetMapper {

    public Vet toEntity(VetRequest request) {
        if (request == null) {
            return null;
        }

        Vet vet = new Vet();
        vet.setName(request.getName());
        vet.setSpecialization(request.getSpecialization());
        vet.setPhone(request.getPhone());
        vet.setStatus(request.getStatus());

        return vet;
    }

    public VetResponse toResponse(Vet vet) {
        if (vet == null) {
            return null;
        }

        VetResponse response = new VetResponse();
        response.setVetId(vet.getVetId());
        response.setName(vet.getName());
        response.setSpecialization(vet.getSpecialization());
        response.setPhone(vet.getPhone());
        response.setStatus(vet.getStatus());

        return response;
    }
}