package com.petadoption.pet.service.impl;

import com.petadoption.pet.Mappers.DailyObservationMapper;
import com.petadoption.contracts.dtos.request.DailyObservationRequest;
import com.petadoption.contracts.dtos.response.DailyObservationResponse;
import com.petadoption.pet.entity.DailyObservation;
import com.petadoption.pet.entity.Pet;
import com.petadoption.pet.repository.DailyObservationRepository;
import com.petadoption.pet.repository.PetRepository;
import com.petadoption.pet.service.DailyObservationService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class DailyObservationServiceImpl implements DailyObservationService {

    private final DailyObservationRepository observationRepository;
    private final PetRepository petRepository;
    private final DailyObservationMapper dailyObservationMapper;

    public DailyObservationServiceImpl(DailyObservationRepository observationRepository,
                                       PetRepository petRepository,DailyObservationMapper dailyObservationMapper) {
        this.observationRepository = observationRepository;
        this.petRepository = petRepository;
        this.dailyObservationMapper = dailyObservationMapper;
    }

    @Override
    public DailyObservationResponse create(DailyObservationRequest observation) {
        Long petId = observation.getPetId();
        if (petId == null) throw new IllegalArgumentException("petId required");
        DailyObservation dailyObservation = new DailyObservation();
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new EntityNotFoundException("Pet not found"));
        dailyObservation.setPet(pet);
        dailyObservation.setObservationId(observation.getObservationId());
        dailyObservation.setObservationDate(observation.getObservationDate());
        dailyObservation.setNotes(observation.getNotes());
        observationRepository.save(dailyObservation);

        return dailyObservationMapper.toResponse(dailyObservation);
    }

    @Override
    public DailyObservationResponse getById(Long id) {
        if(observationRepository.findById(id).isEmpty())
                throw new EntityNotFoundException("Observation not found");
        else{
            return dailyObservationMapper.toResponse(
                    observationRepository.findById(id).get()
            );
        }
    }


    @Override
    public List<DailyObservationResponse> getByPetId(Long petId) {
        if(observationRepository.findAllByPet_PetId(petId).isEmpty())
            throw new EntityNotFoundException("No observations found");
        else{
            return observationRepository.findAllByPet_PetId(petId).stream()
                    .map(dailyObservationMapper::toResponse)
                    .toList();
        }
    }

    @Override
    public List<DailyObservationResponse> findByPetIdAndDateRange(Long petId, LocalDate startDate, LocalDate endDate) {
        if(observationRepository.findAllByPet_PetIdAndObservationDateBetween(petId,startDate,endDate).isEmpty())
            throw new EntityNotFoundException("No observations found");
        else{
            return observationRepository.findAllByPet_PetIdAndObservationDateBetween(petId, startDate, endDate).stream()
                    .map(dailyObservationMapper::toResponse)
                    .toList();
        }
    }


    @Override
    public DailyObservationResponse update(Long id, DailyObservationRequest updated) {
        DailyObservation existing = observationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Observation not found"));
        if (updated.getObservationDate() != null) existing.setObservationDate(updated.getObservationDate());
        if (updated.getNotes() != null) existing.setNotes(updated.getNotes());
        observationRepository.save(existing);
        return dailyObservationMapper.toResponse(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!observationRepository.existsById(id)) throw new EntityNotFoundException("Observation not found");
        observationRepository.deleteById(id);
    }

    @Override
    public long countByPetId(Long petId) {
        return observationRepository.countByPet_PetId(petId);
    }
}