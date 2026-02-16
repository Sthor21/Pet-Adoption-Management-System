package com.petadoption.contracts.enums;

public enum Role {
    ADMIN,      // Full access - manage everything
    ADOPTER,    // View pets, request adoption, track status
    VET,        // Manage medical & vaccination records
    VOLUNTEER,  // Update pet photos, daily observations, assist adopters
    STAFF       // Assist in managing adoption and shelter operations
}