package com.petadoption.pet.Mappers;

import com.petadoption.contracts.dtos.request.DailyObservationRequest;
import com.petadoption.contracts.dtos.response.DailyObservationResponse;
import com.petadoption.pet.entity.DailyObservation;
import com.petadoption.pet.entity.Pet;
import org.springframework.stereotype.Component;

@Component
public class DailyObservationMapper {

    /**
     * Converts an Entity to a Response DTO.
     * Useful when fetching data to show to the UI.
     */
    public DailyObservationResponse toResponse(DailyObservation observation) {
        if (observation == null) {
            return null;
        }

        DailyObservationResponse response = new DailyObservationResponse();
        response.setObservationId(observation.getObservationId());
        response.setObservationDate(observation.getObservationDate());
        response.setNotes(observation.getNotes());

        // Extract ID from the associated Pet entity
        if (observation.getPet() != null) {
            response.setPetId(observation.getPet().getPetId());
        }

        return response;
    }

    /**
     * Converts a Request DTO to an Entity.
     * Useful when saving new data.
     * * @param request The input data from the API
     * @param pet The actual Pet entity fetched from the DB (Required for the relationship)
     */
    public DailyObservation toEntity(DailyObservationRequest request, Pet pet) {
        if (request == null) {
            return null;
        }

        DailyObservation observation = new DailyObservation();

        // If an ID is provided (e.g., for updates), set it.
        // For new records, this might be null, which is fine for @GeneratedValue.
        observation.setObservationId(request.getObservationId());

        observation.setObservationDate(request.getObservationDate());
        observation.setNotes(request.getNotes());

        // Set the relationship
        observation.setPet(pet);

        return observation;
    }
}
