package com.petadoption.validation.service;
import com.petadoption.contracts.dtos.response.AdopterResponse;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import com.petadoption.validation.client.AdopterServiceClient;
import com.petadoption.validation.config.ValidationConstants;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdopterValidationService {

    private final AdopterServiceClient adopterServiceClient;

    public ValidationResponse validateAdopter(AdopterResponse request) {

        ValidationResponse response = baseResponse();

        require(response, request.getName(), "Adopter name is required");

        validateEmail(response, request.getEmail(), request.getAdopterId());
        validatePhone(response, request.getPhone());
        require(response, request.getAddress(), "Adopter address is required");

        response.setValid(response.getErrors().isEmpty());

        return response;
    }

    public ValidationResponse validateAdopterActive(Long adopterId) {

        ValidationResponse response = baseResponse();

        try {
            Boolean active = adopterServiceClient.isAdopterActive(adopterId);

            if (Boolean.FALSE.equals(active)) {
                response.addError(ValidationConstants.ADOPTER_NOT_ACTIVE);
            }

        } catch (FeignException.NotFound e) {
            response.addError("Adopter not found with ID: " + adopterId);
        } catch (Exception e) {
            log.error("Error validating adopter status", e);
            response.addError("Unable to validate adopter status");
        }

        response.setValid(response.getErrors().isEmpty());
        return response;
    }

    public ValidationResponse validateAdopterExists(Long adopterId) {

        ValidationResponse response = baseResponse();

        try {
            if (adopterServiceClient.getAdopterById(adopterId) == null) {
                response.addError("Adopter not found");
            }
        } catch (FeignException.NotFound e) {
            response.addError("Adopter not found with ID: " + adopterId);
        } catch (Exception e) {
            log.error("Error fetching adopter", e);
            response.addError("Unable to verify adopter existence");
        }
        response.setValid(response.getErrors().isEmpty());
        return response;
    }

    /* ---------------- helpers ---------------- */

    private ValidationResponse baseResponse() {
        return ValidationResponse.builder()
                .valid(true)
                .build();
    }


    private void require(ValidationResponse r, String value, String msg) {
        if (value == null || value.trim().isEmpty()) {
            r.addError(msg);
        }
    }

    private void validateEmail(ValidationResponse r, String email, Long adopterId) {
        if (email == null || email.trim().isEmpty()) {
            r.addError("Adopter email is required");
            return;
        }

        if (!Pattern.matches(ValidationConstants.EMAIL_REGEX, email)) {
            r.addError(ValidationConstants.INVALID_EMAIL);
            return;
        }

        if (!isEmailUnique(email, adopterId)) {
            r.addError(ValidationConstants.DUPLICATE_EMAIL);
        }
    }

    private void validatePhone(ValidationResponse r, String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            r.addError("Adopter phone is required");
            return;
        }

        String clean = phone.replaceAll("[\\s-]", "");

        if (!Pattern.matches(ValidationConstants.PHONE_REGEX, clean)) {
            r.addError(ValidationConstants.INVALID_PHONE);
        }
    }

    private boolean isEmailUnique(String email, Long currentId) {
        try {
            AdopterResponse existing = adopterServiceClient.getAdopterByEmail(email);

            return existing == null ||
                    (existing.getAdopterId().equals(currentId));

        } catch (FeignException.NotFound e) {
            return true;
        } catch (Exception e) {
            log.warn("Email uniqueness check failed, allowing: {}", e.getMessage());
            return true;
        }
    }
}
