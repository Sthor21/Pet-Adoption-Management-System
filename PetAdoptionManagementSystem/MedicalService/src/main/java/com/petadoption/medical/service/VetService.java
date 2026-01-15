package com.petadoption.medical.service;

import com.petadoption.medical.dto.request.VetRequest;
import com.petadoption.medical.dto.response.VetResponse;
import com.petadoption.medical.enums.VetStatus;
import java.util.List;

public interface VetService {

    VetResponse createVet(VetRequest request);

    VetResponse getVetById(Long vetId);

    List<VetResponse> getAllVets();

    List<VetResponse> getVetsByStatus(VetStatus status);

    List<VetResponse> getVetsBySpecialization(String specialization);

    VetResponse updateVet(Long vetId, VetRequest request);

    void deleteVet(Long vetId);

    VetResponse updateVetStatus(Long vetId, VetStatus status);
}