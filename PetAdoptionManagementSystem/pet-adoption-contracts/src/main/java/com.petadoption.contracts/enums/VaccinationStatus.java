package com.petadoption.contracts.enums;

public enum VaccinationStatus {
    UP_TO_DATE,          // nextDueDate > now + 30 days
    DUE_SOON,            // nextDueDate between now and now + 30 days
    OVERDUE,             // nextDueDate < now
    NEVER_VACCINATED

}
