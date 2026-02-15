package com.petadoption.validation.config;

public class ValidationConstants {

    // Pet Validation Constants
    public static final int MIN_PET_AGE = 0;
    public static final int MAX_PET_AGE = 25;

    // Adopter Validation Constants
    public static final int MAX_PETS_PER_ADOPTER = 3;

    // Email/Phone Regex Patterns
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    public static final String PHONE_REGEX = "^[0-9]{10}$";

    // Vaccination Constants
    public static final int VACCINATION_VALIDITY_DAYS = 365;
    public static final int VACCINATION_WARNING_DAYS = 30;

    // Error Messages
    public static final String INVALID_PET_AGE = "Pet age must be between 0 and 25 years";
    public static final String INVALID_PET_TYPE = "Invalid pet type";
    public static final String INVALID_EMAIL = "Invalid email format";
    public static final String INVALID_PHONE = "Invalid phone format";
    public static final String DUPLICATE_EMAIL = "Email already registered";
    public static final String DUPLICATE_PHONE = "Phone number already registered";
    public static final String ADOPTER_NOT_ACTIVE = "Adopter is not in active status";
    public static final String MAX_PETS_EXCEEDED = "Adopter has reached maximum pet limit";
    public static final String PET_NOT_AVAILABLE = "Pet is not available for adoption";
    public static final String PET_NOT_VACCINATED = "Pet must be fully vaccinated before adoption";
    public static final String DUPLICATE_ADOPTION_REQUEST = "Duplicate adoption request already exists";
    public static final String VACCINATION_OVERDUE = "Vaccination is overdue";
    public static final String INVALID_VACCINATION_DATE = "Vaccination date cannot be in the future";

    private ValidationConstants() {
        // Private constructor to prevent instantiation
    }
}