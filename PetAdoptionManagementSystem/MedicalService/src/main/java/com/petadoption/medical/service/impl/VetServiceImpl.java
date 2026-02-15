package com.petadoption.medical.service.impl;
import com.petadoption.contracts.dtos.request.VetRequest;
import com.petadoption.contracts.dtos.response.VetResponse;
import com.petadoption.medical.entity.Vet;
import com.petadoption.contracts.enums.VetStatus;
import com.petadoption.medical.mapper.VetMapper;
import com.petadoption.medical.repository.VetRepository;
import com.petadoption.medical.service.VetService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VetServiceImpl implements VetService {


    private final VetRepository VetRepository;
    private final VetMapper VetMapper;
    public VetServiceImpl(VetRepository vetRepository, VetMapper vetMapper) {
        this.VetRepository = vetRepository;
        this.VetMapper = vetMapper;
    }

    @Override
    public VetResponse createVet(VetRequest request) {
        Vet vet = VetMapper.toEntity(request);
        vet = VetRepository.save(vet);
        return VetMapper.toResponse(vet);
    }

    @Override
    public VetResponse getVetById(Long vetId) {
        Vet vet = VetRepository.findByVetId(vetId)
                .orElseThrow(() -> new IllegalArgumentException("Vet not found with ID: " + vetId));
        return VetMapper.toResponse(vet);
    }

    @Override
    public List<VetResponse> getAllVets() {
        return VetRepository.findAll().stream()
                .map(VetMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<VetResponse> getVetsByStatus(VetStatus status) {
        return VetRepository.findByStatus(status).stream()
                .map(VetMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<VetResponse> getVetsBySpecialization(String specialization) {
        return VetRepository.findBySpecialization(specialization).stream()
                .map(VetMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public VetResponse updateVet(Long vetId, VetRequest request) {
        Vet vet = VetRepository.findByVetId(vetId)
                .orElseThrow(() -> new IllegalArgumentException("Vet not found"));

        vet.setName(request.getName());
        vet.setSpecialization(request.getSpecialization());
        vet.setPhone(request.getPhone());
        vet.setStatus(request.getStatus());

        vet = VetRepository.save(vet);
        return VetMapper.toResponse(vet);
    }

    @Override
    @Transactional
    public void deleteVet(Long vetId) {
        if (!VetRepository.existsById(vetId)) {
            throw new IllegalArgumentException("Vet not found");
        }
        VetRepository.deleteById(vetId);
    }

    @Override
    public VetResponse updateVetStatus(Long vetId, VetStatus status) {
        Vet vet = VetRepository.findByVetId(vetId)
                .orElseThrow(() -> new IllegalArgumentException("Vet not found"));

        vet.setStatus(status);
        vet = VetRepository.save(vet);
        return VetMapper.toResponse(vet);
    }
}
